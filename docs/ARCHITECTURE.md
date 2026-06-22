# Architecture

## Layering

The project uses Clean Architecture with feature modules:

- UI layer: Compose screens, reusable components, ViewModels.
- Domain layer: chess models, rules, use cases, repository contracts.
- Data layer: Room, DataStore, future Firebase implementations.
- Engine layer: Stockfish UCI adapter and AI configuration.

The most important rule: UI never validates chess rules itself. UI emits events like square tapped, undo, new game. ViewModel transforms those events into domain calls. The domain engine returns a new immutable `GameSnapshot`.

## State management

`GameViewModel` owns `StateFlow<GameUiState>`.

The UI observes state with `collectAsStateWithLifecycle()`. Composables are pure render functions:

- `ChessBoard` renders board squares and pieces.
- `CapturedPiecesRow` renders material taken from move history.
- `GameScreen` arranges board, status, and controls.

This approach prevents hidden UI state from drifting away from the real game state.

## Event system

Current events are direct ViewModel functions:

- `onSquareTapped(square)`
- `newGame()`
- `undoMove()`
- `toggleBoard()`
- `toggleAutoRotate()`

When the game grows, replace these with a sealed `GameAction` if analytics, logging, or replay are needed.

## Module boundaries

`:core:chess`

- No Android imports.
- Contains `Board`, `Piece`, `Move`, `GameSnapshot`, `GameEngine`, `LegalMoveGenerator`, `Fen`.
- Unit tests run on the JVM without emulator.

`:feature:game`

- Depends on `:core:chess`.
- Contains Compose UI and ViewModel.
- Does not know about Room, DataStore, Firebase, or Stockfish internals.

`:core:database`

- Owns Room entities and DAOs.
- Stores saved games as FEN plus move history.

`:core:datastore`

- Owns user settings such as theme, sounds, vibration, AI ELO, AI depth.

`:core:stockfish`

- Owns UCI process lifecycle.
- Keeps blocking IO on `Dispatchers.IO`.
- Serializes engine commands with `Mutex`.

`:feature:training`

- Owns lesson and puzzle models.
- Uses `GameEngine` to verify solutions.

## Naming conventions

- Immutable state objects end with `State` or `Snapshot`.
- Room classes end with `Entity`, `Dao`, or `Database`.
- Domain actions use verbs: `play`, `undo`, `legalMovesFrom`.
- Compose entry points use `Route` for ViewModel wiring and `Screen` for stateless UI.

## Production next steps

- Wire autosave into `GameViewModel` through `SavedGameRepository`.
- Add settings repository around `UserSettingsDataSource`.
- Add use cases: `SaveGameUseCase`, `LoadGameUseCase`, `ObserveSettingsUseCase`.
- Add a proper move notation module for SAN/PGN.
- Add feature modules for AI setup, training UI, settings, match history.
- Add UI tests for board interactions and engine tests for pinned pieces, checks, and draw rules.
