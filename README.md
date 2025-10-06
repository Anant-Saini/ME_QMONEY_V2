# QMoney - Personal Portfolio Analyzer (Java Backend)

QMoney is a Java-based backend application that analyzes and simulates stock portfolios using real-time/archived market data. Built as part of Crio.Do’s ME_QMONEY_V2 program, it emphasizes clean coding practices, modular design, multithreading, robust testing, and integration with external REST APIs.

## Table of Contents
- Project Description
- Features
- Project Structure
- Technologies Used
- Learning Objectives (per module)
- Prerequisites
- Installation & Setup
- Usage Examples
- API Documentation
- Testing Instructions
- Deployment
- Contributing Guidelines
- Troubleshooting
- Future Enhancements
- Author

## Project Description
QMoney enables users to load portfolio data (e.g., purchased symbols and quantities), fetch market prices for given dates, compute portfolio returns, and rank stocks based on performance. The application demonstrates core backend skills including HTTP integrations, JSON parsing, business logic encapsulation, error handling, and concurrent data processing to improve performance when querying multiple symbols.

Primary use cases:
- Load a user’s portfolio from CSV/JSON.
- Fetch historical prices for a date window via REST APIs.
- Calculate total returns and daily returns.
- Sort and rank stocks by performance metrics.
- Provide clean abstractions for swapping data sources or strategies.

## Features
- Portfolio ingestion from configurable data sources (CSV/JSON)
- Market data retrieval using REST APIs (with graceful fallbacks)
- Computation of total returns, daily returns, and sorted rankings
- Configurable date ranges and symbols list
- Concurrency-enabled price fetching for higher throughput
- Robust error handling and input validation
- Clean separation of concerns (models, services, utils)
- Ready-to-extend design for new providers and strategies

## Project Structure
The top-level layout mirrors an industry-style Java Gradle project.

- build.gradle / settings.gradle: Gradle configuration
- gradle/ and gradlew: Wrapper for reproducible builds
- qmoney/
  - src/
    - main/java/
      - com/crio/warmup/stock/
        - model/            (POJOs: Candle, PortfolioTrade, TotalReturnsDto, etc.)
        - provider/         (Market data provider integrations)
        - service/          (Business logic: return calculations, ranking)
        - util/             (Common helpers/parsers)
        - App.java          (Entry point if applicable)
    - main/resources/      (Configs, sample data)
    - test/java/           (Unit and integration tests)
- __CRIO__/                (Crio-specific metadata/instructions)

Note: Actual packages may vary slightly; see qmoney directory for the authoritative structure.

## Technologies Used
- Java 8+ (core language)
- Gradle (build automation & dependency management)
- JUnit/Jupiter (testing framework)
- Jackson/Gson (JSON serialization/deserialization)
- OkHttp/HttpClient/RestTemplate (HTTP clients; as configured)
- Lombok (optional for boilerplate reduction)

## Learning Objectives (per module)
1) Module: Basics & Models
- Define domain models (PortfolioTrade, Candle) and parse input data
- Read CSV/JSON, validate input, and map to POJOs
- Implement basic sorting/filtering of stock data

2) Module: REST Integration
- Call external market data APIs
- Parse JSON responses into domain models
- Handle HTTP errors, timeouts, and rate limits gracefully

3) Module: Business Logic & Returns
- Compute daily/total returns
- Rank and filter symbols by performance
- Encapsulate logic in testable services

4) Module: Concurrency & Performance
- Parallelize network calls for multiple symbols
- Use ExecutorService/ForkJoin/parallel streams safely
- Ensure thread-safety and deterministic results

5) Module: Testing & Quality
- Write unit/integration tests with good coverage
- Mock HTTP and data sources
- Enforce clean code and SOLID principles

## Prerequisites
- Java JDK 8 or higher
- Gradle 6+ (or use included Gradle Wrapper)
- Internet access for market data API calls
- Git (to clone the repository)

## Installation & Setup
1) Clone repository
   git clone <repo-url>
   cd anantsaini-india-ME_QMONEY_V2

2) Configure environment
- Ensure JAVA_HOME is set to JDK 8+
- Optional: Configure API base URL or keys in application properties or environment variables if applicable

3) Build project
   ./gradlew clean build

4) Run tests (optional)
   ./gradlew test

5) Run application (if an executable entry is provided)
   ./gradlew run
   or run App.java from your IDE

## Usage Examples
- Compute total returns for a sample portfolio file and date range
  Example workflow:
  1. Place input JSON/CSV under src/main/resources (e.g., portfolio.json)
  2. Configure startDate/endDate in config or pass as args
  3. Execute service method or main class to print ranked symbols by returns

Sample pseudo-code:
PortfolioService service = new PortfolioService(provider);
List<RankedReturn> results = service.rankByReturn(portfolio, startDate, endDate);
results.forEach(System.out::println);

## API Documentation
If exposing internal REST endpoints (optional/if implemented):
- GET /api/v1/health -> Application health
- POST /api/v1/returns -> Body: portfolio + date range; Response: ranked returns
- GET /api/v1/prices?symbol=XYZ&start=YYYY-MM-DD&end=YYYY-MM-DD -> Price candles

Request/Response schemas can be found in the model package. When using external market APIs, see provider interfaces for request parameters and error codes handled.

## Testing Instructions
- Run unit tests
  ./gradlew test

- Add new tests in src/test/java under corresponding packages
- Mock external calls using stubs or WireMock where available
- Validate edge cases: invalid symbols, empty portfolio, API failures, partial data

## Deployment
- Packaged as a JVM application; can be containerized with Docker
- Sample Dockerfile (conceptual):
  FROM eclipse-temurin:17-jre
  WORKDIR /app
  COPY build/libs/qmoney-*.jar app.jar
  ENTRYPOINT ["java","-jar","/app/app.jar"]

- Configure environment variables (API base URLs/keys) via deployment platform
- Suitable for deployment on Heroku, GCP, AWS, or on-prem VMs

## Contributing Guidelines
- Fork and create a feature branch
- Follow conventional commits and meaningful PR descriptions
- Write tests for new features/bug fixes
- Ensure ./gradlew build passes before submitting PR
- Adhere to code style and package conventions

## Troubleshooting
- Build fails: Ensure correct JDK version and clean gradle cache (rm -rf ~/.gradle/caches)
- API timeouts: Check network connectivity and retry logic/backoff settings
- Unexpected results: Inspect logs, verify input dates/symbols, confirm API data availability
- Concurrency issues: Run with single-thread to isolate (disable parallelism) and add tests

## Future Enhancements
- Plug-in architecture for multiple market data providers
- Caching layer to reduce API calls
- CLI/REST interface with richer query options
- Persistence layer for portfolios and historical runs
- Grafana/Prometheus metrics for performance monitoring

## Author
- Name: Anant Saini
- Program: Crio.Do – ME_QMONEY_V2
- Role: Java Backend Developer (Portfolio Project)
- Contact: https://gitlab.crio.do/anantsaini-india
