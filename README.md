# Demo System

Production-like Quarkus demo system built as a Maven multi-module repository. It exposes a REST API in a controller service, delegates to two internal gRPC services, persists orders in PostgreSQL, and includes Helm deployment assets for all components.

## Repository Tree

```text
.
├── .github/workflows/ci.yml
├── .gitignore
├── README.md
├── docker-compose.yaml
├── docs/architecture.md
├── helm/demo-system/
├── pom.xml
├── controller-app/
├── service-a-app/
├── service-b-app/
└── shared-grpc-contract/
```

## Architecture Overview

- `controller-app`
  - Quarkus REST application exposing:
    - `GET /api/time`
    - `GET /api/orders`
    - `POST /api/orders`
    - `DELETE /api/orders/{id}`
  - Calls internal gRPC services using blocking stubs.
- `service-a-app`
  - Quarkus gRPC service returning the current server time.
- `service-b-app`
  - Quarkus gRPC service for order management.
  - Uses PostgreSQL and Flyway.
  - Starts even when PostgreSQL is unavailable.
  - Returns gRPC `UNAVAILABLE` when the database is temporarily unreachable.
- `shared-grpc-contract`
  - Shared protobuf contracts and generated Java stubs.
- `helm/demo-system`
  - Single chart deploying controller, service A, service B, and PostgreSQL.

REST flow:

```text
REST client -> controller-app -> gRPC -> service-a-app
REST client -> controller-app -> gRPC -> service-b-app -> PostgreSQL
```

## Module Structure

- `shared-grpc-contract`: shared protobuf and generated gRPC Java classes
- `service-a-app`: gRPC time service
- `service-b-app`: gRPC order service with PostgreSQL + Flyway
- `controller-app`: REST API that maps gRPC responses/errors to HTTP

## Prerequisites

- Java 21
- Maven 3.9+
- Docker
- Helm 3.x for Kubernetes deployment

## Build And Test

Run everything from the repository root:

```bash
mvn clean verify
```

This builds all modules and runs:

- controller REST tests
- service A gRPC tests
- service B service/repository/gRPC/resilience tests

Service B integration tests use Testcontainers with PostgreSQL and Toxiproxy.

## Build Container Images With Quarkus

This repository uses the Quarkus Docker image extension for all three deployables:

- `controller-app`
- `service-a-app`
- `service-b-app`

The extension artifact is `io.quarkus:quarkus-container-image-docker`.

If you are adding it to an existing Quarkus module, install it in that module with:

```bash
mvn -pl controller-app quarkus:add-extension -Dextensions="quarkus-container-image-docker"
mvn -pl service-a-app quarkus:add-extension -Dextensions="quarkus-container-image-docker"
mvn -pl service-b-app quarkus:add-extension -Dextensions="quarkus-container-image-docker"
```

In this repository the extension is already configured in each application module, and each app also sets:

- `quarkus.container-image.builder=docker`
- `quarkus.container-image.group=mikaelblomstrom`
- a module-specific `quarkus.container-image.name`
- `quarkus.container-image.tag=latest`

That means the default image names produced in this environment are:

- `mikaelblomstrom/controller-app:latest`
- `mikaelblomstrom/service-a-app:latest`
- `mikaelblomstrom/service-b-app:latest`

The naming convention is:

```text
<group>/<name>:<tag>
```

For example:

- `group`: `mikaelblomstrom`
- `name`: `controller-app`
- `tag`: `latest`

Result:

```text
mikaelblomstrom/controller-app:latest
```

Build a single image with Quarkus:

```bash
mvn -pl controller-app package -Dquarkus.container-image.build=true
```

Build all three application images from the root:

```bash
mvn package -Dquarkus.container-image.build=true
```

Override the registry namespace or tag at build time if needed:

```bash
mvn -pl service-b-app package \
  -Dquarkus.container-image.build=true \
  -Dquarkus.container-image.group=myteam \
  -Dquarkus.container-image.tag=1.0.0
```

That produces:

```text
myteam/service-b-app:1.0.0
```

Quarkus uses the Docker daemon available on the machine because the configured builder is `docker`.

Important: the Helm chart also defaults to `tag: latest`, so the image tags produced by Quarkus and the tags referenced by Kubernetes now match exactly.

## Run Locally

Start PostgreSQL:

```bash
docker compose up -d postgres
```

Start Service A:

```bash
mvn -pl service-a-app quarkus:dev
```

Start Service B:

```bash
mvn -pl service-b-app quarkus:dev
```

Start the Controller:

```bash
mvn -pl controller-app quarkus:dev
```

Default ports:

