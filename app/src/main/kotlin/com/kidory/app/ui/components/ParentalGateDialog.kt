package com.kidory.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kidory.app.domain.ParentalGate
import com.kidory.app.ui.theme.KidoryThemeTokens

@Composable
fun ParentalGateDialog(
    reason: String,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    val challenge = remember { ParentalGate.generate() }
    var answerText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceElevated,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = {
            Text("Grown-Ups Check", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column {
                Text(reason, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Text(
                    challenge.prompt,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.accentPrimary,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = answerText,
                    onValueChange = {
                        answerText = it.filter(Char::isDigit).take(3)
                        error = null
                    },
                    singleLine = true,
                    placeholder = { Text("Enter answer") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = error != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(error.orEmpty(), color = palette.accentSecondary, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (challenge.verify(answerText)) onSuccess()
                    else error = "Not quite — please try again."
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary),
            ) {
                Text("Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = palette.textSecondary) }
        },
    )
}
