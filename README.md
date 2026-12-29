# Footbreaker

Juego de fútbol 3D para móvil. El juego está en `web/index.html` y los dibujos de los cromos en `web/cromos/` y los de las botas en `web/botas/`; el resto lo mete en una app de Android que funciona sin internet.

## Compilar

Cada cambio en `main` compila solo. También a mano: **Actions → Compilar APK → Run workflow**.
El resultado está al final de cada compilación, en **Artifacts → Footbreaker** (un `.zip` con `Footbreaker.apk` dentro). Hay que haber iniciado sesión en GitHub.

## Firma

`firma/pruebas.keystore` es una clave de pruebas y es pública (contraseña `android`). Permite actualizar la app sin perder la partida. Para Google Play hace falta otra clave, privada, que no debe subirse aquí.
