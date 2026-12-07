# Deployment diagram

The local Compose topology is for development and integration testing. Use
managed or appropriately replicated services for production; the single-node
compose configuration is not highly available.

```mermaid
flowchart LR
    browser[Developer browser]
    app[app\nSpring Boot :8080]
    postgres[(postgres :5432)]
    kafka[(kafka :9092)]
    redis[(redis :6379)]
    minio[MinIO API :9000\nConsole :9001]
    prometheus[Prometheus :9090]
    grafana[Grafana :3000]

    browser --> app
    app --> postgres
    app <--> kafka
    app <--> redis
    app --> minio
    app --> prometheus
    prometheus --> grafana
```

## Services, ports, and persistent volumes

| Compose service | Container port(s) | Host port(s) | Persistent volume |
|---|---|---|---|
| `app` | 8080 | 8080 | None; application state is externalized |
| `postgres` | 5432 | 5432 | `postgres_data` |
| `kafka` | 9092 (client), 9093 (controller) | 9092 | `kafka_data` |
| `redis` | 6379 | 6379 | `redis_data` |
| `minio` | 9000 (S3 API), 9001 (console) | 9000, 9001 | `minio_data` |
| `prometheus` | 9090 | 9090 | `prometheus_data` |
| `grafana` | 3000 | 3000 | `grafana_data` |

Use environment variables for database, MinIO, and Grafana credentials. Do not
commit `.env` files or reuse development credentials in production. Internal
service-to-service traffic should use the Compose network; host ports are
published for local development only.

## Startup and health

The application starts after its required dependencies are healthy. PostgreSQL
schema changes are applied by Flyway. Kafka uses KRaft for a local single-node
broker. Redis is a cache/idempotency service and must not be the only durable
copy of business state. MinIO buckets are initialized by deployment
configuration; object access is private by default and uses short-lived
presigned URLs.

Prometheus scrapes application metrics and Grafana reads Prometheus. Secrets
and persistent volume backups require separate secure operational handling.
