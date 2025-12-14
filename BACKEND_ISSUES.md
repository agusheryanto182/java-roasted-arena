# Roasted Arena - Development Issues

## Overview

Dokumen ini berisi daftar issue/task yang perlu dikerjakan untuk mengimplementasikan Roasted Arena API sesuai dengan spesifikasi di `API_DOCUMENTATION.md`.

---

## Setup & Infrastructure Issues

### Issue #1: Database Configuration & Setup

**Label:** `setup`, `database`, `high-priority`  
**Assignee:** Backend Lead

**Deskripsi:**
Setup dan konfigurasi database MySQL untuk project Roasted Arena.

**Tasks:**

- [ ] Install MySQL server (jika belum ada)
- [ ] Create database dengan nama `roasted_arena_db`
- [ ] Configure `application.yaml` dengan database credentials:
  - URL: `jdbc:mysql://localhost:3306/roasted_arena_db`
  - Username dan password
  - Hibernate DDL auto: `update` untuk development
- [ ] Configure JPA properties:
  - Show SQL: `true` untuk debugging
  - Format SQL: `true` untuk readability
  - Dialect: `org.hibernate.dialect.MySQLDialect`
- [ ] Test koneksi database dengan menjalankan aplikasi
- [ ] Verifikasi bahwa tabel `creations` dan `feedbacks` ter-generate otomatis

**Acceptance Criteria:**

- Aplikasi bisa connect ke database tanpa error
- Tabel `creations` dan `feedbacks` ter-create dengan schema yang benar
- Foreign key constraint dari `feedbacks` ke `creations` ter-setup dengan benar

**Dependencies:** None

**Estimated Time:** 1-2 hours

---

### Issue #2: CORS Configuration

**Label:** `setup`, `security`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Configure CORS untuk mengizinkan request dari frontend application.

**Tasks:**

- [ ] Create `CorsConfig` class di package `server.roasted_arena.configs`
- [ ] Configure allowed origins (development: `http://localhost:3000`, `http://localhost:8081`)
- [ ] Configure allowed methods: GET, POST, PUT, DELETE, OPTIONS
- [ ] Configure allowed headers: Content-Type, Authorization
- [ ] Configure exposed headers jika diperlukan
- [ ] Enable credentials jika menggunakan cookies/session
- [ ] Test CORS dengan melakukan request dari frontend atau Postman

**Acceptance Criteria:**

- Frontend bisa melakukan request ke backend tanpa CORS error
- Preflight requests (OPTIONS) handled dengan benar
- Response headers include proper CORS headers

**Dependencies:** None

**Estimated Time:** 1 hour

---

### Issue #3: Global Exception Handler

**Label:** `error-handling`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement global exception handler untuk menangani semua error dengan format response yang konsisten.

**Tasks:**

- [ ] Create `GlobalExceptionHandler` class dengan `@ControllerAdvice`
- [ ] Create `ErrorResponse` DTO untuk standard error format:
  ```java
  {
    "timestamp": LocalDateTime,
    "status": int,
    "error": String,
    "message": String,
    "errors": List<FieldError>
  }
  ```
- [ ] Handle `ResourceNotFoundException` → 404
- [ ] Handle `MethodArgumentNotValidException` → 400 (validation errors)
- [ ] Handle `IllegalArgumentException` → 400
- [ ] Handle `DataIntegrityViolationException` → 409
- [ ] Handle generic `Exception` → 500
- [ ] Add logging untuk semua exceptions
- [ ] Create custom exceptions:
  - `CreationNotFoundException`
  - `FeedbackNotFoundException`
  - `InvalidFeedbackTypeException`

**Acceptance Criteria:**

- Semua error return JSON response dengan format yang konsisten
- Validation errors menampilkan field dan message yang jelas
- HTTP status codes sesuai dengan tipe error
- Error messages informatif tapi tidak expose sensitive info

**Dependencies:** None

**Estimated Time:** 3-4 hours

---

## Creations API Issues

### Issue #4: Creation Repository & Basic CRUD

**Label:** `feature`, `creations`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement repository layer untuk Creation entity dengan custom query methods.

**Tasks:**

- [ ] Create `CreationRepository` interface extend `JpaRepository<Creation, Integer>`
- [ ] Add custom query methods:
  - `List<Creation> findAllByOrderByCreatedAtDesc()`
  - `List<Creation> findByOwnerNameContainingIgnoreCase(String ownerName)`
  - `List<Creation> findByTitleContainingIgnoreCase(String title)`
  - `Optional<Creation> findByIdWithFeedbacks(Integer id)` - dengan JOIN FETCH
- [ ] Write unit tests untuk repository dengan `@DataJpaTest`
- [ ] Test semua custom query methods
- [ ] Verify cascade operations (delete creation → delete feedbacks)

