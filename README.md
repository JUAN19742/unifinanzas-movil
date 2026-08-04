# UniFinanzas — Mobile

App nativa de Android (Kotlin + Jetpack Compose, Material 3) para UniFinanzas.

## Arquitectura

MVVM sencillo, sin framework de inyección de dependencias (Hilt/Dagger) — un `AppContainer` manual en `di/` arma todo a mano, fácil de seguir de punta a punta.

```
app/src/main/java/com/unifinanzas/mobile/
├── data/
│   ├── remote/          -> Retrofit: CognitoApi, UsersApi, FinanceApi, DTOs
│   ├── auth/             -> TokenStore (DataStore), AuthRepository
│   └── repository/       -> UserRepository, TransactionRepository, GoalRepository
├── di/                   -> AppContainer (wiring manual), ViewModelFactory genérica
├── ui/
│   ├── theme/             -> Material 3, tema oscuro
│   ├── navigation/        -> NavGraph con barra inferior
│   ├── components/        -> StatCard, TransactionRow, GoalCard, TopBar
│   └── screens/           -> login, dashboard, transactions, goals (+ detalle)
└── MainActivity.kt
```

## Cómo se autentica

La app abre la **pantalla oficial de Cognito (Hosted UI)** en una pestaña del navegador integrada (Custom Tabs) — ahí mismo el usuario inicia sesión **o se registra** (la página de Cognito ya trae ambos enlaces). Cuando termina, Cognito redirige de vuelta a la app (`unifinanzas://callback?code=...`), y la app intercambia ese código por el token — con PKCE, sin necesitar ningún secreto en el APK. El backend nunca ve ninguna contraseña, solo recibe el `access_token` resultante en cada petición.

### Paso obligatorio en la consola de AWS (antes de probar)

Cognito rechaza cualquier redirección hacia una URL que no tengas registrada explícitamente:

1. AWS Console → Cognito → tu User Pool → **App clients** → tu cliente → **Editar**
2. En **"URL de devolución de llamadas permitidas"**, agrega una línea nueva (sin borrar las que ya tenías de Postman):
   ```
   unifinanzas://callback
   ```
3. Guarda

Sin este paso, vas a ver un error de Cognito tipo "redirect_mismatch" al intentar iniciar sesión.

## Cómo correrla

1. Abre la carpeta en **Android Studio** (Hedgehog o más reciente)
2. Deja que sincronice Gradle
3. Corre en un **emulador** — el proyecto ya apunta a `http://10.0.2.2:8080/`, el alias que usa el emulador para llegar a tu propia máquina (donde corre `docker compose` del backend)
4. Asegúrate de que el backend (`ae_2026_01_rueda_1462_unifinanzas`) esté corriendo con `docker compose up` **antes** de abrir la app

### Si vas a probar en un celular físico (no emulador)

1. Cambia `ApiConfig.BACKEND_BASE_URL` a la IP de tu computadora en la red local (ej. `http://192.168.1.50:8080/`)
2. Agrega esa misma IP en `res/xml/network_security_config.xml` (Android bloquea HTTP plano por defecto — esa excepción solo debe existir para desarrollo local, nunca en una app real)
3. Tu celular y tu computadora deben estar en la misma red Wi-Fi

## Un detalle honesto

Este código se escribió sin poder compilarlo (no hay Android Studio/SDK disponible en el entorno donde se generó) — ábrelo, corre **Build → Make Project**, y si algo no compila a la primera, es información valiosa: la mayoría de estos errores en Compose suelen ser imports faltantes o una versión de librería que no calza exactamente, fáciles de arreglar una vez los veas en el IDE.

## Estado

- [x] Login contra Cognito
- [x] Dashboard con resumen de ingresos/gastos y metas activas
- [x] Transacciones: listar, crear, eliminar (borrado lógico en el backend)
- [x] Metas: listar, crear, ver detalle con historial de aportes, aportar (eligiendo la transacción de origen)
- [ ] Editar transacciones/metas existentes (el backend ya lo soporta, falta la pantalla)
- [x] Cerrar sesión (botón en el Dashboard)
