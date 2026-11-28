# Keep enum names used by Room converters and backup JSON.
-keepclassmembers enum * { *; }

# Kotlin serialization
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod, MethodParameters
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.lifeos.app.data.local.entity.**$$serializer { *; }
-keepclassmembers class com.lifeos.app.data.local.entity.** {
    *** Companion;
}
-keepclasseswithmembers class com.lifeos.app.data.local.entity.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
