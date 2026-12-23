# Keep kotlinx.serialization serializers used for bundled JSON & Navigation 3 keys
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class com.kidory.app.** {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class com.kidory.app.** {
    *** Companion;
}
-if @kotlinx.serialization.Serializable class com.kidory.app.**
-keepclassmembers class <1> {
    static <1>$Companion Companion;
    *** serializer();
}

# Room entities
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Media3 / ExoPlayer optional reflection
-dontwarn androidx.media3.**
