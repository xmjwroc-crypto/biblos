# Reguły R8 dla wersji release aplikacji Biblos.

# kotlinx.serialization: zachowaj serializery klas zapisujących postępy
# (CourseProgress, ReviewItem, Stats, Word). Bez tego odczyt zapisanych postępów
# mógłby nie działać po zaciemnieniu kodu.
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.**

-keepclassmembers @kotlinx.serialization.Serializable class pl.biblos.app.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class pl.biblos.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class pl.biblos.app.**$$serializer { *; }

# Zachowaj czytelne numery linii w raportach awarii w Play Console.
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
