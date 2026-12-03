# Reglas de R8 para la version release.
# Los DTO se leen con Gson por reflexion: si R8 renombra sus campos, el JSON no se puede leer.
-keep class com.upb.exploradormercado.data.remote.** { *; }