**Acceptance Criteria:**

- Repository interface ter-create dengan benar
- Custom queries berfungsi sesuai ekspektasi
- Unit tests pass dengan coverage > 80%
- N+1 query problem tidak terjadi pada `findByIdWithFeedbacks`

**Dependencies:** Issue #1 (Database Setup)

**Estimated Time:** 2-3 hours

---

### Issue #5: Creation DTOs

**Label:** `dto`, `creations`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Create Data Transfer Objects (DTOs) untuk Creation API endpoints.

**Tasks:**

- [ ] Create `CreateCreationRequest` DTO:
  - Fields: ownerName, title, description, cover, link
  - Add validation annotations:
    - `@NotBlank` untuk required fields
    - `@Size(max=50)` untuk ownerName
    - `@Size(max=255)` untuk title
    - `@URL` untuk cover dan link (optional)
- [ ] Create `UpdateCreationRequest` DTO (same as Create)
- [ ] Create `CreationResponse` DTO:
  - Fields: id, ownerName, title, description, cover, link, createdAt, feedbackCount
  - Add method `fromEntity(Creation creation)`
- [ ] Create `CreationDetailResponse` DTO:
  - Extends CreationResponse
  - Additional fields: feedbacks, roastingCount, tostingCount, averageRoastingLevel, averageTostingLevel
- [ ] Create `CreationPageResponse` DTO untuk pagination:
  - Fields: content, page, size, totalElements, totalPages
- [ ] Add Lombok annotations (`@Data`, `@Builder`, etc.)

**Acceptance Criteria:**

- Semua DTOs ter-create dengan proper validation
- DTOs tidak expose internal entity structure
- Conversion methods (toEntity/fromEntity) bekerja dengan benar
- Validation annotations comprehensive

**Dependencies:** None

**Estimated Time:** 2-3 hours

---

### Issue #6: Creation Service Layer

**Label:** `feature`, `creations`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement business logic layer untuk Creation operations.

**Tasks:**

- [ ] Create `CreationService` interface dengan method signatures
- [ ] Create `CreationServiceImpl` class dengan `@Service`
- [ ] Implement `createCreation(CreateCreationRequest request)`:
  - Validate input
  - Convert DTO to entity
  - Save to database
  - Return CreationResponse
- [ ] Implement `getAllCreations(Pageable pageable)`:
  - Fetch dengan pagination dan sorting
  - Calculate feedbackCount untuk setiap creation
  - Return CreationPageResponse
- [ ] Implement `getCreationById(Integer id)`:
  - Fetch creation dengan feedbacks (JOIN FETCH)
  - Calculate statistics (roasting/tosting counts & averages)
  - Throw CreationNotFoundException jika tidak ada
  - Return CreationDetailResponse
- [ ] Implement `updateCreation(Integer id, UpdateCreationRequest request)`:
  - Find creation by id
  - Update fields
  - Save changes
  - Return updated CreationResponse
- [ ] Implement `deleteCreation(Integer id)`:
  - Find creation by id
  - Delete (cascade akan delete feedbacks)
- [ ] Add `@Transactional` annotations where needed
- [ ] Write unit tests dengan Mockito

**Acceptance Criteria:**

- Semua business logic methods implemented
- Proper exception handling (throw custom exceptions)
- Transactions handled correctly
- Unit tests pass dengan coverage > 80%
- Statistics calculation accurate

**Dependencies:** Issue #4 (Repository), Issue #5 (DTOs)

**Estimated Time:** 5-6 hours

---

### Issue #7: Creation REST Controller

**Label:** `feature`, `creations`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement REST API endpoints untuk Creation operations.

**Tasks:**

- [ ] Create `CreationController` class dengan `@RestController` dan `@RequestMapping("/api/creations")`
- [ ] Implement `POST /creations`:
  - Accept `@Valid @RequestBody CreateCreationRequest`
  - Call service.createCreation()
  - Return `ResponseEntity<CreationResponse>` dengan status 201
- [ ] Implement `GET /creations`:
  - Accept pagination params (`@RequestParam page, size, sort, direction`)
  - Create Pageable object dengan Sort
  - Call service.getAllCreations()
  - Return `ResponseEntity<CreationPageResponse>` dengan status 200
- [ ] Implement `GET /creations/{id}`:
  - Accept `@PathVariable Integer id`
  - Call service.getCreationById()
  - Return `ResponseEntity<CreationDetailResponse>` dengan status 200
- [ ] Implement `PUT /creations/{id}`:
  - Accept `@PathVariable Integer id` dan `@Valid @RequestBody UpdateCreationRequest`
  - Call service.updateCreation()
  - Return `ResponseEntity<CreationResponse>` dengan status 200
