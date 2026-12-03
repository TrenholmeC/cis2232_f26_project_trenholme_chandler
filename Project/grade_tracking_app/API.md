# Grade Tracking App — Web Service API Guide

Sprint 4 (Work Item 7) documentation: how to call the REST API, the GraphQL
API, and the OAuth2-secured endpoint for gradable `Item` data (assignments,
quizzes, exams, etc.), plus how to exercise everything with Swagger and
Postman. Sprint 5 adds business rules (section 2) that apply across the REST,
GraphQL, and MVC entry points.

Base URL for local development: `http://localhost:8080`
(port is set in `src/main/resources/application.properties`).

---

## 1. REST API — Gradable Items

Resource path (follows the class standard `/api/{ServiceName}/v{version}/{resource}`):

```
/api/ItemService/v1/items
```

Implemented in
[`ItemService`](src/main/java/ca/hccis/gradetracker/rest/ItemService.java).

### 1.1 Get all items

```
GET /api/ItemService/v1/items
```

| Result | Status |
|---|---|
| One or more items exist | `200 OK` with a JSON array |
| No items exist | `204 No Content` |

```bash
curl http://localhost:8080/api/ItemService/v1/items
```

### 1.2 Get one item

```
GET /api/ItemService/v1/items/{id}
```

| Result | Status |
|---|---|
| Found | `200 OK` with the item JSON |
| Not found | `204 No Content` |

```bash
curl http://localhost:8080/api/ItemService/v1/items/1
```

### 1.3 Create an item

```
POST /api/ItemService/v1/items
Content-Type: application/json
```

Required fields: `dueDate` (`yyyy-MM-dd`, exactly 10 chars), `maxScore` (≥ 0),
`actScore` (≥ -1; `-1` is the sentinel for "not marked yet"), `weight`
(0.0–1.0), `name` (1–100 chars), `className` (1–100 chars), `priority`
(1–100 chars), `type` (1–100 chars), `percent` (-1.0–1.0).

```bash
curl -X POST http://localhost:8080/api/ItemService/v1/items \
  -H "Content-Type: application/json" \
  -d '{
        "dueDate": "2026-12-15",
        "maxScore": 100,
        "actScore": 92,
        "weight": 0.2,
        "name": "Final Exam",
        "className": "CIS-2232 Capstone",
        "priority": "HIGH",
        "type": "EXAM",
        "percent": 0.92
      }'
```

| Result | Status | Body |
|---|---|---|
| Valid payload | `200 OK` | the saved item, including generated `id` |
| Missing/out-of-range required field (`@NotNull`/`@Size`/`@DecimalMin`/`@DecimalMax` on the entity) | `400 Bad Request` | Spring's default validation-failure response (triggered by `@Valid` on the request body) |
| `dueDate` is the right length but not a real date (`ItemValidationBO`) | `400 Bad Request` | `{"errors": ["Due date must be a valid yyyy-MM-dd date"]}` |
| Violates a Sprint 5 business rule (section 1.3.1 below) | `400 Bad Request` | `{"errors": [...]}` |

This satisfies the Work Item 7 requirement to *"return an appropriate HTTP
response code if the post service includes invalid data values"* — both
structural validation (bean constraints) and the business rules (below)
short-circuit the save and return `400` instead of persisting bad data. The
same checks apply to `PUT` (update).

### 1.3.1 Business rules (Sprint 5)

Enforced by [`ItemValidationBO`](src/main/java/ca/hccis/gradetracker/bo/ItemValidationBO.java)
and run identically by the REST `create`/`update` endpoints, the GraphQL
`createItem`/`updateItem` mutations, and the `/item/submit` MVC form — one
place defines the rule, three entry points enforce it:

1. **A grade can't be entered before the item's due date.** `actScore` must
   stay at `-1` (the "not marked yet" sentinel) until the due date has
   arrived. Trying to set a real score on an item due in the future is
   rejected with `"Cannot enter a grade before the item's due date (<date>)"`.
2. **The actual score can't exceed the max score.** A marked item's
   `actScore` can't be greater than its `maxScore`, rejected with
   `"Actual score (<x>) cannot exceed the max score (<y>)"`.

