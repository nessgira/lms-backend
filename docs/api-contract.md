# API contract (contract-first)

`src/main/resources/static/openapi/lms-api.yml` is the **single source of truth** for the REST API:
every path, request, response and error. Backend and frontend both build against it, so they can
work on the same story at the same time.

## Workflow per story

1. **Contract PR first.** Add or change the operations and schemas for the story in `lms-api.yml`.
   The PR changes only the yml and is reviewed by one frontend and one backend developer.
2. **Build in parallel** once it is merged.
   - Backend: `./mvnw compile` regenerates the interfaces and DTOs (see below).
   - Frontend: copies the yml, regenerates its client and works against a mock server.
3. **Changing the contract later** is a new contract PR, never a silent change in code.
   Announce breaking changes (renamed or removed fields, changed types) in standup.

Every operation has `x-status` (`implemented`, `planned` or `draft`) and `x-stories`.
Set `x-status: implemented` in the PR that builds it.

## Backend: generated code

`openapi-generator-maven-plugin` (see `pom.xml`) generates, on every build, into
`target/generated-sources/openapi`:

- `be.winx.lms_backend.generated.api`: one interface per tag (`CoursesApi`, `ModulesApi`, ...);
- `be.winx.lms_backend.generated.model`: the DTOs and requests, as records with Bean Validation.

Generated code is never edited or committed. To change it, change the yml.

A controller implements the interface of its tag. The interface holds the path, status code,
`@RequestBody`, `@Valid` and Swagger annotations; the controller only adds security and logic.
See `course/api/CourseController.java`:

```java
@RestController
public class CourseController implements CoursesApi {

    @Override
    @PreAuthorize("hasRole('COACH')")
    public CourseDto createCourse(NameRequest nameRequest) { ... }
}
```

- **The caller:** the generated signatures have no `Jwt` parameter. Inject `CurrentUser`
  (`common/security`) and call `currentUser.keycloakId()`.
- **Not built yet:** the interface forces you to implement every operation of the tag. For one
  that isn't built yet, throw `new NotImplementedException("<operationId>")`: it returns 501.
- **One tag per operation**, and one controller per tag. Two controllers can't share a tag,
  because both would get the same mappings.
- **Mappers** map entities to the generated DTOs.
- **Errors** are always a list of `ErrorResponse` (`GlobalExceptionHandler`), as in the contract.
- **Responses are validated too.** A response that breaks the contract (e.g. a required field is
  null) fails with a 500 instead of reaching the frontend. In slice tests, give mocked entities
  an id (`ReflectionTestUtils.setField(user, "id", ...)`).
- **One success status per operation.** The generated method returns the DTO, and the status
  comes from the contract (`@ResponseStatus`). Don't design an operation with two success codes.

Not every controller is migrated yet. Migrate one feature per PR.

## Swagger UI

`/swagger-ui.html` shows `lms-api.yml` itself (`springdoc.swagger-ui.url`), so it shows the
contract, including operations that aren't built yet. The file is public at `/openapi/lms-api.yml`.

### Logging in with Keycloak

Swagger UI gets a real Keycloak token, exactly like the Angular app (Authorization Code + PKCE),
and sends it as `Authorization: Bearer ...`. The backend validates it as usual.

One-time setup in the Keycloak console (realm `endproject-winx`, client `lms-winxclub-frontend`):

- **Valid redirect URIs:** add `http://localhost:8080/swagger-ui/oauth2-redirect.html`
- **Web origins:** add `http://localhost:8080`

Then:

1. Start the backend and open <http://localhost:8080/swagger-ui.html>.
2. Click **Authorize**. Under **keycloak (OAuth2, authorizationCode)**, `client_id` is already
   filled in; leave `client_secret` empty, tick `openid`, and click **Authorize**.
3. Log in on the Keycloak page with a test user. You come back to Swagger UI, logged in.
4. Call **`POST /api/users/me`** first, so the user exists in our database.
5. Try any endpoint. A coach-only endpoint returns 403 for a student user.

The token stays after a page refresh (`persist-authorization`). Click **Authorize → Logout** to
switch users. Alternative without the Keycloak setup: copy an access token from the Angular app
(browser dev tools, `Authorization` header of any `/api` call) into **bearerAuth**.