- [ ] Implement `DELETE /creations/{id}`:
  - Accept `@PathVariable Integer id`
  - Call service.deleteCreation()
  - Return `ResponseEntity<Void>` dengan status 204
- [ ] Add Swagger/OpenAPI annotations untuk documentation
- [ ] Write integration tests dengan `@SpringBootTest` dan MockMvc

**Acceptance Criteria:**

- Semua endpoints accessible dan return correct response
- HTTP status codes sesuai spesifikasi
- Validation errors handled oleh GlobalExceptionHandler
- Integration tests pass
- API documented dengan Swagger

**Dependencies:** Issue #6 (Service Layer)

**Estimated Time:** 4-5 hours

---

## Feedbacks API Issues

### Issue #8: Feedback Repository & Queries

**Label:** `feature`, `feedbacks`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement repository layer untuk Feedback entity dengan custom query methods.

**Tasks:**

- [ ] Create `FeedbackRepository` interface extend `JpaRepository<Feedback, Integer>`
- [ ] Add custom query methods:
  - `List<Feedback> findByCreationId(Integer creationId)`
  - `List<Feedback> findByCreationIdAndType(Integer creationId, FeedbackType type)`
  - `List<Feedback> findByCreationIdOrderByCreatedAtDesc(Integer creationId)`
  - `List<Feedback> findByCreationIdAndTypeOrderByCreatedAtDesc(Integer creationId, FeedbackType type)`
  - `Long countByCreationId(Integer creationId)`
  - `Long countByCreationIdAndType(Integer creationId, FeedbackType type)`
  - `@Query` untuk average feel level by type:
    ```java
    @Query("SELECT AVG(f.feelLevel) FROM Feedback f WHERE f.creation.id = :creationId AND f.type = :type")
    Double getAverageFeelLevelByCreationAndType(@Param("creationId") Integer creationId, @Param("type") FeedbackType type);
    ```
- [ ] Write unit tests dengan `@DataJpaTest`
- [ ] Test filtering by type
- [ ] Test sorting options

**Acceptance Criteria:**

- Repository dengan custom queries berfungsi
- Statistics queries (count, average) return hasil yang akurat
- Unit tests pass dengan coverage > 80%

**Dependencies:** Issue #1 (Database Setup)

**Estimated Time:** 2-3 hours

---

### Issue #9: Feedback DTOs

**Label:** `dto`, `feedbacks`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Create Data Transfer Objects untuk Feedback API endpoints.

**Tasks:**

- [ ] Create `CreateFeedbackRequest` DTO:
  - Fields: type, feelLevel, content, authorName
  - Validation annotations:
    - `@NotNull` untuk type dan feelLevel
    - `@NotBlank` untuk content dan authorName
    - `@Size(max=50)` untuk authorName
    - `@Min(1) @Max(5)` untuk feelLevel
    - Custom validator untuk type (ROASTING/TOSTING only)
- [ ] Create `FeedbackResponse` DTO:
  - Fields: id, type, feelLevel, content, authorName, createdAt
  - Method `fromEntity(Feedback feedback)`
- [ ] Create `FeedbackDetailResponse` DTO:
  - Extends FeedbackResponse
  - Additional fields: creationId, ipAddress, clientToken
- [ ] Create custom validator `@ValidFeedbackType` annotation
- [ ] Add Lombok annotations

**Acceptance Criteria:**

- DTOs dengan proper validation
- Custom validator untuk FeedbackType berfungsi
- Conversion methods work correctly
- Sensitive data (IP, token) hanya di FeedbackDetailResponse

**Dependencies:** None

**Estimated Time:** 2 hours

---

### Issue #10: IP Address & Client Token Utilities

**Label:** `utility`, `feedbacks`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Create utility classes untuk capture IP address dan generate client token.

**Tasks:**

- [ ] Create `IpAddressUtil` class di package `server.roasted_arena.utils`:
  - Method `getClientIpAddress(HttpServletRequest request)`:
    - Check `X-Forwarded-For` header
    - Check `X-Real-IP` header
    - Fallback ke `request.getRemoteAddr()`
    - Handle multiple IPs dalam X-Forwarded-For (ambil yang pertama)
    - Return IP address as String
- [ ] Create `TokenUtil` class:
  - Method `generateClientToken()`:
    - Generate random UUID
    - Optional: combine dengan timestamp untuk uniqueness
    - Return token as String (max 50 chars)
  - Method `generateClientToken(String ipAddress, String userAgent)`:
    - Generate deterministic token berdasarkan IP dan User-Agent
    - Use hashing (MD5 or SHA-256)
    - Return consistent token untuk same IP+UA combination
- [ ] Add unit tests untuk edge cases:
  - Missing headers
  - Multiple IPs dalam X-Forwarded-For
  - IPv4 vs IPv6
  - Token uniqueness

