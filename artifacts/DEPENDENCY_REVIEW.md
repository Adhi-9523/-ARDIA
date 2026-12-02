# Dependency compatibility review (reviewed 2026-11-30)

- Java 21: required by the project; LangGraph4j 1.9.x documentation states Java 17+ baseline.
- Spring Boot 3.5.8: selected as a conservative Java 21 line rather than adopting Spring Boot 4.x and its newer framework baseline.
- LangChain4j 1.24.0: current published stable line observed on Maven Central near review date; Java integration via `langchain4j-open-ai`.
- LangGraph4j 1.9.11: release dated 2026-11-29; dependency included but API integration deferred (see design limitations).
- PDFBox 3.0.8: Apache current 3.0.x release; Java 8+ baseline, so compatible with Java 21. PDF ingestion is not wired yet.
- SQLite JDBC 3.50.3.0: pinned driver.

This is a metadata/source review, not a successful Maven dependency-resolution test. Run `mvn dependency:tree` and `mvn clean verify` in a Maven-enabled environment before submission. References: Spring Boot system requirements, LangGraph4j README/release notes/getting-started, LangChain4j Maven Central, Apache PDFBox downloads.
