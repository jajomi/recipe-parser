<!-- prettier-ignore -->
<div align="center">

# Recipe Parser

**Extract structured recipe data from any URL — powered by JSON-LD and Gemini AI**

[![Java](https://img.shields.io/badge/Java-25-3c873a?style=flat-square&logo=openjdk)](https://openjdk.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6db33f?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![License: AGPL v3](https://img.shields.io/badge/License-AGPL_v3%2B-blue)](https://gnu.org)


[Overview](#overview) • [Features](#features) • [Getting started](#getting-started) • [API reference](#api-reference) • [Configuration](#configuration) • [Testing](#testing)

</div>

A Spring Boot REST API that accepts a URL to a web page containing a recipe and returns the recipe as normalized JSON. It extracts structured data from `<script type="application/ld+json">` tags (schema.org Recipe format), with a Google Gemini LLM fallback for pages that lack structured recipe data.

## Overview

Recipe websites vary widely in how they structure their data. Some use schema.org JSON-LD markup, others rely on client-side rendering, and many have no structured data at all. **Recipe Parser** handles this with a strategy-chain architecture: it tries the most reliable extraction method first, then falls back to AI-powered extraction when needed.

```
Request → RecipeController → RecipeParsingService → PageFetcher (Jsoup)
                                                         ↓
                                              List<RecipeExtractor>
                                              ┌─────────────────────┐
                                              │ 1. JsonLdExtractor  │ ← schema.org JSON-LD
                                              │ 2. GeminiExtractor  │ ← LLM fallback
                                              └─────────────────────┘
                                                 (first match wins)
```

## Features

- **JSON-LD extraction** — Parses schema.org Recipe structured data from `<script>` tags, handling `@graph` wrappers, arrays, `HowToSection` groupings, and ISO 8601 durations.
- **Gemini AI fallback** — When no JSON-LD is found, uses Google Gemini with URL Context to fetch and analyze the page content, extracting recipe data into a structured schema.
- **Extensible extractor chain** — Strategy pattern (`RecipeExtractor` interface) makes it easy to add new extraction methods (e.g., microdata, headless browser).
- **Built-in rate limiting** — Daily request cap for the Gemini API to stay within free-tier quotas.
- **Normalized output** — Consistent JSON response shape regardless of extraction method.
- **GraalVM native image** — Compiles to a standalone native executable with sub-100ms startup time and no JVM required.

## Getting started

### Prerequisites

- **Java 25** or later
- **Git**
- *(Optional)* A [Google Gemini API key](https://aistudio.google.com/apikey) for LLM-based extraction fallback

### Clone and build

```bash
git clone <your-repo-url>
cd recipe-parser
./gradlew build
```

> [!NOTE]
> No Gradle installation needed — the included `./gradlew` wrapper handles everything.

### Run the application

```bash
./gradlew bootRun
```

The server starts on `http://localhost:8080`.

### Environment variables

| Variable | Required | Description |
|----------|----------|-------------|
| `GEMINI_API_KEY` | No | Google Gemini API key for LLM fallback extraction. Without it, pages without JSON-LD return `NO_RECIPE_FOUND`. |

### Native image (GraalVM)

The application can be compiled to a native executable for near-instant startup (~80ms vs ~2-5s on JVM).

**Prerequisites:**
- [GraalVM](https://www.graalvm.org/) 25+ with `native-image` installed
- `GRAALVM_HOME` environment variable set

```bash
# Build native executable
./gradlew nativeCompile

# Run the native executable
./build/native/nativeCompile/recipe-parser
```

To build a native Docker image (requires Docker):

```bash
./gradlew bootBuildImage
docker run --rm -p 8080:8080 docker.io/library/recipe-parser:0.0.1-SNAPSHOT
```

## API reference

### Parse a recipe

```
POST /api/v1/recipes/parse
Content-Type: application/json
```

**Request body:**

```json
{
  "url": "https://www.allrecipes.com/dirty-cabbage-recipe-11952912"
}
```

**Response** (`200 OK`):

```json
{
  "sourceUrl": "https://www.allrecipes.com/dirty-cabbage-recipe-11952912",
  "name": "Dirty Cabbage",
  "author": "Jane Doe",
  "description": "A quick weeknight side dish...",
  "images": ["https://..."],
  "prepTimeMinutes": 15,
  "cookTimeMinutes": 30,
  "totalTimeMinutes": 45,
  "servings": "4",
  "category": "Side Dish",
  "cuisine": "American",
  "ingredients": ["1 head cabbage, chopped", "2 tbsp olive oil"],
  "instructions": [
    { "step": 1, "section": null, "text": "Heat oil in a large skillet..." }
  ],
  "nutrition": { "calories": "180", "raw": { "..." : "..." } },
  "extractionMethod": "JSON_LD"
}
```

### Extraction methods

| Value | Description |
|-------|-------------|
| `JSON_LD` | Extracted from schema.org JSON-LD structured data. Most reliable. |
| `LLM_GEMINI` | Extracted using Google Gemini AI as a fallback. Data may be less precise. |

### Error responses

| Status | Code | Meaning |
|--------|------|---------|
| 400 | `INVALID_REQUEST` | Missing or invalid URL in request body |
| 422 | `NO_RECIPE_FOUND` | Page fetched but no recipe data found |
| 502 | `FETCH_FAILED` | Could not retrieve the page |

**Error response format:**

```json
{
  "sourceUrl": "https://example.com/not-a-recipe",
  "error": "NO_RECIPE_FOUND",
  "message": "No recipe found at the given URL"
}
```

## Configuration

Properties can be set via `application.properties`, environment variables, or command-line arguments.

| Property | Default | Description |
|----------|---------|-------------|
| `gemini.api.key` | _(empty)_ | Gemini API key, sourced from `GEMINI_API_KEY` env var |
| `recipe.extraction.llm-fallback.enabled` | `true` | Enable/disable the Gemini LLM fallback extractor |
| `gemini.rate-limit.daily-max` | `1400` | Maximum Gemini API calls per day (below Google's free tier limit of ~1,500/day) |

> [!TIP]
> Set `recipe.extraction.llm-fallback.enabled=false` to use only JSON-LD extraction and avoid any Gemini API calls.

## Testing

```bash
./gradlew test
```

- Unit tests use local HTML fixtures in `src/test/resources/fixtures/` — no network calls required.
- Integration tests (`RecipeParserIntegrationTest`) are `@Disabled` by default as they hit live URLs. Remove `@Disabled` manually for ad-hoc verification.

## Known limitations

- **No headless browser rendering** — Pages that rely on client-side JS to inject JSON-LD will not work. A headless browser (e.g., Playwright) would be needed.
- **No ingredient parsing** — Ingredients are returned as raw strings (e.g., `"2 cups flour, sifted"`). Splitting into quantity/unit/name is out of scope.
- **No caching** — Each request fetches and parses from scratch. A Caffeine or Redis cache keyed by URL would be a natural addition.
- **No API authentication or rate limiting** — The service is open by default.
- **No microdata fallback** — Only JSON-LD and Gemini extraction are implemented; `itemprop`-based microdata is not supported.
- **No retry logic** — Gemini API failures are treated as "skip" rather than retried with backoff.
