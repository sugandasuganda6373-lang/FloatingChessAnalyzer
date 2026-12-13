# Floating Chess Analyzer (Android preview)

This is a phone-friendly Android project. It creates an Android floating panel and analyzes a manually supplied FEN position with Stockfish.

## Current scope
- Android overlay permission and floating panel.
- FEN text input.
- Stockfish UCI analysis (depth 12).
- Best-move and evaluation text.

## Not included yet
- Automatic reading of the chessboard from another app.
- Automatic screenshot capture / piece recognition.
- Full interactive board inside the overlay.

Use for study and post-game review, not as hidden assistance in live rated games.

## Build note
The GitHub Actions workflow downloads an Android Stockfish engine archive and packages its arm64-v8a executable. The exact archive layout can change; inspect the workflow log if the engine file is not found.

Stockfish is GPL-3.0. See https://github.com/official-stockfish/Stockfish and include its license and corresponding source when redistributing the app/engine.
