# Polyglot Persistence with Quarkus 4 and Eclipse JNoSQL

Explore MongoDB with Quarkus and open Java persistence standards: Jakarta NoSQL, Jakarta Data, and Jakarta Query, powered by Eclipse JNoSQL.

This example is a companion to the [Micronaut JNoSQL demo](https://github.com/otaviojava/micronaut-jnosql-demo-2026). It retains the same domain entity, Jakarta Data repository, and HTTP API while using Quarkus REST and ArC instead of Micronaut and Eclipse Open DI.

## Requirements

- Java 21 or later
- Maven 3.9+
- Docker with Docker Compose, or an existing MongoDB instance

The example targets the following versions:

| Component | Version |
| --- | --- |
| Quarkus | 4.0.2.1 |
| Quarkus JNoSQL extension | 4.0.1 |
| Eclipse JNoSQL | 2.0.0-M3 (managed by the extension) |
| MongoDB | 8.0 |

The [Quarkus JNoSQL 4.0.1 release](https://github.com/quarkiverse/quarkus-jnosql/releases/tag/4.0.1) integrates Eclipse JNoSQL 2.0.0-M3. The MongoDB extension supplies the JNoSQL driver and Lite processor. The compiler enables annotation processing so that repository and mapping implementations can be generated at build time.

## How it works

```mermaid
flowchart TD
    H[HTTP Client] --> R[Quarkus REST]
    R --> D[Jakarta Data Repository]
    D --> L[Eclipse JNoSQL Lite]
    L --> M[MongoDB Driver]
    M --> DB[(MongoDB)]
    C[Quarkus ArC / CDI Lite] -. Bean injection .-> R
    C -. Bean injection .-> L
```

- **Product:** Java record mapped using Jakarta NoSQL.
- **Products:** Jakarta Data CRUD repository with a derived search method.
- **ProductResource:** Jakarta REST resource that injects the repository.
- **Quarkus JNoSQL:** integrates JNoSQL Lite and the MongoDB driver with Quarkus.
- **Quarkus ArC:** handles dependency injection.

Jakarta Query is available through JNoSQL; this example demonstrates derived repository queries rather than explicit query strings.

## Getting started

From the project root, start MongoDB:

```bash
docker compose up -d --wait
```

Alternatively, run the database directly:

```bash
docker run -d --name quarkus-jnosql-mongodb \
  -p 127.0.0.1:27017:27017 mongo:8.0
docker exec quarkus-jnosql-mongodb mongosh --quiet \
  --eval 'db.adminCommand({ping:1})'
```

Wait for a successful ping before starting the app. Use only one method to avoid a port conflict.

The default MongoDB connection is configured in `src/main/resources/application.properties`:

```properties
quarkus.mongodb.connection-string=${MONGODB_URI:mongodb://localhost:27017}
jnosql.document.database=quarkus_jnosql
```

To use a different MongoDB instance, set the `MONGODB_URI` environment variable. The Quarkus extension uses the MongoDB client managed by Quarkus. Dev Services are disabled because this demo uses an explicit database.

Start the application:

```bash
mvn quarkus:dev
```

The HTTP API is available at http://localhost:8080/products.

To build and run the packaged JVM application:

```bash
mvn clean package
java -jar target/quarkus-app/quarkus-run.jar
```

The package command runs the integration test, so keep MongoDB running.

## Explore the REST API

Create two products:

```bash
curl -i -X POST http://localhost:8080/products \
  -H 'Content-Type: application/json' \
  -d '{"id":"p1","name":"Keyboard"}'

curl -i -X POST http://localhost:8080/products \
  -H 'Content-Type: application/json' \
  -d '{"id":"p2","name":"Monitor"}'
```

Retrieve, list, search, and delete products:

```bash
curl -i http://localhost:8080/products/p1
curl -i http://localhost:8080/products
curl -i 'http://localhost:8080/products/search?name=Keyboard'
curl -i -X DELETE http://localhost:8080/products/p1
```

## Integration tests

With MongoDB running:

```bash
mvn clean verify
```

The included Quarkus test exercises product creation, retrieval, listing, derived queries, deletion, and a subsequent 404 against a separate test database. The GitHub Actions workflow provisions MongoDB and runs the same Maven command.

Check the resolved JNoSQL dependencies:

```bash
mvn dependency:tree -Dincludes=org.eclipse.jnosql:*,org.eclipse.jnosql.mapping:*,org.eclipse.jnosql.lite:*,org.eclipse.jnosql.databases:*
```

Stop the application with Ctrl+C, followed by `docker compose down`. If you used the standalone container, use `docker rm -f quarkus-jnosql-mongodb` instead.

This demo targets local JVM execution. Native builds, authentication, and production database configuration are outside its scope.

## References

- [Quarkus JNoSQL 4.0.1](https://github.com/quarkiverse/quarkus-jnosql/releases/tag/4.0.1)
- [Quarkus JNoSQL documentation](https://docs.quarkiverse.io/quarkus-jnosql/dev/)
- [Eclipse JNoSQL](https://www.jnosql.org/)
- [Jakarta Data](https://jakarta.ee/specifications/data/)
- [Jakarta NoSQL](https://jakarta.ee/specifications/nosql/)
- [Micronaut companion demo](https://github.com/otaviojava/micronaut-jnosql-demo-2026)
