# Game registry API

The Game module owns five existing tables. The API uses the [shared JSON contract](api-contract.md). Codes are stable lowercase identifiers starting with a letter, followed by letters, digits, underscores or hyphens, with a maximum length of 64. Use the UUID returned by registration in administrative URLs.

## Administrator session

Management is disabled by default. To enable one server-configured operator, set `CENTRAL_ADMIN_ENABLED=true`, `CENTRAL_ADMIN_USERNAME` and `CENTRAL_ADMIN_PASSWORD_HASH` (a BCrypt hash, without a prefix such as `{bcrypt}`). Keep the hash in deployment secrets. This operator has access to every game. Per-game administrator assignments and multiple administrators are future work.

Use HTTPS in production and serve the future browser panel from the same origin. Preserve session cookies across requests. Player bearer tokens cannot grant management permissions.

1. GET `/api/admin/v1/auth/csrf` and read the token from `data`.
2. POST `/api/admin/v1/auth/login` with form fields `username` and `password` and the token in `X-CSRF-TOKEN`. Success returns 204.
3. Fetch a fresh token from the same CSRF endpoint after login. Include it in every write request. Use JSON bodies for game operations.
4. POST `/api/admin/v1/auth/logout` with the current token to end the session.

## Management endpoints

Prefix all paths with `/api/admin/v1/games`. Replace `{id}` with the game UUID. The collection path has no trailing slash.

| Method | Path | Input or behavior |
| --- | --- | --- |
| POST | Collection | `{"code":"atlas","name":"Atlas"}` creates a game in MAINTENANCE and returns 201. |
| GET | Collection | Zero-based page and size. Sorted by code. Returns items, page, size and total. |
| GET | /{id} | Game summary, platform switches, builds, feature flags and latest configuration. |
| PUT | /{id} | `{"name":"Atlas","status":"ACTIVE","version":0}` uses the latest game version for optimistic concurrency. |
| PUT | /{id}/platforms/ANDROID | `{"enabled":true}` registers or updates a platform. |
| PUT | /{id}/platforms/ANDROID/builds/10 | `{"versionName":"1.0","supported":true}` requires the platform. A build's version name cannot change. |
| PUT | /{id}/features/events | `{"enabled":true}` sets a flag within this game. |
| POST | /{id}/configurations | `{"expectedRevision":0,"configuration":{"dailyLimit":5}}` creates revision 1. Use the last revision number for subsequent writes. |
| GET | /{id}/configurations/1 | Reads one immutable revision scoped to the game. |

Platforms are ANDROID, IOS, WINDOWS, MACOS, LINUX, WEB and OTHER. The game version is independent of the client build number and configuration revision. ACTIVE and MAINTENANCE are reversible. RETIRED is terminal. Reads keep working after retirement. Duplicate game codes, stale versions, conflicting builds and writes to retired games return 409.

## Client compatibility

Call `GET /api/v1/games/atlas/compatibility?platform=ANDROID&build=10` before player login. Use the game code here. The response includes no management configuration.

```json
{
  "data": {
    "gameId": "64373f1b-eb65-4cb7-b39f-b61ec42b91d4",
    "status": "ACTIVE",
    "platformEnabled": true,
    "buildSupported": true,
    "playable": true
  }
}
```

A game is playable when active with an enabled platform and an explicitly supported build. Unknown platforms within the game or unregistered builds result in playable=false. An unknown game returns 404. This endpoint provides client guidance. Game availability is also checked during player authentication. Build enforcement at login is pending the onboarding service.
