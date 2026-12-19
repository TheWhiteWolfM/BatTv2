# Reglas del proyecto BatTv2 (`TheWhiteWolfM/BatTv2`)

## Publicación automática en GitHub tras cada nueva versión
El usuario autorizó explícitamente subir automáticamente los cambios validados al repositorio remoto `origin` (`https://github.com/TheWhiteWolfM/BatTv2.git`, rama `main`) cada vez que finalice y se verifique una nueva versión o corrección en Bat TV Next.

Al terminar cualquier nueva versión o conjunto de cambios solicitados por el usuario:
1. **Sincronizar extensión -> workflow CI (si se tocó `battv_shield_v61`)**:
   - En este repositorio, GitHub Actions genera `android-geckoview/app/src/main/assets/extensions/battv_shield_v61/` durante el build desde los heredocs de `.github/workflows/build-apk.yml` (`EOF_NOOP_JS`, `EOF_MANIFEST`, `EOF_BG`, `EOF_CONTENT`, `EOF_VAST` con indentación exacta de 10 espacios y saltos de línea `LF`).
   - Si modificas archivos locales en `android-geckoview/app/src/main/assets/extensions/battv_shield_v61/`, actualiza también esos heredocs en `.github/workflows/build-apk.yml` y valida que el YAML parsee sin errores y mantenga saltos `LF`.
2. **Verificar compilación/pruebas antes de subir**:
   - Ejecuta las comprobaciones correspondientes (sintaxis YAML/JS/Kotlin, pruebas aplicables y, si es posible, compilación Gradle o checks del repositorio).
   - Nunca hagas push si una verificación crítica falla o deja el workflow roto.
3. **Subir automáticamente a `origin/main`**:
   - Revisa `git status --short` antes de hacer staging.
   - Nunca subas cachés locales (`.gradle/`), binarios compilados (`*.apk`, `build/`), `local.properties` ni archivos temporales (`codigo_battv.txt`).
   - Haz staging solo de los archivos de código fuente, configuración y workflow modificados (`git add <archivos>` o `git add -u` más archivos nuevos necesarios).
   - Crea un commit descriptivo y conciso con `git commit -m "..."` y ejecuta `git push origin main` (con `--rebase` previo solo si el remoto avanzó, verificando conflictos antes).
   - Al terminar, confirma al usuario el hash del commit subido y que GitHub Actions iniciará la compilación del APK.
