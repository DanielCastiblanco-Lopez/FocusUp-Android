# FocusUp 📚⏱️

Aplicación Android nativa (Kotlin) de productividad personal para estudiantes: gestión de tareas, temporizador Pomodoro, estadísticas con racha de días y perfil de usuario. Funciona sin conexión.

Proyecto de formación — SENA, Análisis y Desarrollo de Software (ficha 3336243). Autor: Faiber Daniel Castiblanco López.

## Módulos

| Módulo | Pantallas | Clases principales |
|---|---|---|
| Autenticación | Login, Registro | `LoginActivity`, `RegisterActivity`, `UserStorage`, `PasswordHasher` |
| Inicio | Resumen del día, racha, calendario semanal | `HomeActivity`, `StreakStorage` |
| Tareas | Lista con filtros, crear/editar | `DashboardActivity`, `TaskStorage`, `TaskFilter` |
| Pomodoro | Temporizador, alarma y notificación | `PomodoroActivity`, `PomodoroStorage`, `PomodoroAlarmScheduler` |
| Estadísticas | Semana / mes / total, resumen completo | `StatisticsActivity`, `FullSummaryActivity`, `StatsCalculator` |
| Perfil | Datos, contraseña, cerrar sesión | `ProfileActivity` |

## Arquitectura

```
com.example.focusup            → presentación (Activities, adaptadores, utilidades de UI)
com.example.focusup.domain     → lógica de negocio pura (racha, estadísticas, filtro) — probada con JUnit
com.example.focusup.data       → modelos y acceso a datos (Storage, PasswordHasher)
com.example.focusup.data.db    → Room: AppDatabase, TaskDao, UserDao
```

Patrones: Singleton (`object`, `AppDatabase.getInstance`), DAO, Fachada/Repositorio (`*Storage`), Adapter (RecyclerView).

## Tecnologías

Kotlin 2.1 · Android Studio · Gradle · Room (SQLite) · Material Design 3 · RecyclerView · Coroutines · JUnit 4.
SDK: minSdk 30 (Android 11) · targetSdk 36 · compileSdk 37.

## Pruebas

```
gradlew.bat test          # pruebas unitarias (JVM, sin emulador)
gradlew.bat connectedAndroidTest   # pruebas instrumentadas (emulador o celular)
```

34 pruebas unitarias (`PasswordHasherTest`, `PriorityTest`, `TaskFilterTest`, `StreakCalculatorTest`, `StatsCalculatorTest`) + 4 instrumentadas (`TaskDaoTest`).

## Instalación

```
git clone https://github.com/DanielCastiblanco-Lopez/FocusUp-Android.git
```
Abrir la carpeta en Android Studio, esperar la sincronización de Gradle y pulsar **Run**.
Para generar el APK: *Build > Generate App Bundles or APKs > Generate APKs* (queda en `app/build/outputs/apk/debug/`).
