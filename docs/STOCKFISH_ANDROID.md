# Stockfish on Android

## Recommended packaging

Use native binaries per ABI:

```text
core/stockfish/src/main/jniLibs/arm64-v8a/libstockfish.so
core/stockfish/src/main/jniLibs/armeabi-v7a/libstockfish.so
core/stockfish/src/main/jniLibs/x86_64/libstockfish.so
```

Even though the file is named `.so`, it can be a native executable packaged as a native library. Android extracts native libraries to `applicationInfo.nativeLibraryDir`, where `StockfishEngine` looks first.

The asset-copy fallback in `StockfishEngine` is useful for local experiments, but production should prefer `jniLibs`. Modern Android versions restrict executing binaries from writable app storage.

## UCI flow

The adapter speaks Universal Chess Interface:

```text
uci
isready
ucinewgame
position fen <fen>
go movetime 700
bestmove e2e4 ponder e7e5
quit
```

## Difficulty

Current levels:

- Easy: ELO 700, depth 4, short move time.
- Medium: ELO 1200, depth 8.
- Hard: ELO 1800, depth 12.
- Expert: ELO 2400, depth 18.

Expose advanced settings later:

- ELO slider: 400-3200.
- Depth slider: 1-30.
- Move time: 200-5000 ms.
- Style: balanced, aggressive, solid.

## Avoiding ANR

- Never call process IO on the main thread.
- Use `Dispatchers.IO`.
- Keep one engine process per game instead of starting a process every move.
- Guard engine commands with `Mutex`.
- Add timeouts around `readLine`.
- Stop analysis and close the process when leaving the match.

## Battery and memory

- Cap depth on low difficulty.
- Prefer `movetime` for casual play.
- Pause/close engine when app goes background.
- Do not run infinite analysis unless the user explicitly opens analysis mode.

## Future work

- Add an `AiMoveUseCase` that converts `EngineMove.bestMove` to domain `Move`.
- Add cancellation support for "stop" if user undoes while engine thinks.
- Add engine health logging and fallback if binary is missing.
