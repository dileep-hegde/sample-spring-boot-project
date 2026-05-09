# Movie Dashboard REST API

A small but well-structured Spring Boot 3 + Java 17 sample project that demonstrates
the backend concepts most often asked in interviews and coding assessments:

* Layered architecture (controller → service → repository → entity)
* DTOs for request/response (entities are never exposed)
* Bean Validation (`jakarta.validation`)
* Centralised exception handling with `@RestControllerAdvice`
* JPA relationships (`@ManyToMany`, `@OneToMany`)
* Custom JPQL **and** native queries
* Pagination + sorting using `Pageable` / `Page`
* Constructor injection via Lombok `@RequiredArgsConstructor`
* Unit tests with JUnit 5 + Mockito
* H2 in-memory database with seed data
* OpenAPI / Swagger UI

---

## 1. Tech stack

| Layer        | Technology                          |
| ------------ | ----------------------------------- |
| Language     | Java 17                             |
| Framework    | Spring Boot 3.2.x                   |
| Build        | Maven                               |
| Persistence  | Spring Data JPA + Hibernate         |
| Database     | H2 (in-memory)                      |
| Validation   | Jakarta Validation                  |
| Boilerplate  | Lombok                              |
| Tests        | JUnit 5 + Mockito + AssertJ         |
| Docs         | springdoc-openapi (Swagger UI)      |

---

## 2. Project structure

```
com.example.moviedashboard
├── MovieDashboardApplication.java
├── controller       # REST endpoints (HTTP layer only)
│   ├── MovieController.java
│   ├── GenreController.java
│   └── ReviewController.java
├── service          # Service interfaces (business logic contracts)
│   ├── MovieService.java
│   ├── GenreService.java
│   └── ReviewService.java
├── service.impl     # Service implementations
│   ├── MovieServiceImpl.java
│   ├── GenreServiceImpl.java
│   └── ReviewServiceImpl.java
├── repository       # Spring Data JPA repositories + custom queries
│   ├── MovieRepository.java
│   ├── GenreRepository.java
│   └── ReviewRepository.java
├── entity           # JPA @Entity classes
│   ├── Movie.java
│   ├── Genre.java
│   └── Review.java
├── dto
│   ├── request      # Inbound payloads (with @Valid)
│   │   ├── CreateMovieRequest.java
│   │   ├── UpdateMovieRequest.java
│   │   ├── CreateGenreRequest.java
│   │   └── CreateReviewRequest.java
│   └── response     # Outbound payloads
│       ├── MovieResponse.java
│       ├── GenreResponse.java
│       ├── ReviewResponse.java
│       ├── PageResponse.java
│       └── ApiErrorResponse.java
├── exception        # Custom exceptions + @RestControllerAdvice
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   └── GlobalExceptionHandler.java
├── mapper           # Entity ↔ DTO conversion
│   ├── MovieMapper.java
│   ├── GenreMapper.java
│   └── ReviewMapper.java
├── config           # Application configuration
│   └── OpenApiConfig.java
└── util             # Constants and helpers
    └── ApiConstants.java
```

---

## 3. Running the project

```bash
mvn spring-boot:run
```

| URL                                | Purpose         |
| ---------------------------------- | --------------- |
| `http://localhost:8080/swagger-ui.html` | Swagger UI      |
| `http://localhost:8080/h2-console`      | H2 web console  |

H2 console connection:

* JDBC URL: `jdbc:h2:mem:moviedb`
* Username: `sa`
* Password: *(empty)*

The database is pre-seeded from `src/main/resources/data.sql` with three movies,
four genres and three reviews so you can exercise every endpoint immediately.

---

## 4. Entity model

```
                   ┌───────────┐ many-to-many ┌──────────┐
                   │   Movie   │──────────────│  Genre   │
                   └─────┬─────┘  movie_genres└──────────┘
                         │ one-to-many
                         ▼
                    ┌──────────┐
                    │  Review  │
                    └──────────┘
```

* **Movie ↔ Genre**: many-to-many through join table `movie_genres`.
* **Movie ↔ Review**: one-to-many; deleting a movie cascades to its reviews
  (`orphanRemoval = true`, `cascade = ALL`).

---

## 5. REST API reference

Base path: `http://localhost:8080`

### Movies

| Method | URL                              | Description                                |
| ------ | -------------------------------- | ------------------------------------------ |
| POST   | `/api/movies`                    | Create a movie                             |
| GET    | `/api/movies/{id}`               | Get one movie                              |
| GET    | `/api/movies`                    | List movies (paginated + sorted)           |
| PUT    | `/api/movies/{id}`               | Update a movie                             |
| DELETE | `/api/movies/{id}`               | Delete a movie                             |
| GET    | `/api/movies/top-rated`          | Top-rated movies (JPQL + pagination)       |
| GET    | `/api/movies/released-after/{y}` | Movies after a given year (native query)   |

### Genres

| Method | URL                 | Description       |
| ------ | ------------------- | ----------------- |
| POST   | `/api/genres`       | Create a genre    |
| GET    | `/api/genres`       | List all genres   |
| GET    | `/api/genres/{id}`  | Get one genre     |
| DELETE | `/api/genres/{id}`  | Delete a genre    |

### Reviews

| Method | URL                                       | Description                       |
| ------ | ----------------------------------------- | --------------------------------- |
| POST   | `/api/movies/{movieId}/reviews`           | Add review for a movie            |
| GET    | `/api/movies/{movieId}/reviews`           | List reviews (paginated + sorted) |
| DELETE | `/api/reviews/{id}`                       | Delete a review                   |

---

## 6. Sample requests and responses

### Create movie

