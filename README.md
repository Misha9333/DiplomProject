# Diplom Chess

Android-приложение для игры в шахматы на Kotlin с Jetpack Compose, Clean Architecture, MVVM, Coroutines, Flow/StateFlow, Room, DataStore, Navigation Compose, Hilt и адаптером Stockfish UCI.

## Текущая версия

Проект включает полноценный игровой клиент с современным интерфейсом:

- Модульная архитектура Android-проекта
- Чистый Kotlin-движок с генерацией легальных ходов
- Правила: шах, мат, пат, рокировка, взятие на проходе, превращение, отмена хода, FEN
- Главный экран с быстрым доступом к режимам игры
- Игра вдвоём на одном устройстве
- Игра против бота (Stockfish или встроенный fallback-бот)
- 8 уровней сложности бота (от «Новичок» до «Легенда»)
- Современный UI: темы доски, glassmorphism, анимация ходов
- Профиль игрока: Elo, статистика, история партий
- Room для сохранённых игр и истории матчей
- DataStore для настроек и профиля
- Модуль тренировок: задачи и проверка решений

## Модули

| Модуль | Назначение |
|--------|------------|
| `:app` | Точка входа, навигация, DI, тема Material |
| `:core:chess` | Чистая Kotlin-логика шахмат |
| `:core:database` | Room: сущности, DAO, репозитории |
| `:core:datastore` | Настройки пользователя (DataStore) |
| `:core:stockfish` | UCI-обёртка Stockfish + встроенный бот |
| `:feature:game` | UI доски, экран игры, ViewModel |
| `:feature:home` | Главный экран |
| `:feature:profile` | Профиль и история партий |
| `:feature:training` | Модель уроков и задач |

## Стек

- **Kotlin** — основной язык, типобезопасный движок
- **Jetpack Compose** — декларативный UI, анимации, темы
- **MVVM + StateFlow** — предсказуемое состояние экранов
- **Clean Architecture** — chess-логика отделена от Android
- **Room** — реляционные данные (игры, история)
- **DataStore** — настройки и профиль
- **Hilt** — внедрение зависимостей
- **Navigation Compose** — навигация между экранами
- **Stockfish** — сильный движок (опционально, через native-бинарник)

## Сборка Release APK

Подробная инструкция: **[docs/RELEASE_BUILD.md](docs/RELEASE_BUILD.md)**

```powershell
.\gradlew assembleRelease
```

Готовый подписанный APK: `release/DiplomChess-v1.0.0-release.apk`

| Параметр | Значение |
|----------|----------|
| applicationId | `com.lord.chess` |
| versionName | `1.0.0` |
| versionCode | `1` |
| minSdk | 26 (Android 8+) |


### Stockfish (опционально)

Без native-бинарника игра против бота работает через **встроенный бот**. Для подключения Stockfish поместите `libstockfish.so` в:

```
core/stockfish/src/main/jniLibs/arm64-v8a/libstockfish.so
core/stockfish/src/main/jniLibs/armeabi-v7a/libstockfish.so
core/stockfish/src/main/jniLibs/x86_64/libstockfish.so
```

Подробнее: [docs/STOCKFISH_ANDROID.md](docs/STOCKFISH_ANDROID.md)

## Навигация

```
Главная → Выбор режима → Игра
        → Профиль
```

## Режимы игры

- **Игра вдвоём** — два игрока на одном телефоне
- **Игра против бота** — выбор уровня сложности, автоматические ходы с задержкой
- **Тренировочные задачи** — в разработке (заглушка на главном экране)

## Документация

- [Архитектура](docs/ARCHITECTURE.md)
- [Roadmap](docs/ROADMAP.md)
- [Stockfish на Android](docs/STOCKFISH_ANDROID.md)
- [Чеклист релиза](docs/RELEASE_CHECKLIST.md)

## Лицензия

Учебный проект для дипломной работы.
