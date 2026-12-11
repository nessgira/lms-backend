### AI-1 - (MUST) - Surprise story 🎄🎁

**As a student or coach I can use the LMS through an AI assistant**

    Our users don't only work in the browser any more: they also work with AI assistants (Claude, ChatGPT, Copilot, ...).
    For this last sprint, the LMS gets an AI feature.

    Default suggestion: add an MCP (Model Context Protocol) endpoint to your LMS that exposes every
    functionality / REST endpoint of your application as an MCP tool.
    A student or coach connects an AI assistant to the LMS and can then, in plain language,
    do what they can do in the UI. For example:
      - "Which codelabs of Java Fundamentals haven't I started yet?"
      - "Mark the codelab 'Streams' as Done."
      - "Create a module 'Spring Boot' in the course 'Java 2026'." (coach)
      - "Which students in my class are stuck?" (coach)

    Have a different idea? You are more than welcome to explore it! See "Alternative directions" below.
    The general acceptance criteria apply to whatever you build.

#### General acceptance criteria (for every AI feature)

| Given                                                    | When                                                         | Then                                                                                                                  |
|----------------------------------------------------------|--------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|
| The LMS is running                                       | The team gives the sprint demo                               | The AI feature is shown end-to-end on the real application and real data (no slides-only, no mock-up)                 |
| A student is using the AI feature                        | The student asks for something only a coach may do           | The action is refused, exactly like the UI / REST API would refuse it                                                 |
| A user is using the AI feature                           | The AI feature reads or changes data                         | It goes through your existing service layer: same validation, same business rules, no duplicated logic               |
| A user is using the AI feature                           | The request is invalid (unknown codelab, missing name, ...)  | The user gets a clear error message, the application does not crash and no data is corrupted                          |
| The AI suggests or generates content                     | The content would change data                                | Nothing is saved that the user did not ask for or confirm                                                             |
| A teammate clones the repository                         | They follow the README                                       | They can run the AI feature locally; API keys come from environment variables and are never committed                |
| The code of the AI feature                               | The build runs                                               | There are automated tests for the feature; the LLM itself may be stubbed / mocked                                     |

#### Acceptance criteria for the default suggestion (MCP endpoint)

| Given                                                                    | When                                                                     | Then                                                                                                       |
|--------------------------------------------------------------------------|--------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|
| The LMS is running                                                       | An MCP client (e.g. Claude Desktop, MCP Inspector) connects to it        | The client lists one tool for every functionality / REST endpoint of the LMS                               |
| A tool is listed                                                         | Reading its name, description and parameters                             | An AI can understand when and how to use it without reading your code                                     |
| The MCP client is not authenticated                                      | Calling any tool                                                         | The call is refused                                                                                        |
| The MCP client is authenticated as a student                             | Asking "mark the codelab 'Streams' as Done"                              | The progress is saved; after refreshing the codelab overview page in the browser it shows 'Done'           |
| The MCP client is authenticated as a student                             | Asking to create a course                                                | The call is refused                                                                                        |
| The MCP client is authenticated as a coach                               | Asking "which students in my class have not finished any codelab?"       | The AI answers correctly, based on the data in the LMS                                                     |
| A new REST endpoint is added to the LMS later                            | Looking at the MCP endpoint                                              | It is clear (code or README) how the new functionality is exposed as a tool too                            |

How the MCP client authenticates is your choice, but build on your existing Keycloak / OpenID Connect setup
instead of inventing a second login system. Explain your choice in the README.

#### Alternative directions (if you have a better idea)

Pick something that works with *your* LMS data and functionality: a generic chat widget that knows nothing about the LMS does not count.
Pitch your idea to your coach before you start building. Some inspiration:

- **Codelab tutor**: on the codelab detail page (CDD-1) a student can ask questions about the codelab. The assistant helps and gives hints, but does not hand out the full solution.
- **Stuck-student radar**: on the progress overview (PRO-5) a coach gets an AI summary of who needs help, based on progress statuses ('Stuck', 'Feedback needed') and personal comments (CDD-2).
- **Coach authoring assistant**: a coach describes a topic and gets a draft course / module / sub-module / codelab structure, which they review and edit before saving.
- **Ask the LMS**: a search bar in the app where students ask questions in plain language ("what should I do next?") and get answers based on their own progress.
- **Semantic search**: find codelabs by meaning instead of by exact name (embeddings / RAG).

#### Hints

- Spring AI (`spring-ai-starter-mcp-server-webmvc`) lets you turn existing Spring beans into MCP / LLM tools with a few annotations.
- Your services already contain the logic: an MCP tool or AI call should be a thin layer on top of them, just like your REST controllers.
- Security: treat the MCP endpoint like any other API secured by Keycloak.
  - Your LMS validates the Keycloak access token (JWT) on every MCP request, just like it does for your REST endpoints. No token, invalid token or expired token means no tool call.
  - The MCP spec builds on OAuth 2.1: Keycloak is the authorization server, your LMS is the resource server.
  - Map the Keycloak roles (student / coach) to Spring Security authorities and check them in your services (e.g. `@PreAuthorize`), so REST and MCP are protected by the same rules.
  - An AI acts *on behalf of* a user: it gets the user's rights, never more. Never let the MCP endpoint use a technical "admin" account or a service account with all roles.
  - To test, get a token from Keycloak and pass it as `Authorization: Bearer <token>` in your MCP client (MCP Inspector supports this).
- Think about what can go wrong: what happens when the AI calls a tool with nonsense parameters, or tries something the user is not allowed to do?
