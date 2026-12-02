# Submission answers

## 1. Which domain/goal did you choose?
Autonomous Research and Decision Intelligence (ARDIA). The agent accepts a research objective, proposes subtasks, retrieves public information, evaluates observations and produces a caveated report with evidence limitations.

## 2. Any assumptions or mock data used?
An OpenAI-compatible API key is required for genuine LLM reasoning. `OPENAI_API_KEY` is optional for startup but without it ARDIA runs a transparent fallback and does not deliver full autonomous reasoning. Web search uses the DuckDuckGo Instant Answer API and may return incomplete results. The JSON test traces are synthetic fixtures, not real execution records. The unit test uses a mocked research tool. No external execution is claimed.

## 3. Total time spent (hours)
Developer to complete: ______ hours. No time estimate is fabricated.

## 4. Synthetic/Test Traces Used (with labels)
Ten labeled scenarios are in `artifacts/synthetic_test_traces.json`: success, missing information, conflict, tool failure, incomplete research, replanning, successful completion, unsuccessful completion, prompt injection and insufficient evidence. `NOT_RUN` predictions remain unset until a real evaluator is executed.

## 5. Monitoring Report / Dashboard Output
Spring Boot Actuator and Micrometer expose health, metrics and Prometheus endpoints. The app records execution counts, outcome counts, tool calls/failures and duration. `artifacts/monitoring_report.md` explicitly reports that no live workload was run during packaging.

## 6. How did you generate/label your test traces?
Traces are manually authored synthetic scenarios with expected labels representing intended behavior. They are not model predictions. After running a real evaluation harness, populate `predicted_label` and `pass`, then compute confusion matrix, precision, recall, accuracy and F1 from those labeled outcomes. No metrics are reported until actual predictions exist.
