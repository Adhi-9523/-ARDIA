
# ARDIA — Design, Limitations and Future Improvements

## 1. Overview

ARDIA is an autonomous research agent implemented in Java using Spring Boot.

The system accepts a natural-language objective and attempts to complete it through planning, task classification, tool selection, execution, evidence evaluation, and report generation.

The implementation demonstrates an agentic workflow rather than a simple question-and-answer interface.

## 2. Design goals

The main design goals are:

1. Accept high-level user objectives.
2. Decompose objectives into actionable steps.
3. Select tools based on the task.
4. Execute multiple tool calls when required.
5. Observe tool results and respond to failures.
6. Replan or retry when appropriate.
7. Avoid reporting successful completion without required evidence.
8. Produce a structured final report with traceable sources.

## 3. Architecture

ARDIA uses the following logical components.

### Goal and task classification

The agent receives an objective and determines whether it is primarily:

- `RESEARCH`
- `CALCULATION`
- `MIXED`

A deterministic classification fallback is available when AI classification is unavailable or uncertain.

### Planning and reasoning

The AI reasoner helps produce a plan and choose the next action.

The agent controls execution using bounded steps and a limited AI request budget. This prevents unbounded tool or model calls.

### Tool layer

ARDIA currently provides two distinct tools.

**Tavily Search**

- Retrieves web search evidence.
- Returns source titles, content, and URLs.
- Allows the agent to collect evidence across multiple searches.
- Records failed searches and successful evidence retrieval separately.

**Calculator**

- Evaluates arithmetic expressions.
- Supports addition, subtraction, multiplication, division, modulo, unary signs, decimals, and parentheses.
- Applies arithmetic operator precedence.
- Returns calculation errors for invalid expressions and division by zero.

### Evidence and execution tracking

The execution model records information such as:

- Objective and execution status.
- Planned and completed steps.
- Observations and errors.
- Execution history.
- Replanning count.
- Total search calls.
- Successful search calls.
- Calculator calls.
- Final report and completion status.

SQLite provides persistent execution storage.

### Report generation and validation

The agent generates a structured report from its collected observations.

The report validation process checks:

- Whether cited URLs occur in retrieved evidence.
- Whether referenced source numbers exist.
- Whether citation warnings need to be appended.
- Whether an AI-assisted claim-support review can be performed.

The claim-support review classifies major claims as `SUPPORTED`, `PARTIALLY SUPPORTED`, or `UNSUPPORTED` based on supplied evidence.

This review is not independent verification.

## 4. Execution lifecycle

A typical execution follows these stages:

1. Validate the objective.
2. Create and persist an execution record.
3. Classify the task.
4. Generate an execution plan.
5. Select the next tool action.
6. Execute search or calculation.
7. Record the observation or failure.
8. Evaluate whether required evidence has been collected.
9. Retry or replan when appropriate.
10. Check completion requirements.
11. Generate the final report.
12. Validate citations and review claim support.
13. Persist the final execution state.

The workflow is bounded by configured execution limits and an AI request budget.

## 5. Failure handling and self-correction

External services may fail because of network errors, invalid credentials, rate limits, or unavailable models.

ARDIA records tool failures and avoids treating a failed call as successful evidence retrieval.

When recovery is possible, the agent can retry or replan. When required evidence remains unavailable, the execution should remain incomplete rather than claiming success.

The AI request budget also prevents repeated model calls from continuing indefinitely.

## 6. Evidence and citation design

Search observations contain source information such as titles, content, and URLs.

Source numbering is used to connect report references to retrieved evidence.

Citation validation checks whether:

- A report URL matches a URL in retrieved observations.
- A report source number exists in the retrieved evidence.

These checks establish reference traceability, not factual correctness.

The AI-assisted claim-support review compares major report claims with the supplied source content. Its output is an additional review layer and can itself be incorrect.

Source credibility and relevance scores are heuristic signals. They should not be interpreted as authoritative quality assessments.

## 7. Technology choices

| Technology | Role |
|---|---|
| Java 21 | Main programming language |
| Spring Boot | Application framework and REST endpoints |
| LangChain4j Gemini integration | AI reasoning |
| Gemini | Planning, action selection, and report generation |
| Tavily Search API | Web research |
| Custom Java calculator | Arithmetic execution |
| SQLite | Persistent execution storage |
| Apache PDFBox | PDF text extraction |
| JUnit and Mockito | Automated testing |
| Spring Boot Actuator and Micrometer | Health and metrics |

## 8. Limitations

### AI reliability

AI-generated plans, tool choices, summaries, and claim assessments may be inaccurate.

### Search quality

Search results depend on Tavily availability, search coverage, and the quality of returned pages.

### Citation verification

Citation validation checks whether references exist in collected evidence. It does not independently establish that the cited source proves a claim.

### AI-assisted review

Claim-support review uses the same general class of AI technology as report generation. It is not an independent fact-checking authority.

### API quotas

Gemini and Tavily usage is subject to provider quotas, rate limits, and service availability. A rate limit may result in an incomplete execution.

### Execution model

The current workflow executes synchronously. Long-running tasks can occupy the request thread and may need asynchronous execution for production use.

### Calculator scope

The calculator is designed for arithmetic expressions. It is not a symbolic algebra system or a general-purpose code execution environment.

### PDF processing

PDF text extraction is available through a separate endpoint. Extracted PDF text is not automatically passed into the agent's evidence collection.

### Security and production readiness

The application requires additional security hardening before production deployment, including authentication, authorization, request throttling, secret management, and stronger input controls.

## 9. Future improvements

Potential improvements include:

1. Asynchronous execution with background workers.
2. More search providers and source diversity checks.
3. Stronger source-content and claim-level verification.
4. Better detection of multiple calculations within one objective.
5. More robust task classification and planning tests.
6. User approval before expensive or external actions.
7. Document ingestion directly into the research evidence pipeline.
8. More detailed execution tracing and dashboards.
9. Authentication and authorization.
10. Persistent evaluation datasets and benchmark-based testing.

## 10. Conclusion

ARDIA demonstrates a bounded autonomous workflow that combines planning, reasoning, two distinct tools, evidence tracking, failure handling, and structured report generation.

Its main design principle is to distinguish between attempted work and verified execution evidence. When required evidence is missing, the system should report the limitation rather than claim successful completion.