**Acceptance Criteria:**

- IP address ter-capture dengan benar dari berbagai scenarios
- Client token unique dan consistent
- Unit tests cover edge cases
- Utilities thread-safe

**Dependencies:** None

**Estimated Time:** 2-3 hours

---

### Issue #11: Feedback Service Layer

**Label:** `feature`, `feedbacks`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement business logic untuk Feedback operations.

**Tasks:**

- [ ] Create `FeedbackService` interface
- [ ] Create `FeedbackServiceImpl` dengan `@Service`
- [ ] Implement `createFeedback(Integer creationId, CreateFeedbackRequest request, HttpServletRequest httpRequest)`:
  - Validate creation exists (call CreationRepository)
  - Capture IP address dari HttpServletRequest
  - Generate client token
  - Convert DTO to entity
  - Set creation reference
  - Save to database
  - Return FeedbackResponse
- [ ] Implement `getFeedbacksByCreation(Integer creationId, FeedbackType type, Sort sort)`:
  - Validate creation exists
  - Fetch feedbacks dengan optional type filter
  - Apply sorting
  - Return List<FeedbackResponse>
- [ ] Implement `getFeedbackById(Integer id)`:
  - Find feedback
  - Throw FeedbackNotFoundException jika tidak ada
  - Return FeedbackDetailResponse
- [ ] Implement `updateFeedback(Integer id, CreateFeedbackRequest request)`:
  - Find feedback
  - Update fields (kecuali IP dan token)
  - Save
  - Return FeedbackResponse
- [ ] Implement `deleteFeedback(Integer id)`:
  - Find and delete feedback
- [ ] Add rate limiting logic (optional):
  - Check berapa banyak feedback dari IP yang sama dalam periode tertentu
  - Throw exception jika exceed limit
- [ ] Write unit tests dengan Mockito

**Acceptance Criteria:**

- Business logic implemented correctly
- IP and token captured automatically
- Proper validation dan exception handling
- Rate limiting prevents spam (if implemented)
- Unit tests pass dengan coverage > 80%

**Dependencies:** Issue #8 (Repository), Issue #9 (DTOs), Issue #10 (Utilities)

**Estimated Time:** 5-6 hours

---

### Issue #12: Feedback REST Controller

**Label:** `feature`, `feedbacks`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement REST API endpoints untuk Feedback operations.

**Tasks:**

- [ ] Create `FeedbackController` dengan `@RestController`
- [ ] Implement `POST /creations/{creationId}/feedbacks`:
  - Accept `@PathVariable Integer creationId`
  - Accept `@Valid @RequestBody CreateFeedbackRequest`
  - Inject `HttpServletRequest` untuk IP capture
  - Call service.createFeedback()
  - Return `ResponseEntity<FeedbackResponse>` dengan status 201
- [ ] Implement `GET /creations/{creationId}/feedbacks`:
  - Accept `@PathVariable Integer creationId`
  - Accept `@RequestParam(required=false) FeedbackType type`
  - Accept sorting params (sort, direction)
  - Create Sort object
  - Call service.getFeedbacksByCreation()
  - Return `ResponseEntity<List<FeedbackResponse>>` dengan status 200
- [ ] Implement `GET /feedbacks/{id}`:
  - Accept `@PathVariable Integer id`
  - Call service.getFeedbackById()
  - Return `ResponseEntity<FeedbackDetailResponse>` dengan status 200
- [ ] Implement `PUT /feedbacks/{id}`:
  - Accept path variable dan request body
  - Call service.updateFeedback()
  - Return updated response dengan status 200
- [ ] Implement `DELETE /feedbacks/{id}`:
  - Accept `@PathVariable Integer id`
  - Call service.deleteFeedback()
  - Return `ResponseEntity<Void>` dengan status 204
- [ ] Add Swagger annotations
- [ ] Write integration tests dengan MockMvc

**Acceptance Criteria:**

- All endpoints functional dan tested
- IP address captured correctly dari request
- Integration tests pass
- Swagger documentation complete

**Dependencies:** Issue #11 (Service Layer)

**Estimated Time:** 4-5 hours

---

## Statistics & Analytics Issues

### Issue #13: Statistics Service & DTOs

**Label:** `feature`, `statistics`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement service untuk calculate dan provide statistics data.

**Tasks:**

- [ ] Create `CreationStatisticsResponse` DTO:
  - Fields: creationId, totalFeedbacks, roastingCount, tostingCount, averageRoastingLevel, averageTostingLevel
- [ ] Create `StatisticsService` class dengan `@Service`
- [ ] Implement `getCreationStatistics(Integer creationId)`:
  - Validate creation exists
  - Count total feedbacks
  - Count roasting feedbacks
  - Count tosting feedbacks
  - Calculate average roasting level (dari feelLevel)
  - Calculate average tosting level
  - Return CreationStatisticsResponse
