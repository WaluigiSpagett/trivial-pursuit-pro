-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.trivialpursuit.quizpro.model.**$$serializer { *; }
-keepclassmembers class app.trivialpursuit.quizpro.model.** {
    *** Companion;
}
-keepclasseswithmembers class app.trivialpursuit.quizpro.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
