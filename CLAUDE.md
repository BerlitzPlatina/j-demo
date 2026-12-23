# Project Overview

This repository is a Maven multi-module project for learning, experimenting with, and implementing Java Spring Boot technologies.

The root `pom.xml` acts as a Maven aggregator.

The repository contains shared libraries, technology examples, infrastructure integrations, and business applications.

Each module may have its own dependencies, configuration, architecture, and runtime requirements.

# Development Environment

- The project uses VS Code Dev Containers based on Ubuntu.
- All development commands must be executed inside the Dev Container.
- Do not assume commands are executed directly on the host machine.
- The default development user is `vscode`.
- Java 21 (Oracle JDK), Maven, and Python 3.12 are available.
- Docker-in-Docker is enabled.
- Port 8080 is configured for VS Code port forwarding.
- Do not assume all application modules use the same server port.
- Refer to `.devcontainer/devcontainer.json` for environment configuration.

# Technology Stack

The repository uses various technologies, including:

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL
- PostgreSQL
- Redis
- Kafka
- RabbitMQ
- Keycloak
- Liquibase
- Maven
- Docker

Not all technologies are used by every module.

Inspect the target module's `pom.xml` and application configuration to determine its actual technology stack.

# Infrastructure Documentation

Read `docs/infrastructure.md` before implementing or troubleshooting infrastructure integrations.

Use this document as the reference for infrastructure endpoints, published ports, and connection requirements.

If the documentation is missing or outdated, inspect the available configuration and report any discrepancies.

# Docker Environment

- External infrastructure services run on the host Docker Engine.
- The Dev Container uses Docker-in-Docker with a separate Docker daemon.
- Docker commands executed inside the Dev Container may not have access to host Docker containers.
- Do not assume that `docker ps` displays external infrastructure containers.
- Verify the active Docker context before performing Docker-related operations.

# Network Architecture

- The Dev Container and external infrastructure containers may belong to different Docker networks.
- Access external infrastructure through host-published ports.
- Use `host.docker.internal` as the default infrastructure hostname.
- The hostname is mapped through Docker's `host-gateway` configuration.
- Do not use `localhost` to access external infrastructure.
- Do not assume external Docker service names are resolvable.
- Do not hardcode container IP addresses.
- Verify DNS resolution and TCP connectivity before modifying connection settings.
- For Kafka, verify that advertised listeners are reachable from the Dev Container.

# Configuration Rules

- Use environment variables for infrastructure configuration.
- Preserve existing environment variable naming conventions.
- Inspect `application.yml`, `application.properties`, and profile-specific configuration files before making changes.
- Inspect the repository's `.env` configuration when relevant.
- Spring Boot does not automatically load `.env` files.
- Verify how environment variables are loaded before starting or testing an application.
- Do not assume all modules use the same Spring profile.
- Never hardcode credentials or secrets.
- Never commit `.env` files containing secrets.
- Do not expose sensitive environment variables in logs, commands, or responses.
- Do not modify environment configuration without a valid reason.

# Maven Multi-module Rules

- Run Maven commands from the repository root whenever possible.
- Inspect the target module's `pom.xml` before making changes.
- Identify dependencies between modules before implementation.
- Build and test affected modules and their required dependencies.
- Do not assume all modules inherit the same parent POM.
- Do not modify unrelated modules.
- Reuse existing common modules and utilities when appropriate.
- Do not introduce unnecessary dependencies.
- Verify downstream modules when modifying shared libraries.
- Avoid building the entire repository unless necessary.

## Build Commands

Compile a module and its dependencies:

```bash
mvn compile -pl MODULE_NAME -am
```

Test a module and its dependencies:

```bash
mvn test -pl MODULE_NAME -am
```

Verify a module and its dependencies:

```bash
mvn verify -pl MODULE_NAME -am
```

Install a module and its dependencies:

```bash
mvn install -pl MODULE_NAME -am
```

Replace `MODULE_NAME` with the actual Maven module path.

# Development Workflow

For implementation tasks:

1. Understand the task requirements and acceptance criteria.
2. Identify the affected modules.
3. Read relevant source code and documentation.
4. Inspect existing architecture, dependencies, and coding conventions.
5. Create an implementation plan for complex tasks.
6. Implement the required changes.
7. Write or update relevant tests.
8. Compile and verify affected modules.
9. Investigate and resolve detected failures.
10. Review the final changes.
11. Report implementation results and remaining blockers.

# General Development Rules

- Follow existing module architecture and coding conventions.
- Prefer existing implementations over introducing new abstractions.
- Keep changes focused on the requested task.
- Maintain backward compatibility unless explicitly required otherwise.
- Do not perform unrelated refactoring.
- Do not disable tests or validation to bypass failures.
- Do not suppress exceptions to hide underlying problems.
- Do not claim that tests passed unless they were actually executed successfully.

# Infrastructure Constraints

Without explicit approval:

- Do not restart external infrastructure containers.
- Do not remove Docker containers, networks, images, or volumes.
- Do not modify infrastructure Docker Compose configuration.
- Do not modify Dev Container configuration.
- Do not rebuild the Dev Container.
- Do not reset, truncate, or delete existing database data.
- Do not execute destructive database migrations.
- Do not change published ports to resolve connection issues.
- Do not install additional system-level dependencies.
- Do not change Docker network configuration.

# Environment Verification

Use the following commands when investigating environment-related issues.

Check the execution environment:

```bash
whoami
pwd
java -version
mvn -version
python --version
```

Check Docker:

```bash
docker context show
docker info
docker ps
```

Check hostname resolution:

```bash
getent hosts host.docker.internal
```

Check network routing:

```bash
ip route
```

Check TCP connectivity:

```bash
nc -zv -w 3 host.docker.internal PORT
```

Check HTTP connectivity:

```bash
curl -v --connect-timeout 5 URL
```

Replace `PORT` and `URL` with the actual infrastructure endpoint.

Verify command availability before execution. Do not install missing tools without approval.

# Data Access Standards

- Follow the JPA query conventions defined in
  `.claude/rules/jpa-query.md`.
- Reuse existing query builders and predicate utilities.
- Do not duplicate query infrastructure across modules.
- Inspect the target module's persistence technology
  before implementing queries.

# Troubleshooting

When an infrastructure connection fails:

1. Inspect the target module's application configuration.
2. Identify the active Spring profile.
3. Verify that required environment variables are available without exposing their values.
4. Check hostname resolution.
5. Check network routing.
6. Check TCP connectivity.
7. Inspect application logs.
8. Distinguish infrastructure errors from application errors.
9. Identify the root cause before modifying configuration.
10. Report unresolved infrastructure blockers.

Do not modify infrastructure as a workaround for application configuration errors.

Do not modify business logic to bypass infrastructure failures.

# Definition of Done

An implementation task is complete when:

- All requested requirements are implemented.
- Acceptance criteria are satisfied.
- Affected modules compile successfully.
- Required tests pass.
- Relevant documentation is updated when necessary.
- No unrelated changes are introduced.
- No credentials or sensitive information are exposed.
- The final changes have been reviewed.

If verification cannot be completed due to infrastructure or environment issues, report the task as partially verified and describe the remaining blockers.

# Task Completion Report

After completing an implementation task, report:

- Implementation summary.
- Affected modules.
- Important files changed.
- Build and test commands executed.
- Verification results.
- Remaining issues or blockers.

Do not report a task as fully completed when required verification has failed or has not been executed.