- [ ] Optimize dengan single query jika possible (avoid N+1)
- [ ] Add caching dengan `@Cacheable` untuk improve performance
- [ ] Write unit tests

**Acceptance Criteria:**

- Statistics calculation accurate
- Performance optimized (minimal queries)
- Caching implemented
- Unit tests pass

**Dependencies:** Issue #8 (Feedback Repository)

**Estimated Time:** 3-4 hours

---

### Issue #14: Statistics REST Endpoint

**Label:** `feature`, `statistics`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Expose statistics data melalui REST endpoint.

**Tasks:**

- [ ] Add endpoint ke `CreationController`:
  - `GET /creations/{id}/statistics`
  - Call StatisticsService.getCreationStatistics()
  - Return `ResponseEntity<CreationStatisticsResponse>` dengan status 200
- [ ] Add Swagger documentation
- [ ] Write integration test
- [ ] Test caching behavior

**Acceptance Criteria:**

- Endpoint returns accurate statistics
- Response format sesuai dokumentasi
- Caching berfungsi (verify dengan logs)
- Integration test pass

**Dependencies:** Issue #13 (Statistics Service)

**Estimated Time:** 1-2 hours

---

## Testing & Quality Assurance Issues

### Issue #15: Integration Testing Suite

**Label:** `testing`, `high-priority`  
**Assignee:** QA / Backend Developer

**Deskripsi:**
Create comprehensive integration tests untuk semua API endpoints.

**Tasks:**

- [ ] Setup test configuration dengan H2 in-memory database
- [ ] Create `CreationControllerIntegrationTest`:
  - Test create creation (valid & invalid data)
  - Test get all creations dengan pagination
  - Test get creation by ID (exists & not found)
  - Test update creation
  - Test delete creation
- [ ] Create `FeedbackControllerIntegrationTest`:
  - Test create feedback untuk creation
  - Test get feedbacks dengan filtering
  - Test get feedback by ID
  - Test update dan delete feedback
- [ ] Create `StatisticsIntegrationTest`:
  - Test statistics calculation
  - Test dengan various data scenarios
- [ ] Test error scenarios:
  - Validation errors
  - Resource not found
  - Invalid foreign keys
- [ ] Test cascade operations (delete creation → feedbacks deleted)
- [ ] Achieve test coverage > 80%

**Acceptance Criteria:**

- All endpoints covered dengan integration tests
- Tests isolated (tidak depend on order)
- Tests pass consistently
- Coverage > 80%

**Dependencies:** All feature issues completed

**Estimated Time:** 6-8 hours

---

### Issue #16: API Documentation with Swagger/OpenAPI

**Label:** `documentation`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Generate interactive API documentation menggunakan Swagger UI.

**Tasks:**

- [ ] Add SpringDoc OpenAPI dependency ke `pom.xml`:
  ```xml
  <dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
  </dependency>
  ```
- [ ] Configure Swagger di `application.yaml`:
  - API title: "Roasted Arena API"
  - Description: from API_DOCUMENTATION.md
  - Version: "1.0"
  - Contact info
- [ ] Add OpenAPI annotations ke controllers:
  - `@Tag` untuk grouping endpoints
  - `@Operation` untuk describe endpoints
  - `@ApiResponse` untuk response codes
  - `@Parameter` untuk describe parameters
- [ ] Add schema annotations ke DTOs:
  - `@Schema` untuk describe fields
  - Examples untuk request/response
- [ ] Customize Swagger UI theme (optional)
- [ ] Test Swagger UI di `http://localhost:8080/swagger-ui.html`
- [ ] Export OpenAPI JSON/YAML spec

**Acceptance Criteria:**

- Swagger UI accessible dan functional
- All endpoints documented dengan descriptions
- Request/response schemas visible
- Try-it-out feature works
- OpenAPI spec exportable

**Dependencies:** All controller issues

**Estimated Time:** 3-4 hours

---

### Issue #17: Postman Collection

**Label:** `documentation`, `testing`, `medium-priority`  
**Assignee:** Backend Developer / QA

**Deskripsi:**
Create Postman collection untuk manual testing dan team collaboration.

**Tasks:**

- [ ] Create Postman workspace untuk "Roasted Arena"
- [ ] Create collection dengan folders:
  - Creations API
  - Feedbacks API
  - Statistics API
- [ ] Add all endpoints dengan:
  - Correct HTTP methods
  - URL dengan variables ({{baseUrl}}, {{creationId}})
  - Request body examples
  - Pre-request scripts (jika perlu)
  - Tests scripts untuk verify responses
- [ ] Create environment untuk:
  - Development (localhost:8080)
  - Staging (if applicable)
