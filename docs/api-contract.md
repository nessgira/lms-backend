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

Not every controller is migrated yet. Migrate one feature per PR.

## Swagger UI

`/swagger-ui.html` shows `lms-api.yml` itself (`springdoc.swagger-ui.url`), so it shows the
contract, including operations that aren't built yet. The file is public at `/openapi/lms-api.yml`.
