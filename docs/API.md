# API reference

Base URL defaults to `http://localhost:8080`; deployed environments use their public backend origin. OpenAPI UI: `/swagger-ui.html`; JSON schema: `/v3/api-docs`.

## `POST /api/urls`
Create a short link.

```json
{ "longUrl": "https://example.com/articles/backend-design" }
```

- `201 Created`: `{ "code", "longUrl", "shortUrl", "createdAt", "clicks" }`
- `400 Bad Request`: invalid JSON, blank/oversized URL, invalid URI, or non-HTTP(S) URL.

## `GET /api/urls`
Returns up to 20 newest links as an array of the create response shape.

## `GET /api/urls/{code}/analytics`
Returns `{ "code", "longUrl", "clicks", "createdAt" }`; `404` for an unknown code.

## `GET /{code}`
Records a click, then responds `302 Found` with `Location: <destination>`. Unknown codes return `404`.

## Health
`GET /actuator/health` is the deployment health probe.

## Error shape

```json
{ "timestamp": "2025-01-01T00:00:00Z", "status": 400, "error": "Only absolute HTTP and HTTPS URLs are accepted" }
```

## Runnable collections

Import `postman/URL-Shortener.postman_collection.json`, set `baseUrl`, and run Create before analytics/redirect. The create request stores its code in the collection variable.

