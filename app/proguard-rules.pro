# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.samsara.udaya.**$$serializer { *; }
-keepclassmembers class com.samsara.udaya.** {
    *** Companion;
}
-keep enum com.samsara.udaya.domain.model.** { *; }

# Preserve dynamic resource lookup by name (LocaleHelper.stringByKey)
-keepclassmembers class com.samsara.udaya.R$string {
    public static <fields>;
}

# Ktor / SLF4J optional annotations
-dontwarn org.slf4j.**
-dontwarn io.ktor.**
