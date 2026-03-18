# Architecture Notes

## Component Responsibilities

- `controller-app`
  - Owns the external HTTP contract.
  - Handles request validation and HTTP status mapping.
  - Delegates internal work through gRPC clients.
- `service-a-app`
  - Returns the current server time.
- `service-b-app`
  - Owns order persistence and Flyway migrations.
  - Encapsulates resilience behavior for temporary database outages.

## Service B Resilience Design

The order service does not perform eager schema initialization during Quarkus startup. Instead:

1. Quarkus starts without requiring database connectivity.
2. `DatabaseBootstrapManager` attempts Flyway migration lazily when order requests arrive.
3. The same component retries migration periodically in the background.
4. Order handlers translate transient database failures into gRPC `UNAVAILABLE`.
5. The controller converts that to HTTP `503`.

This keeps process startup independent from backend availability while preserving explicit, observable behavior.
