# Règles ProGuard/R8 spécifiques à CaisseFlow.
# Les règles par défaut d'Android/AGP couvrent déjà AndroidX ; on ajoute ici ce qui concerne
# la sérialisation Gson (DTO taux de change) et les modèles Room/Firebase qui doivent
# conserver leurs noms de champs pour la (dé)sérialisation par réflexion.

# Gson : conserve les champs génériques et les DTO réseau.
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.caisseflow.app.data.remote.dto.** { *; }
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken

# Room : les entités et DAO sont référencées par annotation processing, pas de réflexion runtime
# nécessitant des règles supplémentaires au-delà des consumer-rules embarquées par Room.

# Firebase Realtime Database sérialise les entités par réflexion : on garde leurs champs/ctors.
-keepclassmembers class com.caisseflow.app.data.local.entity.** {
    public <init>();
    <fields>;
}

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-keepattributes Exceptions
