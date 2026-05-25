# AGENTS.md

Spring Boot 3.5.13 + Java 21 backend for AI code generation.

## Commands

```bash
# Run application
./mvnw spring-boot:run          # Unix
mvnw.cmd spring-boot:run        # Windows

# Build
./mvnw clean package -DskipTests

# Run tests (requires running MySQL + Redis)
./mvnw test

# Run single test class
./mvnw test -Dtest=UserServiceTest
```

## Setup Requirements

1. Start infrastructure: `docker-compose up -d` (MySQL 8.0 + Redis 7)
2. Initialize database: run `sql/create_table.sql`
3. Create `src/main/resources/application-local.yml` with:
   - OpenAI API key for LangChain4j (`langchain4j.open-ai.chat-model.api-key`)
   - Any local overrides (file is gitignored)

## Architecture

- **Package**: `com.ccyv1.ccy_ai`
- **Port**: 8123, **Context path**: `/api`
- **API docs**: http://localhost:8123/api/doc.html (Knife4j)

### Key Directories
- `ai/` - LangChain4j AI services (code generation)
- `generator/` - MyBatis-Flex code generator
- `genresult/` - Auto-generated CRUD code (do not edit manually)
- `annotation/` + `aop/` - Custom `@AuthCheck` annotation

### MyBatis Code Generation

Edit `TABLE_NAMES` in `generator/MyBatisCodeGenerator.java:16`, then run the `main()` method. Output goes to `genresult/` package.

### Auth System

Use `@AuthCheck(mustRole = "admin")` on controller methods. Roles: `user`, `admin`.

### LangChain4j AI Code Generation

**Configuration** (`application-local.yml`):
```yaml
langchain4j:
  open-ai:
    chat-model:
      base-url: http://coding.boeyo.com/v1  # Proxy service
      model-name: GLM-5
      response-format: json_object  # Forces JSON output
```

**Usage**:
- Define interface with `@SystemMessage` annotation
- LangChain4j auto-generates implementation via `AiServices.create()`
- Supports structured output (POJO classes with Lombok)

**Important**:
- `response-format: json_object` ensures AI returns valid JSON
- GLM-5 may wrap JSON in markdown, but LangChain4j handles it
- Timeout issues with long prompts: nginx proxy has 60s limit

## Notes

- Lombok is required at compile time (configured in `maven-compiler-plugin`)
- Uses `@EnableAspectJAutoProxy(exposeProxy = true)` for AOP proxy access
- Password hashing: MD5 with salt from `UserConstant.SALT`
