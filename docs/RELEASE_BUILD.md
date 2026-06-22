# Сборка Release APK — Diplom Chess

## Готовый APK

После успешной сборки подписанный файл находится здесь:

```
release/DiplomChess-v1.0.0-release.apk
```

Его можно передать на любое Android-устройство (Android 8.0+, API 26+) и установить вручную.

## Установка на телефон

1. Скопируйте `DiplomChess-v1.0.0-release.apk` на устройство.
2. Откройте файл через «Файлы» или мессенджер.
3. Разрешите установку из неизвестных источников, если система попросит.
4. Нажмите «Установить».

Приложение **не требует интернета** для игры.

## Параметры сборки

| Параметр | Значение |
|----------|----------|
| Package name | `com.lord.chess` |
| versionCode | `1` |
| versionName | `1.0.0` |
| minSdk | 26 (Android 8.0) |
| targetSdk | 36 |
| Подпись | Release keystore |
| Минификация | R8 + shrink resources |

## Повторная сборка

### Требования

- Android Studio (или JDK 17+ и Android SDK)
- Gradle wrapper в корне проекта

### 1. Keystore (один раз)

Если файла `release/diplomchess-release.jks` нет, создайте его:

```powershell
$keytool = "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe"
& $keytool -genkeypair -v `
  -keystore release/diplomchess-release.jks `
  -alias diplomchess `
  -keyalg RSA -keysize 2048 -validity 10000 `
  -storepass ВАШ_ПАРОЛЬ -keypass ВАШ_ПАРОЛЬ `
  -dname "CN=Diplom Chess, OU=Mobile, O=DiplomChess, L=Moscow, ST=Moscow, C=RU"
```

Скопируйте `keystore.properties.example` в `keystore.properties` и укажите пароли:

```properties
storeFile=release/diplomchess-release.jks
storePassword=ВАШ_ПАРОЛЬ
keyAlias=diplomchess
keyPassword=ВАШ_ПАРОЛЬ
```

> **Важно:** не публикуйте `keystore.properties` и `.jks` в открытый репозиторий.

### 2. Сборка

```powershell
cd c:\Users\Lord\Documents\gameForDiplom
.\gradlew assembleRelease
```

### 3. Копирование APK (опционально)

```powershell
Copy-Item app\build\outputs\apk\release\app-release.apk `
  release\DiplomChess-v1.0.0-release.apk -Force
```

## QR-код и раздача APK

1. Загрузите `release/DiplomChess-v1.0.0-release.apk` на хостинг с **прямой** HTTPS-ссылкой на файл (GitHub Releases, S3, CDN).
2. Замените URL в коде (`AppSettings.DEFAULT_APK_DOWNLOAD_URL`) или сохраните через DataStore (`UserSettingsDataSource.setApkDownloadUrl`).
3. В приложении: **Главная → Скачать приложение (QR)** — отображается QR и кнопки «Скачать» / «Поделиться».

Публикация в Google Play описана в разделе «Публикация» ниже и в [AUDIT_REPORT.md](AUDIT_REPORT.md).

## Публикация (кратко)

1. Подготовьте иконки, скриншоты, описание на русском.
2. Создайте приложение в [Google Play Console](https://play.google.com/console).
3. Загрузите AAB (`bundleRelease`) или APK для внутреннего тестирования.
4. Пройдите проверку контента и политику конфиденциальности.
5. Для распространения вне Play используйте экран QR в приложении или сайт с той же ссылкой.

## Debug-сборка

```powershell
.\gradlew assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`  
Package: `com.lord.chess.debug`

## Stockfish (опционально)

Без `libstockfish.so` игра против бота использует **встроенный бот**.  
См. [STOCKFISH_ANDROID.md](STOCKFISH_ANDROID.md).

## Проверка подписи

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\jarsigner.exe" -verify release\DiplomChess-v1.0.0-release.apk
```

## Учётные данные keystore (локальная сборка)

Для текущей локальной сборки в проекте использовались:

- **Файл:** `release/diplomchess-release.jks`
- **Alias:** `diplomchess`
- **Пароль:** см. `keystore.properties` в корне (не коммитится в git)

Перед публикацией в Google Play **создайте новый production-keystore** и храните его отдельно.