```bash
# Rejected - this item isn't due until 2026-12-20
curl -X POST http://localhost:8080/api/ItemService/v1/items \
  -H "Content-Type: application/json" \
  -d '{"dueDate":"2026-12-20","maxScore":100,"actScore":90,"weight":0.2,"name":"Final","className":"CIS-2232 Capstone","priority":"HIGH","type":"EXAM","percent":0.9}'
# -> 400  {"errors":["Cannot enter a grade before the item's due date (2026-12-20)"]}
```

### 1.4 Update an item

```
PUT /api/ItemService/v1/items/{id}
Content-Type: application/json
```

Same body and validation rules as create.

```bash
curl -X PUT http://localhost:8080/api/ItemService/v1/items/1 \
  -H "Content-Type: application/json" \
  -d '{"dueDate":"2026-12-15","maxScore":100,"actScore":95,"weight":0.2,"name":"Final Exam","className":"CIS-2232 Capstone","priority":"HIGH","type":"EXAM","percent":0.95}'
```

### 1.5 Delete an item

```
DELETE /api/ItemService/v1/items/{id}
```

| Result | Status |
|---|---|
| Deleted | `200 OK` |
| Not found | `204 No Content` |

```bash
curl -X DELETE http://localhost:8080/api/ItemService/v1/items/1
```

---

## 2. GraphQL API

Spring for GraphQL is enabled via `spring-boot-starter-graphql`. Schema:
[`src/main/resources/graphql/item.graphqls`](src/main/resources/graphql/item.graphqls).
Resolver:
[`ItemGraphQLController`](src/main/java/ca/hccis/gradetracker/graphql/ItemGraphQLController.java).

- Endpoint: `POST http://localhost:8080/graphql`
- Interactive browser UI (GraphiQL, enabled in `application.properties`):
  `http://localhost:8080/graphiql`

Available operations:

```graphql
type Query {
  items: [Item!]!
  itemById(id: Int!): Item
  findByClassName(className: String!): [Item!]!
}

type Mutation {
  createItem(input: ItemInput!): Item!
  updateItem(id: Int!, input: ItemInput!): Item!
  deleteItem(id: Int!): Boolean!
}
```

Example query (via curl, or paste into GraphiQL):

```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"query { items { id name className percent } }"}'
```

Example mutation:

```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation($input: ItemInput!) { createItem(input: $input) { id name percent } }","variables":{"input":{"dueDate":"2026-12-15","maxScore":100,"actScore":92,"weight":0.2,"name":"Final Exam","className":"CIS-2232 Capstone","priority":"HIGH","type":"EXAM"}}}'
```

Required fields are enforced by the schema's `!` (non-null) markers on
`ItemInput` (`dueDate`, `name`, `className`, `priority`, `type`). The Sprint 5
business rules (section 1.3.1) run too, via the same `ItemValidationBO` the
REST layer uses — a violation throws `ItemValidationException`, which
[`ItemGraphQlExceptionResolver`](src/main/java/ca/hccis/gradetracker/graphql/ItemGraphQlExceptionResolver.java)
turns into a `BAD_REQUEST`-classified GraphQL error carrying the real message
instead of Spring GraphQL's generic internal-error fallback:

```bash
# Rejected - this item isn't due until 2026-12-20
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation($input: ItemInput!) { createItem(input: $input) { id } }","variables":{"input":{"dueDate":"2026-12-20","maxScore":100,"actScore":90,"weight":0.2,"name":"Final","className":"CIS-2232 Capstone","priority":"HIGH","type":"EXAM"}}}'
# -> {"errors":[{"message":"Cannot enter a grade before the item's due date (2026-12-20)", ...,"extensions":{"classification":"BAD_REQUEST"}}],"data":null}
```

---

## 3. Swagger / OpenAPI

`springdoc-openapi-starter-webmvc-ui` is on the classpath, which auto-exposes
interactive docs for every `@RestController` (no extra config needed):

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Raw OpenAPI spec (JSON): `http://localhost:8080/v3/api-docs`

