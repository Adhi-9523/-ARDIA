# Production-readiness assessment

Status: prototype / educational project; not production-ready.

Implemented in source: input length validation, bounded agent loop, environment-based API key, HTTP connect/request timeouts, no arbitrary command execution, SQLite persistence, actuator metrics, error recording, untrusted-evidence prompting.

Before production: authenticate users; authorize execution access; add CSRF policy review; isolate tenants; add SSRF/domain allowlists for any URL-fetching tools; enforce outbound egress controls; add token/cost budgets; add asynchronous job execution and cancellation; add retries with backoff; redact sensitive data; add database migrations/backups; pin and scan dependencies; add rate limits; validate source provenance; add robust structured logs/tracing; test model prompt-injection resistance; add human review for consequential decisions.