- Controller HTTP: `8080`
- Service A HTTP: `8081`
- Service A gRPC: `9001`
- Service B HTTP: `8082`
- Service B gRPC: `9002`
- PostgreSQL: `5432`

## Example API Calls

Get time:

```bash
curl http://localhost:8080/api/time
```

List orders:

```bash
curl http://localhost:8080/api/orders
```

Create order:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Alice",
    "productName": "Keyboard",
    "quantity": 2
  }'
```

Delete order:

```bash
curl -X DELETE http://localhost:8080/api/orders/1
```

## gRPC Status Semantics

Service A:

- `OK`: time returned successfully

Service B:

- `OK`: request completed successfully
- `UNAVAILABLE`: database is temporarily unavailable
- `INVALID_ARGUMENT`: input validation failed
- `NOT_FOUND`: delete requested for a missing order

Controller mappings:

- gRPC `UNAVAILABLE` from service B -> HTTP `503 Service Unavailable`
- gRPC `NOT_FOUND` -> HTTP `404 Not Found`
- gRPC `INVALID_ARGUMENT` -> HTTP `400 Bad Request`

Example outage response:

```json
{
  "code": "SERVICE_UNAVAILABLE",
  "message": "Order service is temporarily unavailable"
}
```

## Service B Startup Without PostgreSQL

The order service is intentionally designed so database connectivity is not a hard startup dependency.

Key implementation points:

- Flyway `migrate-at-start` is disabled.
- The datasource uses a lazy connection pool configuration.
- A bootstrap component attempts migrations lazily during request handling and on a scheduled retry loop.
- Database access failures mark the service as temporarily unavailable instead of crashing the process.
- When PostgreSQL becomes reachable later, Flyway migration succeeds and subsequent gRPC requests work without restarting the service.

This is explicitly covered by tests in `service-b-app`.

## Helm Deployment

The Helm chart uses the same image naming model as the Quarkus build output. The default repositories in `helm/demo-system/values.yaml` are:

- `mikaelblomstrom/controller-app`
- `mikaelblomstrom/service-a-app`
- `mikaelblomstrom/service-b-app`

That matches the default Quarkus container image configuration in each module, so a local image build and a Helm deploy line up without extra renaming.

The chart also computes the in-cluster Service DNS names from the Helm release name and chart fullname helpers. By default you should leave these values empty and let the templates derive the correct hostnames automatically:

- `controller.grpc.serviceAHost`
- `controller.grpc.serviceBHost`
- `serviceB.db.host`

This avoids hostname drift such as `demo-system-postgres` vs `demo-system-demo-system-postgres` when the release name changes.

### Docker Desktop Kubernetes

For Docker Desktop Kubernetes, build the images locally first:

```bash
mvn package -Dquarkus.container-image.build=true
```

Then install the chart with the Docker Desktop override file:

```bash
helm install demo-system helm/demo-system \
  -f helm/demo-system/values-docker-desktop.yaml
```

`values-docker-desktop.yaml` sets `imagePullPolicy: Never` for the three Quarkus applications. That prevents Kubernetes from trying to pull `docker.io/mikaelblomstrom/...` and forces it to use the images that already exist in the local Docker Desktop image store.

If you change the image tag during the Quarkus build, pass the same tag into Helm:

```bash
helm upgrade --install demo-system helm/demo-system \
  -f helm/demo-system/values-docker-desktop.yaml \
  --set controller.image.tag=1.0.0 \
  --set serviceA.image.tag=1.0.0 \
  --set serviceB.image.tag=1.0.0
```

Lint the chart:

```bash
helm lint helm/demo-system
```

Render manifests:

```bash
helm template demo-system helm/demo-system
```

Install:

```bash
helm install demo-system helm/demo-system
```

Override images if needed:

```bash
helm install demo-system helm/demo-system \
  --set controller.image.repository=mikaelblomstrom/controller-app \
  --set controller.image.tag=1.0.0 \
  --set serviceA.image.repository=mikaelblomstrom/service-a-app \
  --set serviceA.image.tag=1.0.0 \
  --set serviceB.image.repository=mikaelblomstrom/service-b-app \
  --set serviceB.image.tag=1.0.0
```

If you change the Quarkus image group or name during the build, set the same repository values in Helm so Kubernetes pulls the exact tags you produced.

## Dockerfiles

Each deployable module includes `src/main/docker/Dockerfile.jvm` for standard Quarkus fast-jar container builds.

## GitHub Readiness

The repository includes:

- `.github/workflows/ci.yml` for Maven build and test execution
- `.gitignore` suitable for Quarkus/Maven development
- Helm chart assets
- project documentation and local run instructions
