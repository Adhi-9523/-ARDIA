
# ARDIA — Autonomous Research Agent

ARDIA is a Java-based autonomous research agent that accepts a natural-language goal, creates a plan, selects tools, gathers evidence, handles failures, and produces a structured report.

It is designed to demonstrate agentic AI concepts for an Agentic AI Engineer Intern take-home assignment.

## Features

- **Goal-driven execution:** Accepts a high-level objective in natural language.
- **Task classification:** Identifies RESEARCH, CALCULATION, and MIXED tasks.
- **Planning:** Creates a multi-step plan before execution.
- **Tool selection:** Chooses between web search and arithmetic calculation.
- **Web research:** Uses the Tavily Search API to retrieve source evidence.
- **Calculator:** Evaluates arithmetic expressions with operator precedence and parentheses.
- **Evidence tracking:** Records source URLs, source numbers, observations, and tool calls.
- **Citation validation:** Checks whether report URLs and source-number references exist in retrieved evidence.
- **Claim-support review:** Uses an AI-assisted review to assess whether major claims are supported by retrieved source content.
- **Failure handling:** Records tool failures, retries/replans where appropriate, and avoids claiming success when required evidence is missing.
- **Execution history:** Stores execution records in SQLite.
- **Web interface and REST API:** Supports both browser-based and API-based execution.

## Technology stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5.8 |
| Build | Maven |
| AI provider | Google Gemini through LangChain4j |
| Web search | Tavily Search API |
| Calculator | Custom Java arithmetic evaluator |
| Database | SQLite |
| Document processing | Apache PDFBox |
| Testing | JUnit and Mockito |
| Monitoring | Spring Boot Actuator and Micrometer |

## Requirements

- JDK 21
- Maven
- Eclipse IDE or another Java IDE
- Gemini API key
- Tavily API key

The project is designed to use the available free-tier API quotas. API quotas and model availability depend on the provider and can change.

## Configuration

ARDIA reads its API credentials from environment variables.

Configure these variables:

| Environment variable | Purpose |
|---|---|
| `GEMINI_AI_KEY` | Gemini API credential |
| `TAVILY_API_KEY` | Tavily Search API credential |

Do not commit API keys to GitHub.

### Eclipse configuration

1. Open the ARDIA project in Eclipse.
2. Open **Run → Run Configurations**.
3. Select the Spring Boot application launch configuration.
4. Open the **Environment** tab.
5. Add `GEMINI_AI_KEY` and `TAVILY_API_KEY`.
6. Save and launch the application.

Use your own API credentials. Never place real credentials in source code, screenshots, sample logs, or documentation.

## Run the project

### Using Eclipse

1. Import the project as an existing Maven project.
2. Wait for Maven dependencies to finish downloading.
3. Locate `ArdiaApplication.java`.
4. Right-click the file.
5. Select **Run As → Spring Boot App**.

### Using a terminal

From the project root:

```bash
mvn clean test
mvn spring-boot:run
```

The application starts on port `8080` by default.

Open:

```text
http://localhost:8080
```

## Application endpoints

### Web interface

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/` | Main interface |
| POST | `/run` | Submit a goal through the web interface |
| GET | `/history` | View execution history |
| GET | `/execution/{id}` | View an execution |

### REST API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/executions` | Create an execution |
| GET | `/api/executions` | List executions |
| GET | `/api/executions/{id}` | Retrieve an execution |

Example request:

```http
POST /api/executions
Content-Type: application/json
```

```json
{
  "objective": "Calculate the percentage increase from 120 to 180"
}
```

### PDF text extraction

```http
POST /api/documents/pdf-text
Content-Type: multipart/form-data
```

Use the multipart field name:

```text
file
```

This endpoint extracts text from a supplied PDF. PDF extraction is a separate capability; it does not automatically add the extracted text to an agent's research evidence.

### Health and monitoring

```text
GET /actuator/health
GET /actuator/metrics
GET /actuator/prometheus
```

The available monitoring endpoints depend on the application's Actuator configuration.

## Example objectives

### Research

```text
Research the benefits and limitations of artificial intelligence
in healthcare. Use reliable sources and provide a structured report.
```

### Calculation

```text
Calculate (250 - 100) / 100 * 100 and explain the result.
```

### Mixed research and calculation

```text
Research the market size in two different years using reliable sources.
Calculate the absolute increase and percentage growth between them.
Cite the sources and show the calculations.
```

## Execution workflow

1. Receive the user's objective.
2. Classify the task.
3. Generate an execution plan.
4. Select an appropriate tool.
5. Execute the tool and record its result.
6. Evaluate the returned evidence.
7. Recover or replan when an execution step fails.
8. Check whether the completion requirements are satisfied.
9. Generate a structured report.
10. Validate citations and perform an AI-assisted claim-support review.

See `artifacts/architecture.mmd` for the architecture diagram.

## Testing

Run the test suite:

```bash
mvn test
```

The tests cover:

- Invalid objectives.
- Fallback behavior when the AI provider is unavailable.
- Search failure handling.
- Recovery after a temporary search failure.
- Calculator operations and arithmetic precedence.
- Division-by-zero handling.
- Prevention of false completion.
- Citation validation warnings.

See `artifacts/test_results.txt` for the recorded test status.

## Project structure

```text
ARDIA/
├── src/
│   ├── main/
│   │   ├── java/com/ardia/
│   │   │   ├── agent/
│   │   │   ├── controller/
│   │   │   ├── memory/
│   │   │   ├── model/
│   │   │   └── tools/
│   │   └── resources/
│   └── test/
├── artifacts/
│   ├── architecture.mmd
│   ├── sample_transcripts.txt
│   └── test_results.txt
├── DESIGN_AND_LIMITATIONS.md
├── README.md
└── pom.xml
```

Some implementation details may be organized into additional classes and packages.

## Limitations

- Research quality depends on the sources returned by Tavily.
- AI-generated plans and reports can contain errors.
- Citation validation checks source references and URLs; it does not independently prove that every claim is true.
- Claim-support review is AI-assisted, not authoritative verification.
- API rate limits can interrupt execution.
- Execution is synchronous in the current implementation.
- The calculator supports arithmetic expressions, not arbitrary programming or symbolic mathematics.
- PDF text extraction does not automatically become research evidence.
- Source credibility scores are heuristic indicators, not guarantees of reliability.

See `DESIGN_AND_LIMITATIONS.md` for further discussion.

## Security

- Keep API keys outside source control.
- Do not commit `.env` files or credentials.
- Avoid submitting confidential information as research objectives.
- Review generated reports before relying on them.

## License

Add the license applicable to your submission before distributing this project.