- [ ] Add collection variables (baseUrl)
- [ ] Document each request dengan descriptions
- [ ] Add example responses (success & error)
- [ ] Export collection as JSON
- [ ] Save ke repository di `/postman/Roasted_Arena.postman_collection.json`
- [ ] Create README di folder postman untuk setup instructions

**Acceptance Criteria:**

- Collection includes all endpoints
- Requests executable dengan proper environment
- Test scripts verify response structure
- Collection exportable dan shareable
- Documentation clear

**Dependencies:** All API endpoints implemented

**Estimated Time:** 3-4 hours

---

## Performance & Optimization Issues

### Issue #18: Database Indexing

**Label:** `optimization`, `database`, `medium-priority`  
**Assignee:** Backend Lead

**Deskripsi:**
Add database indexes untuk improve query performance.

**Tasks:**

- [ ] Analyze query patterns dari repositories
- [ ] Add indexes ke `Creation` entity:
  - Index pada `created_at` (untuk sorting)
  - Index pada `owner_name` (untuk searching)
  - Index pada `title` (untuk searching)
- [ ] Add indexes ke `Feedback` entity:
  - Index pada `creation_id` (foreign key, biasanya auto-indexed)
  - Composite index pada `(creation_id, type)` (untuk filtering)
  - Index pada `created_at` (untuk sorting)
  - Index pada `ip_address` (untuk rate limiting queries)
- [ ] Use JPA annotations:
  ```java
  @Table(name = "creations", indexes = {
    @Index(name = "idx_created_at", columnList = "created_at"),
    @Index(name = "idx_owner_name", columnList = "owner_name")
  })
  ```
- [ ] Test query performance before/after indexes
- [ ] Document index strategy

**Acceptance Criteria:**

- Indexes created properly di database
- Query performance improved (measure with EXPLAIN)
- No negative impact pada write operations
- Index strategy documented

**Dependencies:** Issue #1 (Database Setup)

**Estimated Time:** 2-3 hours

---

### Issue #19: N+1 Query Problem Prevention

**Label:** `optimization`, `performance`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Identify dan fix N+1 query problems dalam application.

**Tasks:**

- [ ] Enable Hibernate SQL logging
- [ ] Enable query statistics
- [ ] Analyze logs untuk identify N+1 problems
- [ ] Fix `getCreationById` dengan feedbacks:
  - Use `@EntityGraph` atau JOIN FETCH
  - Ensure single query loads creation + feedbacks
- [ ] Fix `getAllCreations` jika calculate feedbackCount:
  - Use batch fetching atau single query dengan JOIN
  - Consider DTO projection query
- [ ] Add `@BatchSize` annotation where appropriate
- [ ] Test dengan varying data sizes (10, 100, 1000 records)
- [ ] Document optimization strategies

**Acceptance Criteria:**

- No N+1 queries detected dalam common operations
- Query count optimized (measured)
- Performance acceptable dengan large datasets
- Documentation available

**Dependencies:** All service implementations

**Estimated Time:** 3-4 hours

---

### Issue #20: Response Caching Strategy

**Label:** `optimization`, `caching`, `low-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement caching untuk frequently accessed data.

**Tasks:**

- [ ] Add Spring Cache dependency (already included dalam spring-boot-starter)
- [ ] Enable caching dengan `@EnableCaching`
- [ ] Configure cache manager (in-memory for now):
  - Use Caffeine cache
  - Configure TTL (Time To Live)
  - Configure max size
- [ ] Add `@Cacheable` annotations:
  - `getCreationById` - cache key: creation ID
  - `getCreationStatistics` - cache key: creation ID
- [ ] Add `@CacheEvict` annotations:
  - `updateCreation` - evict by ID
  - `deleteCreation` - evict by ID
  - `createFeedback` - evict statistics cache untuk creation tersebut
- [ ] Test cache behavior:
  - Verify cache hit/miss
  - Verify eviction works
- [ ] Document caching strategy

**Acceptance Criteria:**

- Caching reduces database queries untuk repeated requests
- Cache invalidation works correctly
- Cache configuration appropriate
- Performance improvement measurable

**Dependencies:** All service implementations

**Estimated Time:** 2-3 hours

---

## Security & Validation Issues

### Issue #21: Input Sanitization

**Label:** `security`, `validation`, `high-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement input sanitization untuk prevent XSS dan injection attacks.

**Tasks:**

- [ ] Add OWASP Java HTML Sanitizer dependency:
  ```xml
  <dependency>
    <groupId>com.googlecode.owasp-java-html-sanitizer</groupId>
    <artifactId>owasp-java-html-sanitizer</artifactId>
    <version>20220608.1</version>
  </dependency>
  ```
- [ ] Create `SanitizationUtil` class:
  - Method `sanitizeHtml(String input)`: remove dangerous HTML tags
  - Method `sanitizeString(String input)`: trim, remove control characters
