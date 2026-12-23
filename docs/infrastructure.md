# Infrastructure

External infrastructure services run on the host Docker Engine, independently of the Dev Container.

All services are accessed from the Dev Container through `host.docker.internal` using their published host ports.

## Service Endpoints

| Service | Version | Host | Port | Protocol |
|---|---|---|---|---|
| MySQL | 8.4 | host.docker.internal | 3306 | TCP |
| Redis | 7.4 | host.docker.internal | 6379 | TCP |
| Kafka | 4.0.0 | host.docker.internal | 9094 | Kafka |
| RabbitMQ | 4 | host.docker.internal | 5672 | AMQP |
| Keycloak | 25.0.1 | host.docker.internal | 8180 | HTTP |
| MailHog | 1.0.1 | host.docker.internal | 1025 | SMTP |

## Management Interfaces

| Service | URL |
|---|---|
| Kafka UI | http://host.docker.internal:8090 |
| RabbitMQ Management | http://host.docker.internal:15672 |
| Keycloak Admin | http://host.docker.internal:8180/admin/ |
| MailHog UI | http://host.docker.internal:8025 |

## Docker Containers

| Service | Container Name |
|---|---|
| MySQL | mystack-mysql |
| Redis | mystack-redis |
| Kafka | mystack-kafka |
| Kafka UI | mystack-kafka-ui |
| RabbitMQ | mystack-rabbitmq |
| Keycloak | mystack-keycloak |
| MailHog | mystack-mailhog |

## Connectivity Verification

Verify hostname resolution:

```bash
getent hosts host.docker.internal
```

Verify service connectivity:

```bash
nc -zv -w 3 host.docker.internal 3306
nc -zv -w 3 host.docker.internal 6379
nc -zv -w 3 host.docker.internal 9094
nc -zv -w 3 host.docker.internal 5672
nc -zv -w 3 host.docker.internal 8180
nc -zv -w 3 host.docker.internal 1025
```

## Connection Rules

- Always use published host ports when connecting from the Dev Container.
- Use environment variables for connection settings and credentials.
- Do not use localhost for external infrastructure.
- Do not hardcode container IP addresses.
- Verify application-level connectivity after TCP connectivity succeeds.
- Do not modify or restart infrastructure containers without explicit approval.