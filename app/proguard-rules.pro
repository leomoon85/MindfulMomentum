# Preserve kotlinx.serialization metadata for local backup export/import
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mindfulmomentum.app.**$$serializer { *; }
-keepclassmembers class com.mindfulmomentum.app.** {
    *** Companion;
}
