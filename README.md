# AI Selenium Tester

**AI-Powered Web Application Testing & Automation Platform**

AI Selenium Tester is an intelligent web testing platform designed to automate the software testing lifecycle. It combines Artificial Intelligence, browser automation, and structured reporting to help teams generate test scenarios, execute automated tests, and analyze application behavior.

The platform uses AI to assist in discovering application functionality and generating test scenarios, Selenium to execute browser-based tests, and structured reporting to make test results easier to analyze and share.

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [How It Works](#how-it-works)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Environment Configuration](#environment-configuration)
- [Docker Services](#docker-services)
- [API Overview](#api-overview)
- [Test Reports](#test-reports)
- [AI Provider Configuration](#ai-provider-configuration)
- [Security Considerations](#security-considerations)
- [Development](#development)
- [Roadmap](#roadmap)

---

## Overview

Traditional software testing often requires significant manual effort to design test cases, execute scenarios, and analyze results.

AI Selenium Tester aims to simplify this process through an AI-assisted testing workflow.

The platform brings together:

1. Application access and discovery.
2. AI-assisted test scenario generation.
3. Automated browser execution with Selenium.
4. Execution monitoring and reporting.
5. Exportable test results in CSV and JSON formats.

The goal is to reduce repetitive testing activities, improve test coverage, and provide structured information about application behavior.

## Key Features

### AI-Powered Test Scenario Generation

- AI-assisted analysis of web application functionality.
- Automated generation of test scenarios.
- Support for multiple AI providers.
- Configurable AI models.
- Configurable minimum number of scenarios per application feature.
- Scenario generation and management through dedicated backend services.

### Automated Browser Testing

- Selenium-based browser automation.
- Remote browser execution using Selenium Standalone Chrome.
- Configurable browser execution settings.
- Headless execution support.
- Configurable implicit waits, explicit waits, and page-load timeouts.
- Execution of selected scenarios or inline scenarios.

### Execution Management

- Start automated test executions.
- Track execution status.
- Retrieve execution details.
- Associate executions with projects and campaigns.
- Monitor test outcomes and execution duration.

### Reporting and Analytics

- Structured test execution reports.
- CSV report export.
- JSON report export.
- Scenario-level execution information.
- Execution status and result summaries.

### Modular Architecture

- Microservices-oriented backend.
- Angular frontend.
- Spring Boot services.
- PostgreSQL persistence.
- Apache Kafka integration.
- Docker-based development environment.

---

## How It Works

The platform is designed around the following workflow:

```text
       WEB APPLICATION
              |
              v
     APPLICATION ACCESS
              |
              v
    AI-ASSISTED ANALYSIS
              |
              v
    TEST SCENARIO GENERATION
              |
              v
      SCENARIO SELECTION
              |
              v
     SELENIUM EXECUTION
              |
              v
      TEST RESULT COLLECTION
              |
              v
       REPORT GENERATION
              |
        +-----+-----+
        |           |
        v           v
       CSV         JSON
```

### Step 1 — Application Access

The testing workflow starts with the application being tested and the information required to access it.

### Step 2 — AI-Assisted Analysis

The AI scenario service supports application analysis and test scenario generation.

### Step 3 — Scenario Generation

The platform generates structured test scenarios based on the analyzed application functionality.

### Step 4 — Test Execution

The Selenium Runner Service executes the selected scenarios through a remote Chrome browser.

### Step 5 — Result Collection

Execution results, statuses, logs, and timing information are collected.

### Step 6 — Report Generation

The platform generates structured reports that can be retrieved and exported in CSV or JSON format.

---

## Architecture

The project follows a modular, microservices-oriented architecture.

### Main Components

| Component | Responsibility |
|---|---|
| QA Platform Frontend | User interface |
| API Gateway | API routing and user-context handling |
| AI Scenario Service | AI-assisted analysis and scenario generation |
| Selenium Runner Service | Browser test execution |
| Reporting Service | Reporting-related backend functionality |
| Quota Billing Service | Usage quotas and billing functionality |
| PostgreSQL | Persistent data storage |
| Apache Kafka | Messaging infrastructure |
| Selenium Chrome | Remote browser automation |

### Architecture Principles

- Separation of responsibilities between services.
- Domain-oriented backend organization.
- Independent service configuration.
- API-based communication.
- Containerized infrastructure.
- Externalized application configuration.

The backend services use a layered structure with domain, application, infrastructure, and presentation responsibilities where implemented.

---

## Technology Stack

### Frontend

- Angular
- TypeScript
- npm

### Backend

- Java
- Spring Boot
- Maven
- Spring Cloud Gateway

### Artificial Intelligence

- OpenAI API
- Anthropic API
- Google Gemini API

### Test Automation

- Selenium WebDriver
- Selenium Standalone Chrome

### Database and Messaging

- PostgreSQL 16
- Apache Kafka

### Infrastructure and DevOps

- Docker
- Docker Compose
- Maven
- npm

---

## Project Structure

```text
ai-selenium-tester/
│
├── ai-scenario-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── api-gateway/
│   ├── src/
│   └── pom.xml
│
├── infra/
│   └── postgres/
│       └── init-databases.sql
│
├── qa-platform-frontend/
│   ├── src/
│   ├── Dockerfile
│   └── package.json
│
├── quota-billing-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── reporting-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── selenium-runner-service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

---

## Prerequisites

Before running the project, make sure the following tools are installed:

- Git
- Docker Desktop
- Docker Compose
- Java Development Kit (JDK), for local backend development
- Maven, for local backend development
- Node.js and npm, for local frontend development

Docker Desktop must be running before starting the containerized environment.

---

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/waelbenjemaa/ai-selenium-tester.git
cd ai-selenium-tester
```

### 2. Configure environment variables

Create your local environment file from the example:

**Windows PowerShell**

```powershell
Copy-Item .env.example .env
```

**Linux / macOS**

```bash
cp .env.example .env
```

### 3. Configure your environment

Open `.env` and configure the required values.

At minimum, configure:

- PostgreSQL password.
- AI provider API key.
- Encryption settings where required.

Do not commit your `.env` file or expose API keys in source code.

### 4. Start the Docker environment

```bash
docker compose up --build -d
```

Check running containers:

```bash
docker compose ps
```

View service logs:

```bash
docker compose logs -f
```

Stop the environment:

```bash
docker compose down
```

To stop the environment and remove the PostgreSQL data volume:

```bash
docker compose down -v
```

**Warning:** The last command deletes persisted PostgreSQL data.

---

## Environment Configuration

The project uses environment variables to externalize configuration.

The `.env.example` file provides the available configuration keys.

### AI Provider Configuration

| Variable | Description |
|---|---|
| `DEFAULT_AI_API_KEY` | Default AI API key |
| `PLATFORM_FALLBACK_GEMINI_KEY` | Gemini fallback API key |
| `PLATFORM_FALLBACK_OPENAI_KEY` | OpenAI fallback API key |
| `PLATFORM_FALLBACK_ANTHROPIC_KEY` | Anthropic fallback API key |
| `PLATFORM_LLM_DEFAULT_GEMINI_MODEL` | Default Gemini model |
| `PLATFORM_LLM_DEFAULT_OPENAI_MODEL` | Default OpenAI model |
| `PLATFORM_LLM_DEFAULT_ANTHROPIC_MODEL` | Default Anthropic model |

### AI API Configuration

| Variable | Description |
|---|---|
| `GEMINI_API_BASE_URL` | Gemini API base URL |
| `GEMINI_API_VERSION` | Gemini API version |
| `OPENAI_API_BASE_URL` | OpenAI API base URL |
| `ANTHROPIC_API_BASE_URL` | Anthropic API base URL |
| `ANTHROPIC_API_VERSION` | Anthropic API version |

### AI Usage and Crawler Configuration

| Variable | Description |
|---|---|
| `PLATFORM_DEFAULT_MONTHLY_TOKEN_LIMIT` | Default monthly token quota |
| `PLATFORM_ESTIMATED_TOKENS_PER_GEN` | Estimated tokens per generation |
| `PLATFORM_ESTIMATED_TOKENS_RANDOM_DATA` | Estimated tokens for random test data |
| `PLATFORM_CRAWLER_MAX_PAGES` | Maximum crawler pages |
| `PLATFORM_CRAWLER_MAX_TABS` | Maximum crawler tabs |
| `PLATFORM_LLM_MIN_SCENARIOS_PER_FEATURE` | Minimum scenarios per feature |

### Billing Configuration

| Variable | Description |
|---|---|
| `APP_PAYMENT_BYPASS` | Payment bypass configuration |
| `BILLING_PRICE_PER_STEP_EUR` | Configured price per step |
| `BILLING_DEFAULT_ESTIMATED_STEPS` | Default estimated execution steps |

### Security and Infrastructure

| Variable | Description |
|---|---|
| `POSTGRES_PASSWORD` | PostgreSQL password |
| `PLATFORM_SECRETS_MASTER_KEY` | Master key for application secrets |
| `PLATFORM_SECRETS_FAIL_FAST` | Secret configuration failure behavior |
| `PLATFORM_SECRETS_REQUIRE_ENCRYPTED` | Encryption requirement |
| `GOOGLE_CLIENT_ID` | Google OAuth client identifier |

The `.env.example` file should be used as the reference for the complete configuration.

---

## Docker Services

The current Docker Compose configuration defines the following services:

| Service | Container | Local Port |
|---|---|---:|
| Frontend | qa-platform-frontend | 4200 |
| PostgreSQL | qa-postgres | 5432 |
| Selenium Chrome | qa-selenium-chrome | 4444 |
| Selenium Viewer | qa-selenium-chrome | 7900 |
| AI Scenario Service | qa-ai-scenario-service | 8081 |
| Selenium Runner Service | qa-selenium-runner-service | 8083 |

### Local Access

| Component | URL |
|---|---|
| Frontend | http://localhost:4200 |
| AI Scenario Service | http://localhost:8081 |
| Selenium Runner Service | http://localhost:8083 |
| Selenium WebDriver | http://localhost:4444 |
| Selenium Viewer | http://localhost:7900 |

The API Gateway, Quota Billing Service, and Reporting Service are part of the repository but are not currently defined as services in the root Docker Compose configuration.

---

## API Overview

The Selenium Runner Service exposes REST endpoints under:

```text
/api/v1
```

### Execution Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/executions` | Start a Selenium execution |
| GET | `/api/v1/executions/{executionRunId}/status` | Retrieve execution status |
| GET | `/api/v1/executions/{executionRunId}` | Retrieve execution details |

### Report Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/reports/{executionRunId}` | Retrieve a test report |
| GET | `/api/v1/reports/projects/{projectId}` | Retrieve project reports |
| GET | `/api/v1/reports/{executionRunId}/export` | Export a test report |

### Start an Execution

The execution endpoint requires an `X-User-Id` request header and a validated JSON request body.

```http
POST /api/v1/executions
Content-Type: application/json
X-User-Id: <user-id>
```

The execution request supports the following fields:

- `projectId`
- `campaignId`
- `targetUrlOverride`
- `selectedScenarioIds`
- `inlineScenarios`
- `browserType`
- `headless`
- `authConfig`
- `paymentTransactionId`

A successful request returns HTTP `202 Accepted`.

### Export a Report

Export reports using the `format` query parameter:

```http
GET /api/v1/reports/{executionRunId}/export?format=CSV
```

Or:

```http
GET /api/v1/reports/{executionRunId}/export?format=JSON
```

JSON is the default export format.

---

## Test Reports

One of the platform's important capabilities is the generation of structured test execution reports.

### CSV Export

CSV files are generated in UTF-8 encoding and contain one record per test execution result.

The exported CSV contains 15 columns:

| Column | Description |
|---|---|
| `report_id` | Report identifier |
| `execution_run_id` | Execution identifier |
| `target_url` | Tested application URL |
| `browser_type` | Browser type |
| `page_title` | Page title |
| `feature_name` | Tested feature |
| `scenario_code` | Scenario identifier |
| `scenario_title` | Scenario title |
| `status` | Execution result status |
| `inputs` | Scenario inputs, serialized as JSON |
| `expected_output` | Expected result |
| `actual_output` | Actual result |
| `logs_summary` | Execution logs summary |
| `duration_ms` | Execution duration in milliseconds |
| `executed_at` | Execution timestamp |

### JSON Export

JSON export provides the complete structured report representation.

It is suitable for:

- Automated report processing.
- Integration with other tools.
- Custom reporting workflows.
- Programmatic analysis of test results.

---

## AI Provider Configuration

The platform includes integrations for multiple AI providers:

- OpenAI
- Anthropic
- Google Gemini

Provider configuration is externalized through environment variables.

This approach allows the platform to configure API credentials, model identifiers, and API endpoints without hardcoding sensitive information into application source code.

Actual provider availability depends on valid credentials and provider configuration.

---

## Security Considerations

Security is an important aspect of the platform architecture.

Recommended practices:

- Never commit `.env` files.
- Never expose API keys in source code.
- Use strong PostgreSQL passwords.
- Protect the master encryption key.
- Configure encrypted secret storage where required.
- Restrict access to internal service endpoints.
- Use secure authentication and authorization mechanisms.
- Avoid exposing internal infrastructure ports in production.

The example environment file contains placeholders only. Real credentials must remain local or be managed through a secure secrets-management solution.

---

## Development

### Backend Development

Backend services are built with Java, Spring Boot, and Maven.

Each backend service has its own Maven project and Dockerfile.

To build an individual service, navigate to its directory and execute:

```bash
mvn clean package
```

### Frontend Development

The frontend is built with Angular and TypeScript.

Navigate to the frontend directory:

```bash
cd qa-platform-frontend
```

Install dependencies:

```bash
npm install
```

Start the development server using the project's configured npm scripts.

```bash
npm start
```

### Docker Development

The root Docker Compose file provides a containerized development environment for the currently configured services.

Use Docker Compose logs and health checks to troubleshoot service startup issues.

---

## Roadmap

Potential future improvements include:

- Expanded browser support.
- More advanced AI-generated test scenarios.
- Improved test coverage analysis.
- Enhanced execution dashboards.
- Advanced reporting and analytics.
- CI/CD pipeline integrations.
- Additional authentication workflow support.
- Extended test data generation.
- More comprehensive test execution history.

The roadmap represents potential future development and does not imply that these capabilities are already available.

---

## Author

**Wael BEN JEMAA**

Software Development Engineer  
Backend Development | Test Automation | Software Quality Engineering

GitHub: [@waelbenjemaa](https://github.com/waelbenjemaa)

---

## License

This project is proprietary software. All rights are reserved by the copyright holder.

See the [LICENSE](LICENSE) file for details.

No permission is granted to use, copy, modify, or distribute this software without prior written authorization.