`POST /api/movies`

```json
{
  "title": "Inception",
  "description": "Sci-fi thriller about dream-sharing.",
  "releaseYear": 2010,
  "durationMinutes": 148,
  "rating": 9,
  "language": "English",
  "genreIds": [1, 2]
}
```

**201 Created**

```json
{
  "id": 4,
  "title": "Inception",
  "description": "Sci-fi thriller about dream-sharing.",
  "releaseYear": 2010,
  "durationMinutes": 148,
  "rating": 9,
  "language": "English",
  "createdAt": "2026-05-09T10:15:30",
  "genres": [
    { "id": 1, "name": "Sci-Fi" },
    { "id": 2, "name": "Thriller" }
  ],
  "reviews": []
}
```

### Get all movies (paginated)

`GET /api/movies?page=0&size=5&sortBy=title&direction=asc`

```json
{
  "content": [
    {
      "id": 2,
      "title": "The Dark Knight",
      "rating": 10,
      "releaseYear": 2008,
      "genres": [{ "id": 4, "name": "Action" }, { "id": 3, "name": "Drama" }],
      "reviews": [{ "id": 3, "reviewerName": "Carol", "score": 10, "movieId": 2 }]
    }
  ],
  "page": 0,
  "size": 5,
  "totalElements": 3,
  "totalPages": 1,
  "last": true
}
```

### Top-rated movies (JPQL)

`GET /api/movies/top-rated?minRating=9&page=0&size=3`

### Movies released after a year (native query)

`GET /api/movies/released-after/2009`

### Update movie

`PUT /api/movies/1`

```json
{
  "title": "Inception (Director's Cut)",
  "description": "Updated description",
  "releaseYear": 2010,
  "durationMinutes": 160,
  "rating": 10,
  "language": "English",
  "genreIds": [1]
}
```

### Delete movie

`DELETE /api/movies/1` → `204 No Content`

### Add review

`POST /api/movies/1/reviews`

```json
{
  "reviewerName": "Dileep",
  "comment": "One of my favorites.",
  "score": 10
}
```

### Validation error response

`POST /api/movies` with `"title": ""` and `"rating": 99`:

```json
{
  "timestamp": "2026-05-09T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/movies",
  "validationErrors": {
    "title": "Title cannot be blank",
    "rating": "Rating must be at most 10"
  }
}
```

### Not-found response

`GET /api/movies/9999`:

```json
{
  "timestamp": "2026-05-09T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Movie not found with id: 9999",
  "path": "/api/movies/9999"
}
```

---

## 7. Custom queries

`MovieRepository` shows three flavours:

```java
// Derived query
Page<Movie> findByLanguageIgnoreCase(String language, Pageable pageable);

// JPQL
@Query("""
        SELECT m FROM Movie m
        WHERE m.rating >= :minRating
        ORDER BY m.rating DESC
        """)
Page<Movie> findByMinimumRating(@Param("minRating") int minRating, Pageable pageable);

// Native SQL
@Query(value = "SELECT * FROM movies WHERE release_year > :year ORDER BY release_year DESC",
        nativeQuery = true)
List<Movie> findReleasedAfter(@Param("year") int year);
```

---

## 8. Exception handling flow

1. A controller method receives an invalid payload or asks for a missing resource.
2. The service throws `BadRequestException` or `ResourceNotFoundException`,
   or Spring throws `MethodArgumentNotValidException` for `@Valid` failures.
3. `GlobalExceptionHandler` (annotated with `@RestControllerAdvice`) maps each
   exception to a JSON `ApiErrorResponse` with the right HTTP status.

---

## 9. Project flow (request → response)

A typical `POST /api/movies` request travels through these layers:

1. **`MovieController.create`** receives the JSON body, Spring runs `@Valid`
   on `CreateMovieRequest`. If any rule fails → `400` (handled globally).
2. **`MovieServiceImpl.create`**
   * Checks for duplicate title (`existsByTitleIgnoreCase`).
   * Resolves `genreIds` to managed `Genre` entities, throwing
     `BadRequestException` if any id is invalid.
   * Uses `MovieMapper` to convert the request DTO to a `Movie` entity.
   * Saves through `MovieRepository.save`.
3. **`MovieRepository`** (Spring Data JPA) persists the entity and
   generates the id.
4. **`MovieMapper.toResponse`** converts the saved entity back to a
   `MovieResponse` (entities never leave the service layer).
5. **`MovieController`** wraps the DTO in a `ResponseEntity` with the
   `Location` header and returns `201 Created`.

The same shape applies to every endpoint — the controller stays thin,
business logic lives in the service, persistence concerns live in the
repository, and DTO conversion lives in mappers.

---

## 10. Running tests

```bash
mvn test
```

Test coverage:

* `MovieServiceImplTest` — success and error paths for create/get/delete,
  including duplicate-title validation and invalid genre ids.
* `ReviewServiceImplTest` — review creation success and missing-movie failure.
* `MovieDashboardApplicationTests` — Spring context smoke test.

All service tests use Mockito to mock `MovieRepository` / `GenreRepository`
so they run in-memory without a database.

---

## 11. Why this structure?

* **Interface + impl for services** keeps the controllers depending on an
  abstraction, which makes them easy to unit-test and swap.
* **Constructor injection** (Lombok `@RequiredArgsConstructor`) over field
  injection means the dependencies are explicit, immutable and trivially
  mockable in tests.
* **Mappers as Spring beans** keep DTO conversion out of services and
  controllers, and they remain unit-testable on their own.
* **`PageResponse` wrapper** gives clients a stable, framework-agnostic
  pagination payload instead of leaking Spring's internal `Page` shape.
