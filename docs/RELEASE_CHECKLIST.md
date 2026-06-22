# Release checklist

## Quality

- `:core:chess` unit tests pass.
- Add regression tests for every chess rule bug.
- Compose UI tests cover selecting, moving, undo, promotion dialog.
- Room migration tests exist after schema version 1.
- Release build is tested on a real device.

## Performance

- No Stockfish work on main thread.
- No long Room operations on main thread.
- Board recomposition is checked with Layout Inspector.
- Animations stay smooth on low-end device.
- Engine process is closed when not needed.

## Security and privacy

- No secrets in source code.
- Firebase keys, if added, are restricted by package name and SHA certificates.
- Privacy policy covers analytics, crash reporting, and cloud saves.
- Data Safety form matches actual SDK usage.

## Google Play

- Use Android App Bundle (`.aab`) for production.
- Use Play App Signing.
- Prepare app icon, feature graphic, screenshots, short and full descriptions.
- Run internal testing before closed/open/production tracks.
- Roll out gradually and monitor crashes and ANR.

## Optional Firebase backend

Use Firebase only when the product needs cloud features:

- Authentication: Google Sign-In or anonymous accounts upgraded later.
- Firestore: cloud saved games, user stats, training progress.
- Crashlytics: crash quality.
- Analytics: funnel and retention insight.
- Remote Config: tune AI defaults and onboarding.

Suggested Firestore shape:

```text
users/{uid}
users/{uid}/savedGames/{gameId}
users/{uid}/trainingProgress/main
leaderboards/{seasonId}/entries/{uid}
```

Security rules should enforce that users can read/write only their own documents, except public leaderboard entries.
