# Cubic Battle 4 — Android Launcher (Java) + Game Core (C)

Официальный Android-лаунчер и клиент **Cubic Battle 4**.

## Архитектура проекта

- **Лаунчер (`platform/android/java/com/cb4/`)** — написан на **Java** (Android SDK, `minSdk 26`, без тяжёлых внешних зависимостей):
  - `LauncherActivity` — адаптивная точка входа (`MAIN` / `LAUNCHER`): боковая панель навигации (Navigation Rail) в горизонтальном режиме и нижняя панель (Bottom Bar) в вертикальном.
  - `LauncherHubPages` — главный хаб **Cubic Battle 4** (обложка, выбор канала сборки `Alpha 1.0 / Nightly Vulkan / Solo Test`, статус нативного ядра `libcb_game.so`, карточки бойцов *Ordinary, Azum, Santa, ebuC, Astra*) и вкладка патчноутов/новостей.
  - `LauncherSettingsPages` — настройки запуска (язык `RU/EN`, громкость музыки, хитбоксы, зимняя арена, счётчик FPS, фоновые уведомления) и экран профиля игрока.
  - `LauncherConfig` — атомарно читает и записывает `settings.dat`, а также отображает данные `progress.dat` и `auth.dat`, полностью совместимые с C-клиентом.
- **Игровой движок (`src/game/`, `src/engine/`, `src/platform/android/`)** — написан на чистом **C99 + Vulkan**:
  - `GameActivity` (`NativeActivity`) — принимает управление от лаунчера при наличии собранной библиотеки `libcb_game.so`. Если APK собран в режиме интерфейса лаунчера (без `libcb_game.so`), кнопка запуска сохраняет конфигурацию и показывает статус готовности моста.

## Сборка APK

### 1. Только интерфейс лаунчера на Java (по умолчанию)

Требуются JDK 17 и Android SDK (`platforms/android-34` или `android-35` и `build-tools/34.0.0`):

```bash
export ANDROID_HOME=/path/to/android-sdk
python3 tools/build_apk.py --out CB4-Launcher.apk
```

### 2. Полная сборка (Java-лаунчер + C/Vulkan-игра `libcb_game.so`)

При наличии Android NDK (`r25c`+):

```bash
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_NDK_ROOT=/path/to/android-ndk
python3 tools/build_apk.py --with-native --out CB4-Full.apk
```

### GitHub Actions CI

Workflow `.github/workflows/main.yml` автоматически проверяет код и собирает подписанный `CB4-Launcher.apk` при каждом `push`, а при ручном запуске (`workflow_dispatch`) позволяет включить опцию `include_native: true` для упаковки вместе с `libcb_game.so`.
