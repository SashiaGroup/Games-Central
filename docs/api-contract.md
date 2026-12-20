# Central MVC contract

Use the `shared :: api` named interface in the allowed dependencies of each module that adds a REST controller. Controller methods explicitly return `ApiResponse.of(dto)` for JSON responses. Keep HTTP status codes meaningful and leave 204 responses empty. No global wrapping is applied to files, framework endpoints or existing response bodies.

```json
{"data":{"name":"Ali"}}
```

## Validation and failures

Use Jakarta constraints on request DTOs with `@Valid @RequestBody`. Put numeric constraints directly on controller parameters. Spring MVC reports failures to the shared advice. Use `ApiException.Reason` at the HTTP boundary for expected conflicts, missing resources and invalid requests. Keep domain logic independent of HTTP.

Read the HTTP status and the stable `code` field. Display localized `detail` and per-field messages. Send `Accept-Language: fa-IR` for Persian or `en` for English. Unsupported languages fall back to English. Example for an empty required name with HTTP 400 and `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "فیلدهای مشخص‌شده را بررسی کنید.",
  "instance": "/sample",
  "code": "VALIDATION_FAILED",
  "errors": [
    {"field":"name","code":"REQUIRED","message":"این فیلد الزامی است."}
  ]
}
```

| HTTP status | Codes |
| --- | --- |
| 400 | INVALID_REQUEST, UNREADABLE_BODY, VALIDATION_FAILED |
| 401 | UNAUTHORIZED |
| 403 | FORBIDDEN |
| 404 | NOT_FOUND |
| 405 | METHOD_NOT_ALLOWED |
| 409 | CONFLICT |
| 415 | UNSUPPORTED_MEDIA_TYPE |
| 5xx | INTERNAL_ERROR |

Other MVC errors use HTTP_ followed by the status number. Validation codes include REQUIRED, INVALID_SIZE, OUT_OF_RANGE and INVALID_VALUE. The error body omits rejected values, stack traces and internal exception messages.

The sample routes exist only in ApiContractTests. Security filters return localized problem details independently of the MVC advice.

## Game registry

The [Game API guide](game-api.md) covers the public compatibility check, administrator sign-in, session cookies, CSRF and game management.

## Current account

`GET /api/v1/games/{gameId}/me` accepts `Authorization: Bearer <access-token>`. Use the canonical game UUID. The response data contains `gameId` and `accountId` from the authenticated token. The same rules apply to guests and registered accounts.

An expired or revoked session, inactive account, active ban or unavailable game makes the token unusable (401). A valid token presented for another game receives 403. The health endpoint at `GET /actuator/health` is public. Other routes need explicit authorization rules. Player login, onboarding and refresh endpoints are pending.
