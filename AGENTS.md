# AGENTS.md

## Project snapshot
- Small Maven/Java 17 console app (`pom.xml`, package `org.example`); no Maven wrapper (`mvnw` absent) and not a git repo.
- No automated tests (`src/test/java` is empty). No CI/lint/formatter config.

## Build
- Compile: `mvn -q -DskipTests compile` (verified).

## Entry points (run from IDE / Maven exec)
- `org.example.Main` — Hibernate CLI demo (alumnos/notas, HQL console). Requires the DB.
- `org.example.chat.ChatApp` — plain LLM console chat (no DB). Exits on `salir`.
- `org.example.chat.ChatOrquestadorApp` — combines chat + alumnos: detects intent with the LLM, then calls `AlumnoService`. Requires the DB + an LLM provider.

## Runtime prerequisites / gotchas
- MySQL is configured in `src/main/resources/hibernate.cfg.xml`: `jdbc:mysql://localhost:3307/escuela`, user `root`, password `pwd`, `hbm2ddl.auto=update`. Note the non-default port **3307**. `src/main/resources/crear_base_datos.sql` creates the `escuela` DB.
- `ChatOrquestadorApp` seeds example data from `src/main/resources/alumnos.json` on startup (skips existing names).
- LLM provider is selected in `src/main/java/org/example/chat/ChatModelFactory.java`: change the single line `return ollama();` ↔ `return groq();`.
  - Ollama: `http://localhost:11434`, model name set in code (default `llama3.2`); the model must be pulled locally.
  - Groq: OpenAI-compatible endpoint (`https://api.groq.com/openai/v1`); API key is read from the `GROQ_API_KEY` env var (never hardcode keys).

## Orchestrator contract (`src/main/java/org/example/chat/OrquestadorService.java`)
- The LLM must answer with JSON only: `{"tool":"buscar_alumno","parametros":{"nombre":"Ana"}}`, `{"tool":"listar_alumnos","parametros":{}}`, or `{"tool":"ninguna","parametros":{}}` for off-topic requests.
- Code parses the JSON (Gson) and dispatches to `AlumnoService`; unknown/off-topic tools return the "solo consultas sobre alumnos" notice. Keep this contract in sync if you add tools.
