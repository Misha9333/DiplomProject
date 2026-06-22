# Development roadmap

## 1. Planning

Time: 2-3 days.

Goals:

- Define game modes, target audience, monetization, release scope.
- Decide MVP vs post-release features.
- Prepare UX flows for local game, AI game, training, settings, saves.

Tasks:

- Write feature list and priority.
- Define board themes, piece sets, difficulty levels.
- Decide whether Firebase accounts are in v1 or v2.

Best practices:

- Keep MVP playable: local chess, save/continue, AI, basic training.
- Push online multiplayer and cloud features to a later release unless required.

Common mistakes:

- Starting with UI polish before chess rules are reliable.
- Adding Firebase before there is real user data worth syncing.

## 2. Architecture

Time: 2-4 days.

Goals:

- Create modular Gradle structure.
- Keep chess engine Android-free.
- Define state and event patterns.

Tasks:

- Set up `:app`, `:core:*`, `:feature:*`.
- Add Hilt, Room, DataStore, Navigation Compose.
- Add lint, test dependencies, CI later.

Best practices:

- Domain code must be testable with plain JVM tests.
- Repositories hide persistence implementation.

Common mistakes:

- Passing Android `Context` into domain logic.
- Putting move validation inside Compose.

## 3. Chess engine

Time: 1-2 weeks.

Goals:

- Implement legal chess rules.
- Make rules deterministic and well tested.

Tasks:

- Board model, pieces, moves.
- Legal move generation.
- Check, checkmate, stalemate.
- Castling, en passant, promotion.
- Undo and FEN.
- Add SAN/PGN later.

Best practices:

- Start with FEN fixtures and unit tests.
- Test edge cases before UI animation.

Common mistakes:

- Generating pseudo-legal moves and forgetting king safety.
- Mishandling castling through check.
- Treating en passant as a normal capture.

## 4. Board UI

Time: 1 week.

Goals:

- Build a responsive Compose board.
- Support highlighting, selection, last move, captured pieces.

Tasks:

- Board component with fixed 1:1 aspect ratio.
- Square tap handling.
- Legal move dots and capture hints.
- Light and dark themes.

Best practices:

- Keep board state immutable.
- Use stable sizes to avoid layout shift.
- Avoid doing move generation inside Composables.

Common mistakes:

- Letting text or pieces resize the board.
- Recomputing heavy data on every recomposition.

## 5. Local multiplayer

Time: 1 week.

Goals:

- Two players on one phone.
- Auto board rotation.
- Timers and move history.

Tasks:

- Add clock model and clock ViewModel logic.
- Add time controls: bullet, blitz, rapid, custom.
- Save and restore game state.

Best practices:

- Store clock state with saved games.
- Use monotonic time for timers.

Common mistakes:

- Using wall-clock time for chess clocks.
- Losing the clock after process death.

## 6. AI

Time: 1-2 weeks.

Goals:

- Add Stockfish-based bot.
- Add easy, medium, hard, expert levels.

Tasks:

- Package native Stockfish binaries per ABI.
- Add UCI adapter.
- Add ELO, depth, move-time settings.
- Add AI turn orchestration in ViewModel/use case.

Best practices:

- Run engine IO on `Dispatchers.IO`.
- Serialize commands with a mutex.
- Keep engine process alive per match.
- Cancel analysis when user exits.

Common mistakes:

- Calling Stockfish on the main thread.
- Starting a new process for every move.
- Using too high depth on low-end phones.

## 7. Training

Time: 2-3 weeks.

Goals:

- Teach rules and tactics interactively.
- Track progress and achievements.

Tasks:

- Lesson catalog.
- Puzzle catalog.
- Solution verifier.
- Progress persistence.
- Hints, retries, XP, achievements.

Best practices:

- Store lessons as versioned data.
- Keep puzzle verification engine-based, not string-only.

Common mistakes:

- Hardcoding lessons into UI.
- Not versioning progress when lessons change.

## 8. Saves

Time: 3-5 days.

Goals:

- Autosave current game.
- Saved games list.
- Match history.

Tasks:

- Room repository.
- Save FEN after every move.
- Store move list and final result.

Best practices:

- Save small structured data, not giant UI state.
- Use Flow for saved game lists.

Common mistakes:

- Blocking UI while saving.
- Not migrating database schema.

## 9. Animation, audio, haptics

Time: 1 week.

Goals:

- Smooth moves and polished feedback.

Tasks:

- Piece movement animation.
- Capture/check/checkmate effects.
- Sound toggle.
- Haptic toggle.

Best practices:

- Respect system settings and user toggles.
- Keep animations short.

Common mistakes:

- Animations that delay actual game state.
- Sounds without mute option.

## 10. Performance

Time: 1 week.

Goals:

- Avoid jank, ANR, memory leaks, battery drain.

Tasks:

- Profile recomposition.
- Cache derived board UI data.
- Tune Stockfish depth and move time.
- Stop engine when game screen leaves.

Best practices:

- Keep Composables stateless.
- Use `remember` only for UI-only derived data.
- Avoid storing Activity references.

Common mistakes:

- Running engine forever in background.
- Recreating Stockfish process on recomposition.

## 11. Testing

Time: 1-2 weeks.

Goals:

- Confidence before release.

Tasks:

- Unit tests for engine.
- Repository tests with Room in memory.
- Compose UI tests for board interactions.
- Manual test matrix on phones/tablets.

Best practices:

- Add FEN regression tests for every fixed bug.
- Test promotion, pins, discovered checks, castling edge cases.

Common mistakes:

- Testing only happy paths.
- Skipping process death restore.

## 12. Release preparation

Time: 3-5 days.

Goals:

- Build release APK/AAB.
- Prepare Play Store assets.

Tasks:

- App icon.
- Privacy policy.
- Store listing.
- Signed release.
- Crash reporting.

Best practices:

- Use Play App Signing.
- Test release build, not only debug.

Common mistakes:

- Shipping without minification testing.
- Forgetting privacy disclosures for analytics/crash tools.

## 13. Google Play publication

Time: 2-5 days plus review time.

Goals:

- Publish internal test, closed test, then production.

Tasks:

- Create app in Play Console.
- Upload AAB.
- Fill Data Safety.
- Run internal testing.
- Roll out gradually.

Best practices:

- Start with internal testing.
- Monitor crashes and ANR before full rollout.

Common mistakes:

- Releasing to production before testing signing, restore, and offline behavior.
