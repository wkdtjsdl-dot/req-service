# sales-service Development Guide for Gemini

This document summarizes the established coding conventions, architectural patterns, and technical stack observed in the `sales-service` project, specifically through the analysis of the `cust` module. This guide will serve as a reference for Gemini to ensure consistency and adherence to project standards in future development tasks.

## 1. Core Architectural Pattern: Hexagonal/Clean Architecture

The `sales-service` rigorously follows the Hexagonal Architecture (also known as Ports and Adapters) or Clean Architecture principles. This is evident in its clear separation of concerns across `domain`, `application`, `adapter`, and `shared` layers.

## 2. Key Technology Stack

*   **Language**: Kotlin
*   **Framework**: Spring Boot 3.5 + Spring WebFlux
*   **Reactive**: Kotlin Coroutines for asynchronous operations
*   **Database**: PostgreSQL with R2DBC (reactive database access)
*   **Query Builder**: jOOQ (for type-safe and dynamic query generation)
*   **Mapping**: MapStruct (for DTO and domain model transformations)
*   **API Documentation**: Swagger

## 3. File Structure and Naming Conventions

The project structure is organized by architectural layers, with domain-specific modules nested within these layers. All file and class names adhere to **PascalCase**.

```
sales-service/src/main/kotlin/com/idrsys/ailis/sales/
├── domain/                    # Business entities and core logic
│   └── model/                 # Domain models (e.g., Cust.kt)
├── application/               # Use cases and application services
│   ├── dto/
│   │   ├── query/             # Query DTOs (e.g., CustWithSalsPicInfo.kt)
│   │   ├── request/
│   │   │   └── [domain]/      # Request DTOs (e.g., CustSearchParam.kt, CustCommand.kt)
│   │   └── response/
│   │       └── [domain]/      # Response DTOs (e.g., CustResponse.kt, CustListResponse.kt)
│   ├── required/
│   │   └── repository/
│   │       └── [domain]/      # Repository interfaces (Ports) (e.g., CustCustomRepository.kt)
│   └── usecase/
│       └── [domain]/          # Use Case interfaces (e.g., CustUseCase.kt)
│   └── service/
│       └── [domain]/          # Application Service implementations (e.g., CustService.kt)
├── adapter/                   # External interface adapters
│   ├── persistence/           # jOOQ-specific mappers/utilities
│   ├── repository/
│   │   └── [domain]/          # Repository implementations (Adapters) (e.g., CustCustomRepositoryImpl.kt)
│   └── web/
│       └── [domain]/          # REST Controllers (e.g., CustController.kt)
└── shared/                    # Shared utilities and common code
    └── mapper/
        └── [domain]/          # MapStruct Mappers (e.g., CustMapper.kt)
```

**Naming Rules:**

*   **Controller**: `[Domain]Controller.kt` (e.g., `CustController.kt`)
*   **UseCase**: `[Domain]UseCase.kt` (e.g., `CustUseCase.kt`)
*   **Service**: `[Domain]Service.kt` (e.g., `CustService.kt`)
*   **Repository (Port)**: `[Domain]CustomRepository.kt` (e.g., `CustCustomRepository.kt`)
*   **Repository (Adapter)**: `[Domain]CustomRepositoryImpl.kt` (e.g., `CustCustomRepositoryImpl.kt`)
*   **Domain Model**: `[Domain].kt` (e.g., `Cust.kt` - though not explicitly found for `cust` in `sales-service`, it's a general pattern)
*   **DTO (Request - Command)**: `[Domain]Command.kt` (e.g., `CustCommand.kt`)
*   **DTO (Request - Search)**: `[Domain]SearchParam.kt` (e.g., `CustSearchParam.kt`)
*   **DTO (Response)**: `[Domain]Response.kt`, `[Domain]ListResponse.kt` (e.g., `CustResponse.kt`, `CustListResponse.kt`)
*   **Mapper**: `[Domain]Mapper.kt` (e.g., `CustMapper.kt`)

## 4. Implementation Patterns and Style

*   **Reactive Programming**: Consistent use of Kotlin Coroutines (`suspend` functions, `Flow`) for non-blocking operations.
*   **jOOQ for Querying**:
    *   `DSLContext` is used to build type-safe SQL queries.
    *   `generated.jooq.Tables` are used for table and field references.
    *   Dynamic `Condition` building for search parameters.
    *   **Parameter Binding**: `databaseClient.sql(query.sql)` followed by `query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }` is the standard for binding parameters to R2DBC `DatabaseClient`.
*   **R2DBC for Data Access**: `DatabaseClient` is used for executing queries and mapping results.
*   **MapStruct for Mapping**: Used for converting between domain models, query DTOs, and response DTOs.
*   **Pagination**: Handled using `org.springframework.data.domain.Pageable` and `PageImpl`.
*   **Excel Export**: Utilizes `ReactiveExcelWriter` and `@ExcelColumn` annotations on response DTOs.
*   **Dependency Injection**: Constructor injection is preferred.

## 5. Gemini-Specific Coding Guidelines

To avoid subtle mistakes and ensure strict adherence to project-specific implementation styles, the following rules must be followed:

*   **Repository Responsibility Rule:**
    *   Interfaces in `application/required/repository` are strictly separated by responsibility.
    *   `[Domain]CustomRepository` is exclusively for **SELECT** queries (e.g., `find...`, `count...`).
    *   `[Domain]Repository` is exclusively for **CUD** operations (e.g., `save`, `delete`).

*   **Row Mapper Implementation Rule:**
    *   When creating Row-to-DTO/Domain mapper functions, they must be located in a dedicated file within the `adapter/persistence/mapper` package (e.g., `MyObjectMapper.kt`).
    *   The function must be an `internal` top-level extension function on `io.r2dbc.spi.Row`.
    *   **Crucially**, each field in the target object must be mapped directly from the `Row` by calling `this.get("column_name", Type::class.java)`. Do **not** create an intermediate jOOQ record object within the mapper function.

*   **File and Class Naming:**
    *   Each `.kt` file should contain only one primary public class or interface, and the file name must match it.
    *   For files containing only top-level functions (like row mappers), the file name should describe its purpose (e.g., `ContractWithDetailsMapper.kt`).
    *   When creating new modules, always prefer that file names and class/interface names match, even if existing modules have inconsistencies (e.g., `cust` module's `CustCommand.kt` file containing `CustUpdateCommand` class).