Use the Swagger UI "Try it out" button on `ItemService` to call
`GET`/`POST`/`PUT`/`DELETE` without leaving the browser — this is the
quickest way to demo the REST API's happy path and the `400` validation path.

---

## 4. OAuth2 / JWT-secured endpoint

Security is configured in
[`SecurityConfig`](src/main/java/ca/hccis/gradetracker/security/SecurityConfig.java)
using `spring-boot-starter-oauth2-resource-server`. Only paths under
`/apisecure/**` require authentication; everything else (including the item
API above) is currently open.

- Secured endpoint: `GET /apisecure/v1/user-profile`
- Token type: a Google-issued **ID token** (JWT), not an OAuth access token.
- Validation: signature checked against Google's JWKS
  (`https://www.googleapis.com/oauth2/v3/certs`), issuer must be
  `accounts.google.com` / `https://accounts.google.com`, and the token must
  not be expired.
- Authorization: `SecurityHelper.hasAllowedEmail` currently allows any token
  whose `email` claim ends in `gmail.com`. (A stricter allow-list of specific
  addresses is present in the code, commented out, if that's preferred later.)

### Getting a test token

Easiest path for a demo: sign in with a Google account in a browser flow that
requests an **ID token** for this app's OAuth client (e.g. Google's
[OAuth 2.0 Playground](https://developers.google.com/oauthplayground), or a
"Sign in with Google" button wired to the app), then copy the `id_token`
value.

### Calling the endpoint

```bash
# Success (valid Google ID token, gmail.com email)
curl http://localhost:8080/apisecure/v1/user-profile \
  -H "Authorization: Bearer <GOOGLE_ID_TOKEN>"
# -> 200 OK  {"status":"Authenticated via Google!","googleId":"...","email":"...","name":"...","avatar":"..."}

# Failure - no token
curl -i http://localhost:8080/apisecure/v1/user-profile
# -> 401 Unauthorized

# Failure - expired/invalid/non-Google token, or non-gmail.com email
curl -i http://localhost:8080/apisecure/v1/user-profile -H "Authorization: Bearer garbage"
# -> 401 Unauthorized / 403 Forbidden
```

---

## 5. Testing with Postman

Import [`postman/GradeTracker.postman_collection.json`](postman/GradeTracker.postman_collection.json)
into Postman (File → Import). It includes requests for:

- REST CRUD on `/api/ItemService/v1/items`, including two intentionally
  invalid `POST` bodies (malformed due date, missing required field) to
  demonstrate the `400` responses.
- GraphQL query and mutation requests against `/graphql`.
- The secured `/apisecure/v1/user-profile` request, with and without a
  Bearer token.

Set the collection variables before running:

| Variable | Purpose |
|---|---|
| `baseUrl` | defaults to `http://localhost:8080` |
| `itemId` | id to use for get-by-id / update / delete requests |
| `googleIdToken` | paste a Google ID token to exercise the secured request |

---

## 6. Unit tests

- `ItemValidationBOTest` — due-date format and Sprint 5 business-rule validation:
  - `validateDueDate_validDate_returnsNoErrors`
  - `validateDueDate_malformedDate_returnsOneError`
  - `validateGradeNotBeforeDueDate_gradedBeforeDueDate_returnsOneError`
  - `validateGradeNotBeforeDueDate_notYetMarked_returnsNoErrors`
  - `validateGradeNotBeforeDueDate_gradedOnOrAfterDueDate_returnsNoErrors`
  - `validateActScoreWithinMax_actScoreExceedsMax_returnsOneError`
  - `validateActScoreWithinMax_actScoreWithinMax_returnsNoErrors`
- `ItemServiceTest` — REST service layer:
  - `create_withValidItem_returnsOkAndSaves` — happy path, asserts `200 OK`
    and the persisted/returned item.
  - `create_withMalformedDueDate_returnsBadRequestAndDoesNotSave` — invalid
    data path, asserts `400 Bad Request`, an `errors` list in the body, and
    that `repository.save(...)` is never called.
  - `create_withGradeBeforeDueDate_returnsBadRequestAndDoesNotSave` — Sprint 5
    business-rule path, same `400`/`errors`/no-save assertions.

Run with:

```bash
mvn test
```
