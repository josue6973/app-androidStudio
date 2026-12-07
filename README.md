# Saldo Real

Aplicación Android en Java para registrar ingresos, gastos variables y gastos fijos, y calcular cuánto dinero queda realmente libre:

```text
Saldo Real Libre = ingresos - gastos fijos - gastos variables
```

Los movimientos se guardan localmente en SQLite, por lo que permanecen al cerrar y volver a abrir la app. El historial muestra concepto, tipo, fecha y monto, y permite eliminar registros.

## Requisitos

- Android Studio compatible con Android Gradle Plugin 9.3.3.
- JDK 25 para ejecutar Gradle desde la terminal; Android Studio puede usar su JDK integrado compatible.
- Android SDK Platform 37.
- Un emulador o teléfono con Android API 30 o superior.
- Git, si vas a clonar el repositorio desde la terminal.

## Clonar el proyecto

```bash
git clone https://github.com/josue6973/app-androidStudio.git
cd app-androidStudio
```

## Instalar y ejecutar con Android Studio

1. Abre Android Studio.
2. Selecciona **Open** y elige la carpeta `app-androidStudio`.
3. Espera a que termine la sincronización de Gradle.
4. Conecta un teléfono con depuración USB activada o inicia un emulador.
5. Pulsa **Run** para compilar e instalar la app.

## Compilar desde la terminal

En macOS o Linux:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

En Windows:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Para compilar fuera de Android Studio, Gradle necesita localizar el Android SDK mediante la variable `ANDROID_HOME` o un archivo `local.properties` con `sdk.dir`. Ese archivo es local y no debe subirse al repositorio.

## Cómo usar la app

1. **Gastos fijos mensuales:** escribe un concepto, por ejemplo `Renta`, captura el monto y pulsa **+ Fijo**.
2. **Movimiento diario:** escribe el concepto y el monto, elige **Ingreso** o **Gasto variable** y pulsa **Agregar movimiento**.
3. Revisa el panel superior para ver ingresos, gastos fijos, gastos variables y el Saldo Real Libre.
4. En **Historial de movimientos**, pulsa **✕** junto a un registro para eliminarlo después de confirmar.

Los montos deben ser mayores que cero y pueden tener hasta dos decimales. Se aceptan formatos como `1250`, `1250.50` y `1250,50`; no uses signo ni separadores de miles.

## Datos y limitaciones actuales

- No requiere cuenta, conexión a internet ni permisos especiales.
- Los datos se almacenan en una base SQLite local del dispositivo. La restauración mediante copias de seguridad de Android depende de la configuración del teléfono.
- Los totales son acumulados: todavía no se separan ni reinician automáticamente por mes.
- Cada gasto fijo registrado se descuenta una vez del saldo acumulado. Si ya no aplica, elimínalo desde el historial.

## Estructura principal

- `MainActivity.java`: interfaz y coordinación de la pantalla principal.
- `MovimientoDbHelper.java`: persistencia local con SQLite.
- `Movimiento.java` y `TipoMovimiento.java`: modelo de datos.
- `MoneyParser.java`: validación y conversión de montos a centavos.
- `SaldoCalculator.java`: cálculo de totales y saldo.
- `app/src/test/`: pruebas unitarias de validación y cálculo.
