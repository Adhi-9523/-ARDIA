# Monitoring report

No live workload was run during packaging; therefore no measured counts or latency values are claimed. At runtime ARDIA publishes Spring Boot Actuator health, Micrometer execution counters, tool-call counters, tool-failure counters and an execution-duration timer. Endpoints: `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`.
