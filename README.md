# Launcher TV

Launcher liviano para Android TV (Hitachi y compatibles), pensado para control remoto (D-pad). Kotlin puro, sin frameworks pesados.

## Qué hace

- Lista todas las apps instaladas (prioriza las entradas de TV / *leanback*, y cae a las normales si no hay).
- Navegación 100% con D-pad: foco con borde + escala, OK para abrir, **OK largo** para el menú de la app.
- Reloj y fecha en pantalla.
- **Personalización** (botón *Ajustes*):
  - Tema: Sistema / Claro / Oscuro.
  - Color de acento (paleta de 10).
  - Fondo propio desde una imagen de la tele.
  - Disposición: grilla o fila horizontal.
  - Favoritos (van primero), ocultar apps y reordenar — desde el **OK largo** sobre cada app.

Todo se guarda en `SharedPreferences`, sin base de datos ni red.

## Cómo obtener el APK

No necesitás entorno de Android local. Hay dos caminos.

### Opción A — GitHub Actions (sin instalar nada)

1. Creá un repo en GitHub y subí esta carpeta tal cual (incluye `.github/workflows/build.yml`).
2. En **Actions**, corré el workflow *Build APK* (corre solo con cada push, o a mano con *Run workflow*).
3. Cuando termina, descargá el artifact **tv-launcher-debug-apk** → adentro está `app-debug.apk`.

Comandos rápidos para subirlo:

```bash
cd tv-launcher
git init && git add . && git commit -m "Launcher TV"
git branch -M main
git remote add origin git@github.com:TU_USUARIO/tv-launcher.git
git push -u origin main
```

### Opción B — Android Studio

1. Abrí la carpeta `tv-launcher` en Android Studio (Hedgehog o más nuevo).
2. Dejá que sincronice Gradle (descarga el wrapper y el SDK que falte solo).
3. **Build → Build APK(s)**, o conectá la tele por ADB y dale *Run*.

## Instalar en la tele (sideload)

El APK es *debug*, así que alcanza con habilitar orígenes desconocidos.

- **Con la app Downloader** (o un pendrive + explorador de archivos): copiá el `app-debug.apk` y abrilo para instalar.
- **Con ADB** (tele y PC en la misma red, *Depuración por ADB* activada en Opciones de desarrollador):

```bash
adb connect IP_DE_LA_TELE:5555
adb install -r app-debug.apk
```

## Ponerlo como launcher por defecto

Depende del firmware de Hitachi:

- **Lo más simple:** apretá el botón *Home* del control. Android pregunta qué app usar como inicio → elegí *Launcher TV* y *Siempre*.
- Si no aparece el diálogo, por ADB:

  ```bash
  adb shell cmd package set-home-activity com.claudio.tvlauncher/.HomeActivity
  ```

- En algunas Google TV el *Home* del sistema no se puede reemplazar del todo. En ese caso se usa un remapeador de botones (ej. *Button Mapper*) para que un botón del control abra este launcher, o se accede desde la lista de apps.

Para volver al launcher original: repetí el paso de *Home* y elegí el de fábrica, o `set-home-activity` con el paquete original.

## Notas técnicas

- `minSdk 21`, `targetSdk 34`. Dependencias: core-ktx, appcompat, recyclerview, constraintlayout, material.
- `QUERY_ALL_PACKAGES` para poder enumerar apps en Android 11+.
- Para firmar un release (Play/distribución), configurá un `signingConfig` en `app/build.gradle.kts`; para uso personal el `assembleDebug` ya corre.
