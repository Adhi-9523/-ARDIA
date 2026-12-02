# ARDIA — Autonomous Research and Decision Intelligence Agent

A Java 21 / Spring Boot research-agent prototype with LangChain4j/OpenAI reasoning, a bounded tool-use loop, SQLite execution memory, a Thymeleaf UI, REST endpoints and Actuator metrics.

> **Honesty note:** the application source is generated, but this environment had no Maven executable and therefore could not compile or run the project. LangGraph4j is declared as a dependency; orchestration currently uses a documented Java state-machine loop rather than a LangGraph4j `StateGraph`. See `DESIGN_AND_LIMITATIONS.md`.

## Requirements
- JDK 21
- Maven 3.9+
- OpenAI API key for LLM-driven planning/evaluation/reporting (optional for fallback mode)
- Internet access for public search and API calls

## Windows PowerShell setup
Install a JDK 21 distribution (for example, `winget install EclipseAdoptium.Temurin.21.JDK`) and Maven (`winget install Apache.Maven`). Open a new terminal, then verify both tools:
```powershell
java -version
mvn -version
$env:OPENAI_API_KEY="your-api-key"
$env:OPENAI_MODEL="gpt-4o-mini"
$env:ARDIA_MAX_STEPS="8"
mvn clean test
mvn spring-boot:run
```
Open `http://localhost:8080`. Monitoring: `http://localhost:8080/actuator/health` and `/actuator/metrics`.

## Linux / macOS
Install Java 21 and Maven first (Ubuntu/Debian: `sudo apt update && sudo apt install openjdk-21-jdk maven`; macOS with Homebrew: `brew install openjdk@21 maven`). Then run:
```bash
java -version
mvn -version
export OPENAI_API_KEY="your-api-key"
export OPENAI_MODEL="gpt-4o-mini"
export ARDIA_MAX_STEPS=8
mvn clean test
mvn spring-boot:run
```

## REST API
```bash
curl -X POST http://localhost:8080/api/executions \
  -H 'Content-Type: application/json' \
  -d '{"objective":"Investigate EV battery recycling pathways and compare evidence"}'
```
GET `/api/executions` lists recent runs; GET `/api/executions/{id}` retrieves one run. PDF text extraction: POST multipart file to `/api/documents/pdf-text` (maximum 10 MB).

## Configuration
- `OPENAI_API_KEY`: secret key; never commit it.
- `OPENAI_MODEL`: model name, default `gpt-4o-mini`.
- `ARDIA_DB`: SQLite database path, default `./data/ardia.db`.
- `ARDIA_MAX_STEPS`: bounded loop limit, default 8 (clamped to 1–20).
- `PORT`: HTTP port, default 8080.

## Architecture
See `artifacts/architecture.mmd`. Render with Mermaid CLI if installed:
```bash
mmdc -i artifacts/architecture.mmd -o artifacts/architecture.png
```

## Tests and traces
Run `mvn clean test`. Synthetic scenario fixtures live in `artifacts/synthetic_test_traces.json`. They are not real test outcomes. The current unit suite covers blank-goal validation and fallback persistence/reporting; the broader trace matrix is a future evaluation harness, not falsely reported as executed.

## Important limitations
See `DESIGN_AND_LIMITATIONS.md` and `PRODUCTION_READINESS.md`. The first release does not yet wire PDF upload/ingestion, does not stream live progress, and uses a limited search provider. Do not use generated recommendations as the sole basis for high-impact decisions.
