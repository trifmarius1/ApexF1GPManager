-keepattributes *Annotation*, InnerClasses, Signature, Exception
-keep class com.apex.gpm26.model.** { *; }
-keep class com.apex.gpm26.career.** { *; }
-keep class com.apex.gpm26.seed.** { *; }
-keep class com.apex.gpm26.legal.** { *; }
-keep class com.apex.gpm26.** { *; }
-keepclassmembers class ** {
    @kotlinx.serialization.SerialName <fields>;
}
-keep @kotlinx.serialization.Serializable class ** { *; }
-dontwarn org.bouncycastle.**
-dontwarn javax.annotation.**
-dontwarn org.slf4j.**
-keep class androidx.room.** { *; }