- [ ] Apply sanitization di service layer:
  - Creation: title, description, ownerName
  - Feedback: content, authorName
- [ ] Add validation untuk URL fields:
  - Validate format
  - Check against malicious patterns
- [ ] Add max length validation untuk TEXT fields
- [ ] Test dengan malicious inputs:
  - `<script>alert('XSS')</script>`
  - SQL injection attempts
  - Very long strings

**Acceptance Criteria:**

- Dangerous inputs sanitized before saving
- XSS attacks prevented
- Validation comprehensive
- Tests verify security

**Dependencies:** All service implementations

**Estimated Time:** 3-4 hours

---

### Issue #22: Rate Limiting Implementation

**Label:** `security`, `medium-priority`  
**Assignee:** Backend Developer

**Deskripsi:**
Implement rate limiting untuk prevent spam dan abuse.

**Tasks:**

- [ ] Add Bucket4j dependency untuk rate limiting:
  ```xml
  <dependency>
    <groupId>com.github.vladimir-bukhtoyarov</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>8.1.0</version>
  </dependency>
  ```
- [ ] Create `RateLimitingService`:
  - Track requests per IP address
  - Configure limits:
    - Creation: max 10 per hour per IP
    - Feedback: max 20 per hour per IP
  - Use token bucket algorithm
- [ ] Create `@RateLimited` annotation
- [ ] Create AOP aspect untuk intercept annotated methods
- [ ] Add to controllers:
  - `@RateLimited` pada create endpoints
- [ ] Return HTTP 429 (Too Many Requests) when limit exceeded
- [ ] Add Retry-After header in response
- [ ] Test rate limiting behavior

**Acceptance Criteria:**

- Rate limiting functional per IP address
- Appropriate limits configured
- Clear error message when rate limited
- Tests verify rate limiting works

**Dependencies:** Issue #10 (IP Address Utility)

**Estimated Time:** 4-5 hours

---

## DevOps & Deployment Issues

### Issue #23: Docker Configuration

**Label:** `devops`, `deployment`, `medium-priority`  
**Assignee:** DevOps / Backend Lead

**Deskripsi:**
Create Docker configuration untuk easy deployment.

**Tasks:**

- [ ] Create `Dockerfile` untuk Spring Boot application:
  - Use multi-stage build
  - Base image: `eclipse-temurin:17-jre-alpine`
  - Build stage: Maven build
  - Runtime stage: Run JAR
  - Expose port 8080
- [ ] Create `.dockerignore`:
  - Ignore target/, .git/, \*.md
- [ ] Create `docker-compose.yml`:
  - Service: `roasted-arena-api` (Spring Boot app)
  - Service: `mysql-db` (MySQL 8)
  - Network: shared network
  - Volumes: MySQL data persistence
  - Environment variables untuk DB connection
- [ ] Test Docker build dan run
- [ ] Document Docker commands dalam README:
  - Build: `docker build -t roasted-arena-api .`
  - Run: `docker-compose up`
  - Stop: `docker-compose down`

**Acceptance Criteria:**

- Docker image builds successfully
- Application runs dalam container
- MySQL container connected properly
- Data persists across container restarts
- Documentation clear

**Dependencies:** All features implemented

**Estimated Time:** 3-4 hours

---

### Issue #24: Environment Configuration

**Label:** `devops`, `configuration`, `medium-priority`  
**Assignee:** Backend Lead

**Deskripsi:**
Setup proper environment-specific configurations.

**Tasks:**

- [ ] Create `application-dev.yaml` untuk development:
  - H2 database atau local MySQL
  - Show SQL: true
  - Debug logging enabled
- [ ] Create `application-prod.yaml` untuk production:
  - MySQL connection dari environment variables
  - Show SQL: false
  - Error logging only
  - Security headers enabled
- [ ] Create `application-test.yaml` untuk testing:
  - H2 in-memory database
  - Fast startup configuration
- [ ] Document environment variables:
  - `DB_HOST`, `DB_PORT`, `DB_NAME`
  - `DB_USERNAME`, `DB_PASSWORD`
  - `SERVER_PORT`
  - `CORS_ALLOWED_ORIGINS`
- [ ] Create `.env.example` file
- [ ] Add `.env` ke `.gitignore`
- [ ] Document dalam README

**Acceptance Criteria:**

- Environment-specific configs work
- Sensitive data dalam environment variables
- Easy switch between environments
- Documentation complete

**Dependencies:** Issue #1 (Database Setup)

**Estimated Time:** 2-3 hours

---

### Issue #25: CI/CD Pipeline (Optional)

**Label:** `devops`, `ci-cd`, `low-priority`  
**Assignee:** DevOps

