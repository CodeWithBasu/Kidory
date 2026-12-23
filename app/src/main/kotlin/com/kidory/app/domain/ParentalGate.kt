package com.kidory.app.domain

import kotlin.random.Random

/**
 * Simple randomized math challenge protecting Kid Mode exit, adult worlds,
 * and external policy disclosures per Google Play Families Policy.
 */
data class ParentalChallenge(
    val left: Int,
    val right: Int,
) {
    val prompt: String get() = "What is $left + $right?"
    val answer: Int get() = left + right

    fun verify(input: String): Boolean = input.trim().toIntOrNull() == answer
}

object ParentalGate {
    fun generate(seed: Long? = null): ParentalChallenge {
        val rng = if (seed != null) Random(seed) else Random.Default
        val left = rng.nextInt(4, 12)
        val right = rng.nextInt(3, 11)
        return ParentalChallenge(left, right)
    }
}