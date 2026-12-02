# Design decisions and limitations

- Java 21 / Spring Boot 3.5.x is used for a conservative Java 21-compatible baseline.
- LangChain4j provides the OpenAI chat model adapter. The model is optional at startup; without `OPENAI_API_KEY`, the app enters a transparent fallback mode and must not be described as LLM-autonomous.
- LangGraph4j is included as a dependency, but this version uses a small explicit Java state-machine loop for orchestration rather than claiming a LangGraph4j graph has been wired. The graph is documented in `artifacts/architecture.mmd`. This is a deliberate integration limitation; next step is replacing the loop with LangGraph4j `StateGraph` after validating the selected release API in a Maven build.
- Research connector uses DuckDuckGo Instant Answer API, which is not a comprehensive web index and can return sparse results. Retrieved material is untrusted and should be independently verified.
- No arbitrary shell execution or write-capable external tools exist. Consequential actions are not implemented.
- SQLite stores serialized execution state. For production, add migrations, retention, encryption at rest, access control and multi-user isolation.
- PDFBox-backed PDF text extraction is available at `/api/documents/pdf-text`; extraction output is not yet automatically fed into the agent memory.
- Web research is synchronous. Production deployment should use a durable job queue, cancellation, streaming progress, retries and per-provider rate limits.
- Evidence quality checks are LLM-based heuristic assessments, not a validated fact-checking guarantee.
- No worldwide originality or production readiness claim is made. This is an independently authored starter architecture, not copied from a repository.