**Deskripsi:**
Setup CI/CD pipeline dengan GitHub Actions atau Jenkins.

**Tasks:**

- [ ] Create `.github/workflows/ci.yml`:
  - Trigger: push to main, pull requests
  - Steps:
    - Checkout code
    - Setup Java 17
    - Run tests dengan Maven
    - Build application
    - Generate test coverage report
- [ ] Create `.github/workflows/cd.yml`:
  - Trigger: push to main (after CI pass)
  - Steps:
    - Build Docker image
    - Push ke Docker registry
    - Deploy ke server (if applicable)
- [ ] Configure test coverage threshold (min 80%)
- [ ] Add status badges ke README
- [ ] Test pipeline dengan dummy commit

**Acceptance Criteria:**

- CI pipeline runs on every push
- Tests must pass untuk merge
- CD deploys automatically (if configured)
- Status visible dalam README

**Dependencies:** Issue #15 (Testing), Issue #23 (Docker)

**Estimated Time:** 4-6 hours

---

## Documentation Issues

### Issue #26: Code Documentation & Comments

**Label:** `documentation`, `code-quality`, `medium-priority`  
**Assignee:** All Developers

**Deskripsi:**
Add comprehensive comments dan JavaDoc ke codebase.

**Tasks:**

- [ ] Add JavaDoc comments untuk all public classes:
  - Class purpose dan responsibility
  - Author information
- [ ] Add JavaDoc untuk all public methods:
  - Method description
  - `@param` descriptions
  - `@return` description
  - `@throws` untuk exceptions
- [ ] Add inline comments untuk complex logic:
  - Business rules
  - Algorithm explanations
  - Non-obvious decisions
- [ ] Use meaningful variable names (reduce need for comments)
- [ ] Follow Google Java Style Guide
- [ ] Generate JavaDoc HTML dengan Maven:
  ```bash
  mvn javadoc:javadoc
  ```
- [ ] Review dan improve existing comments

**Acceptance Criteria:**

- All public APIs documented dengan JavaDoc
- Complex logic explained dengan comments
- JavaDoc generates without warnings
- Comments clear dan helpful

**Dependencies:** All code implementations

**Estimated Time:** 4-6 hours (distributed across team)

---

### Issue #27: README & Setup Guide

**Label:** `documentation`, `high-priority`  
**Assignee:** Backend Lead

**Deskripsi:**
Create comprehensive README untuk project setup dan usage.

**Tasks:**

- [ ] Update main `README.md` dengan sections:
  - Project overview dan features
  - Technology stack
  - Prerequisites (Java 17, MySQL, Maven)
  - Installation steps:
    - Clone repository
    - Database setup
    - Configure application.yaml
    - Run application
  - Running tests
  - API documentation links (Swagger URL)
  - Docker setup (jika ada)
  - Project structure
  - Contributing guidelines
  - License information
- [ ] Add screenshots atau GIFs (optional)
- [ ] Add troubleshooting section:
  - Common errors dan solutions
  - Database connection issues
  - Port already in use
- [ ] Link ke API_DOCUMENTATION.md
- [ ] Add badges (build status, coverage, version)

**Acceptance Criteria:**

- README comprehensive dan easy to follow
- New developer bisa setup project from scratch
- All setup steps documented
- Links working

**Dependencies:** All issues

**Estimated Time:** 3-4 hours

---

## Summary

**Total Issues:** 27  
**Estimated Total Time:** 85-105 hours (approx. 2-3 weeks dengan team of 3-4 developers)

### Priority Breakdown:

- **High Priority:** 10 issues (critical path)
- **Medium Priority:** 14 issues (important)
- **Low Priority:** 3 issues (nice to have)

### Suggested Team Assignment:

1. **Backend Lead** (Senior): Issues #1, #3, #4, #6, #18, #24, #27
2. **Backend Developer 1**: Issues #5, #7, #8, #11, #16, #21
3. **Backend Developer 2**: Issues #9, #10, #12, #13, #14, #19
4. **QA / Backend Developer**: Issues #15, #17, #22
5. **DevOps** (if available): Issues #23, #25
6. **All Team**: Issues #2, #20, #26

### Development Phases:

**Phase 1 - Foundation (Week 1):**

- Issues #1, #2, #3 (Setup & Infrastructure)
- Issues #4, #5, #6, #7 (Creations API)

**Phase 2 - Core Features (Week 2):**

- Issues #8, #9, #10, #11, #12 (Feedbacks API)
- Issues #13, #14 (Statistics)
- Issue #15 (Testing)

**Phase 3 - Polish & Deploy (Week 3):**

- Issues #16, #17, #27 (Documentation)
- Issues #18, #19, #20, #21, #22 (Optimization & Security)
- Issues #23, #24, #25 (DevOps)
- Issue #26 (Code Documentation)
