# AGENTS.md

## Build & Test

```bash
./gradlew build              # compile + test
./gradlew test               # tests only (JUnit 5)
./gradlew bootRun            # run the app (port 8080)
./gradlew nativeCompile      # build native executable (no Docker)
./gradlew nativeTest         # run tests as native executable
./gradlew bootBuildImage     # build native Docker image
```

Single-module Gradle project. No wrapper install needed — `./gradlew` handles it.

**Native builds** require GraalVM with `native-image` on `GRAALVM_HOME`:
```bash
export GRAALVM_HOME=/root/.sdkman/candidates/java/25.0.2-graalce
export JAVA_HOME=$GRAALVM_HOME
export PATH=$GRAALVM_HOME/bin:$PATH
```

**WSL environment:** This project lives in WSL (Ubuntu). Run all commands from a WSL terminal or prefix with `wsl` when invoking from Windows:
```bash
wsl ./gradlew build
wsl ./gradlew test
```
Do **not** run `gradlew` from Windows PowerShell/CMD against the `\\wsl.localhost\...` UNC path — CMD cannot resolve UNC paths and will default to `C:\Windows`.

## Key Facts

- **Java 25** toolchain.
- **Spring Boot 4.1.0** — uses `spring-boot-starter-webmvc` (renamed from `web` in 4.x).
- **Jackson 3.x** — package is `tools.jackson.databind` (not `com.fasterxml.jackson`).
- Java package is `dev.jasonmiller.recipe_parser` (underscore, not hyphen — hyphens are invalid in Java package names).
- App entrypoint: `src/main/java/dev/jasonmiller/recipe_parser/RecipeParserApplication.java`.
- Single endpoint: `POST /api/v1/recipes/parse`.

## Architecture

`RecipeController` → `RecipeParsingService` → `PageFetcher` (Jsoup) → `List<RecipeExtractor>` (strategy chain, first successful extractor wins). Two extractors: `JsonLdRecipeExtractor` (JSON-LD from `<script>` tags, `@Order(1)`) and `GeminiRecipeExtractor` (LLM fallback via Google Gemini API with URL Context, `@Order(LOWEST_PRECEDENCE)`). `GeminiRateLimiter` enforces a daily request cap.

## Testing

- Test classes use `@SpringBootTest` + JUnit 5 (`@Test` from `org.junit.jupiter.api`).
- Unit tests use local HTML fixtures in `src/test/resources/fixtures/` — no network calls.
- Integration tests (`RecipeParserIntegrationTest`) are `@Disabled` — they hit live URLs. Remove `@Disabled` manually for ad-hoc verification; never enable in CI.
- `nativeTest` runs non-Mockito tests only. Mockito-based tests (`GeminiRecipeExtractorTest`) fail due to Mockito's incompatibility with GraalVM Native Image. Use `./gradlew test` for full coverage including Mockito tests.
- No lint or format plugins configured yet.
