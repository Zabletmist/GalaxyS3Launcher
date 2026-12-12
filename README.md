# Galaxy S III Launcher

Revisión 0.3.0 para el Samsung Galaxy S III SGH-T999N con Android 4.3 (API 18).

## Cambios de esta revisión

- Inicio minimalista con reloj más visible, fecha compacta y acentos azul/cian.
- Cajón con encabezado más claro, contador de resultados y campo de búsqueda con contraste.
- Búsqueda normalizada una vez por consulta; las etiquetas se preparan al cargar la lista.
- Iconos cargados a demanda al dibujar celdas, no al consultar todas las aplicaciones.
- Caché LRU limitada a 24 estados de iconos para evitar retener todos los iconos en memoria.
- Reciclaje de celdas con referencias directas a sus vistas, evitando búsquedas repetidas con `findViewById`.
- Lista de aplicaciones invalidada al volver al launcher, para recoger cambios realizados en otras aplicaciones.
- Formateadores de hora/fecha reutilizados y actualizados al cambiar zona horaria.
- Más pruebas de Kotlin/JVM puro para normalización, búsqueda y detección del gesto ascendente.

## Funciones presentes

- Actividad registrada como launcher `HOME`.
- Fondo negro absoluto `#000000` en la pantalla principal y en el cajón.
- Reloj y fecha compactos.
- Barra de estado oculta mediante pantalla completa de Android 4.3.
- Cajón de aplicaciones a pantalla completa, búsqueda local, contador y cuadrícula de cuatro columnas.
- Apertura del cajón mediante deslizamiento hacia arriba o el control visual inferior.
- Tecla física Menú para abrir el menú propio cuando el launcher está en primer plano.
- Atrás cierra la vista secundaria; si no hay ninguna, el launcher permanece abierto.
- Home y Recientes quedan bajo control del sistema.

Todavía no incluye ajustes configurables, dock, widgets, páginas personalizables ni panel lateral. El gesto de deslizamiento implementado se limita a abrir el cajón desde la pantalla principal.

## Compatibilidad y compilación

- `minSdk 18`, `targetSdk 28`.
- Kotlin + Android Views tradicionales; sin Jetpack Compose, AndroidX ni dependencias de interfaz externas.
- Arquitectura separada: `core/` contiene Kotlin/JVM puro sin imports de Android; `app/` contiene la integración Android y la interfaz.
- `core/` se puede compilar y probar sin Android SDK.
- Bytecode JVM 1.8; `minSdk 18` se mantiene como objetivo de instalación.
- CI: GitHub Actions, JDK 17, Gradle 8.11.1, Android Gradle Plugin 8.10.1 y Kotlin 2.2.0.
- Identificador: `com.zabletmist.galaxys3launcher`.

Ejecutar primero las pruebas Kotlin independientes:

```bash
gradle :core:test
```

Ejecutar en un entorno con Android SDK instalado:

```bash
gradle :app:assembleDebug
```

El APK de depuración se genera en:

`app/build/outputs/apk/debug/app-debug.apk`

## Verificación pendiente

La compilación Android y las pruebas de proyecto deben ejecutarse en GitHub Actions. La compilación local del módulo Kotlin puro no sustituye ese resultado. Tampoco demuestra compatibilidad real con el Galaxy S III. Hay que instalar y probar en el SGH-T999N con Android 4.3:

1. Seleccionarlo como launcher predeterminado.
2. Confirmar que la barra de estado se oculta en el launcher y se comporta normalmente al abrir otras aplicaciones.
3. Confirmar negro `#000000` en toda el área controlada por el launcher.
4. Abrir el cajón con deslizamiento hacia arriba y con el control inferior.
5. Probar búsqueda, cuadrícula, apertura de aplicaciones y botón Atrás.
6. Probar Menú izquierdo.
7. Confirmar que Home y la pulsación prolongada de Home siguen abriendo Inicio y Recientes del sistema.
8. Observar estabilidad y consumo de memoria durante desplazamientos largos del cajón.

La tecla Menú debe comprobarse en el firmware concreto: algunas ROM pueden gestionar las teclas capacitivas de forma distinta.

Versión: `versionCode 4`, `versionName 0.3.0`. No considerar la revisión terminada hasta que pasen GitHub Actions y las pruebas en el dispositivo.
