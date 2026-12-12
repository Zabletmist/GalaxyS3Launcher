# Galaxy S III Launcher

Segunda revisión de desarrollo para el Samsung Galaxy S III SGH-T999N con Android 4.3 (API 18).

## Estado de esta base

Incluye:
- Actividad registrada como launcher `HOME`.
- Fondo negro absoluto `#000000`.
- Reloj y fecha compactos.
- Barra de estado oculta en la pantalla del launcher mediante pantalla completa de Android 4.3.
- Cajón de aplicaciones a pantalla completa, con búsqueda local, contador y cuadrícula de cuatro columnas.
- Apertura del cajón mediante deslizamiento hacia arriba o un control discreto en el inicio.
- Tecla física Menú para abrir el menú propio cuando la actividad está en primer plano.
- Atrás cierra los diálogos; si no hay una vista secundaria abierta, el launcher permanece en inicio.
- Home y Recientes quedan bajo control del sistema.

Todavía no incluye ajustes configurables, dock, widgets, páginas personalizables ni panel lateral. El gesto de deslizamiento implementado se limita a abrir el cajón desde la pantalla principal.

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
2. Confirmar que la barra de estado desaparece al estar en el launcher y vuelve a comportarse normalmente al abrir otras aplicaciones.
3. Confirmar negro `#000000` en toda el área del launcher.
4. Abrir el cajón con deslizamiento hacia arriba y con el control discreto.
5. Probar búsqueda, cuadrícula, apertura de aplicaciones y botón Atrás.
6. Probar Menú izquierdo.
7. Confirmar que Home y la pulsación prolongada de Home siguen abriendo Inicio y Recientes del sistema.

La tecla Menú debe comprobarse en el firmware concreto: algunas ROM pueden gestionar las teclas capacitivas de forma distinta.
