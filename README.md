# Galaxy S III Launcher

Primera base de desarrollo para el Samsung Galaxy S III SGH-T999N con Android 4.3 (API 18).

## Estado de esta base

Incluye:
- Actividad registrada como launcher `HOME`.
- Fondo negro absoluto `#000000`.
- Reloj y fecha compactos.
- Cajón básico con aplicaciones iniciables, ordenadas alfabéticamente.
- Tecla física Menú para abrir el menú propio cuando la actividad está en primer plano.
- Atrás cierra los diálogos; si no hay una vista secundaria abierta, el launcher permanece en inicio.
- Home y Recientes quedan bajo control del sistema.

Todavía no incluye ajustes configurables, dock, widgets, páginas, gestos ni panel lateral.

## Compatibilidad y compilación

- `minSdk 18`, `targetSdk 28`.
- Kotlin + Android Views tradicionales; sin Jetpack Compose, AndroidX ni dependencias de interfaz externas.
- Bytecode JVM 1.8; `minSdk 18` se mantiene como objetivo de instalación.
- Compilación CI: GitHub Actions, JDK 17, Gradle 8.11.1, Android Gradle Plugin 8.10.1 y Kotlin 2.2.0.
- Identificador: `com.zabletmist.galaxys3launcher`.

Ejecutar en un entorno con Android SDK instalado:

```bash
gradle :app:assembleDebug
```

El APK de depuración se genera en:

`app/build/outputs/apk/debug/app-debug.apk`

## Verificación pendiente

La compilación todavía debe ejecutarse en CI. La configuración del toolchain es coherente según las matrices oficiales de compatibilidad, pero eso no demuestra compatibilidad real con el Galaxy S III. Hay que instalar y probar en el SGH-T999N con Android 4.3:
1. Seleccionarlo como aplicación de inicio predeterminada.
2. Confirmar negro `#000000` en toda el área del launcher.
3. Abrir aplicaciones desde el cajón.
4. Probar Menú izquierdo y Atrás derecho.
5. Confirmar que Home y la pulsación prolongada de Home siguen abriendo Inicio y Recientes del sistema.

La tecla Menú debe comprobarse en el firmware concreto: algunas ROM pueden gestionar las teclas capacitivas de forma distinta.
