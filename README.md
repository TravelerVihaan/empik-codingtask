# Coding Task — Coupon API

REST API for creating and redeeming discount coupons.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 26 |
| Framework | Spring Boot 3.5.x |
| Persistence | Spring Data JPA · PostgreSQL 17 · Liquibase |
| HTTP client | OpenFeign |
| Resilience | Resilience4j (circuit breaker, rate limiter, retry) |
| Cache | Caffeine |
| Observability | Spring Actuator · Micrometer · Prometheus |
| API docs | SpringDoc OpenAPI / Swagger UI |

## Decyzje designowe z wyjaśnieniem:
### Warstwa kontrolerów 
* Zdecydowałem się na wersjonowanie API, które ułatwia przyszłe modyfikacje bez łamania istniejących kontraktów z klientami. 
Po wprowadzeniu nowej wersji API, klienci będą mieli czas, aby się na nią przepiąć

### Swagger 
* Generowanie dokumentacji API za pomocą Swaggera pozwala przetestowac API w praktyce oraz ułatwia zrozumienie jego działania

### Obsługa błędów API 
* Przygotowałem Exception handlery do obsługi wyjątków rzucanych w kodzie. 
Są one mapowane na ErrorResponse, które zawiera szczegóły problemu wraz z komunikatem dla użytkownika, który nie eksponuje technicznych detali błędu.

### Serwisy use-case'owe
* Logika biznesowa dla każdego z use case'ów została wydzielona do dedykowanych klas warstwy serwisowej. 
Logika ta zgodna jest z założeniem danego flow - w tym przypadku z intencją użycia danego endpointu.

### Generowanie kodu kuponu
* Kod kuponu jest generowany przy użyciu UUID. 
* Uznałem ten mechanizm za praktycznie wolny od konfliktów, gdyż jest on wykorzystywany bardzo często do generowania klucza głównego w bazach danych

### Walidacja danych 
* W wyżej wspomnianych serwisach realizowana jest walidacja danych wejściowych i reguł biznesowych, a także sprawdzana integralność danych z założeniami biznesowymi.
Służą do tego klasy walidatorów, dedykowane dla każdego checka danych. Rzucają one odpowiednie wyjątki jasno określające przyczynę błędu. 
Walidatory zostały podzielone na dwie grupy - jedna dla tworzenia kuponu, druga dla realizowania kuponu.
Walidacja jest również obecna w warstwie API na poziomie DTO, a także zapewniona przez reguły w bazie danych.
Zdecydowałem się na wielokrotną walidację, ponieważ uważam, że nie można polegać tylko na walidacji w entry-poincie jakim jest kontroler. 
Starałem się obsłużyć większość błędów i przemapować je na spodziewane wyjątki i odpowiedzi HTTP.

### Repozytoria i bare-entity service 
* Encje i repozytoria są wydzielone do osobnego pakietu a widocznosc modyfikatorów pól oraz metod repozytoriów została ograniczona w celu uniknięcia nadużyć.
Operacje na warstwie perzystencji są realizowane poprzez bare-entity service - serwis będący pośrednikiem między serwisami use-case'owymi a repozytoriami.

### Encje, struktura danych Encja 
* Encja `Coupon` zawiera pola zgodne z wymaganiami zadania, ponadto posiada indeks na kolumnie "code, ponieważ jest to często wyszukiwana kolumna przy case wykorzystania kuponu.
* Druga tabela przeznaczona do rejestrowania wykorzystań kuponu, zawiera klucz główny na parze coupon_id i user_id, 
ponieważ wydaje się to naturalnym ograniczeniem wielokrotnego wykorzystania kuponu przez tego samego użytkownika.
* Pierwotnie do rejestrowania użyć kuponu chciałem wykorzystać pole kolekcji `Set<String>` z adnotacją `@CollectionTable`, jednak zrezygnowałem z tego rozwiązania
gdyż w zadaniu nie została zdefiniowana maksymalna liczba użyć kuponu. Dodatkowo takie rozwiązanie zmniejszałoby kontrolę nad sposobem dostępu do danych w bazie.

### IP użytkownika i mapping na country code
* Do wyciągnięcia IP użytkownika wykorzystałem customowy interceptor oraz adnotację `@ClientIp`, która pozwala wstrzyknąć adres do kontrolera.
* Do mapowania adresu IP na country code stworzyłem serwis `GeoLocationService`, który korzysta z darmowego API `ip-api.com`. 
Jako klient HTTP wykorzystałem OpenFeign, ponieważ jest on dobrze zintegrowany ze Spring Bootem i pozwala na łatwe tworzenie klienta REST.
* W celu zadbania o stabilność i niezawodność komunikacji z zewnętrznym API, zastosowałem mechanizmy Resilience4j, takie jak circuit breaker i rate limiter.
Dodatkowo wykorzystałem Spring retry w kliencie Feign do ponowienia prób w przypadku błędów po stronie serwera.
* Rate limiter został skonfigurowany zgodnie z limitami darmowego API zdefiniowanymi w dokumentacji.
* Circuit breaker skonfigurowałem tak, by rejestrował błędy HTTP 5xx.
* Dodatkowo zaimplementowałem cache przy użyciu caffeine, aby minimalizować liczbe faktycznych zapytań do zewnetrznego API z tym samym adresem IP,
gdyż nie spodziewam się innego wyniku mapowania niż ten otrzymany za pierwszym razem. Pozwoli to również zminimalizować interakcje z zewnetrznym API.

### Testy
* Postawiłem na testy integracyjne, gdyż domena jest zbyt mała, by przetestować flow na poziomie unit testów. 
Wymagałoby to mockowania wielu elementów aplikacji, w efekcie takie testy byłyby mało wartościowe.
* Do postawienia bazy danych w testach wykorzystałem Testcontainers, który pozwala na uruchomienie prawdziwej instancji PostgreSQL,
a dzięki temu sprawdzenia obsługi realnych błędów i zachowań tego storage.
* W celu przetestowania kontrolera napisałem API testy sprawdzające odpowiedzi aplikacji. Nie testują one backendu, ponieważ od tego są testy integracyjne.
* W celu przetestowania serwisu `GeoLocationService` oraz zaimplementowanych tam mechanizmów Retry i Resssilence4j wykorzystałem WireMock, aby symulować
realne odpowiedzi z zewnętrznego API.

### Dodatkowe features
* Do zarządzania schematem bazy danych wykorzystałem Liquibase, który pozwala na łatwe definiowanie zmian w bazie danych.
* Dodałem spring actuator wystawiający endpointy health i metrics, które pozwalają na monitorowanie stanu aplikacji oraz zbieranie metryk do Prometheusa.
* Przygotowałem Dockerfile i docker compose, które ułatwiają lokalny setup aplikacji.
* Projekt posiada prosty pipeline CI/CD który pozwala na automatyczne budowanie i testowanie aplikacji przy każdym pushu do repozytorium.
* Aplikacja posiada dodatkowy plik yaml z konfiguracją "produkcyjną", która wyłącza logowanie zapytań sql i zamienia autogenerowanie schemy na liquibase.



---

## Running the application

### Option A — Docker Compose (recommended)

Starts both PostgreSQL and the application with a single command:

```bash
docker compose up --build
```

The API will be available at `http://localhost:8080`.

### Option B — Maven (local database required)

Ensure a PostgreSQL instance is running, then:

```bash
mvn spring-boot:run
```

Or build and run the JAR:

```bash
mvn clean package
java -jar target/codingtask-0.0.1-SNAPSHOT.jar
```

#### Environment variables

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `mydatabase` | Database name |
| `DB_USER` | `myuser` | Database user |
| `DB_PASSWORD` | `secret` | Database password |

---

## Swagger UI

Interactive API documentation is available at:

```
http://localhost:8080/swagger-ui/index.html
```

Raw OpenAPI spec (JSON):

```
http://localhost:8080/v3/api-docs
```

---

## API reference

Base path: `/api/v1/coupon`

### Create a coupon

`POST /api/v1/coupon`

Creates a new coupon with a maximum number of usages and a country restriction.

**Request body**

```json
{
  "max_usages": 10,
  "country_code": "PL"
}
```

| Field | Type | Required | Constraints |
|---|---|---|---|
| `max_usages` | integer | ✅ | Minimum: `1` |
| `country_code` | string | ✅ | Exactly 2 uppercase letters (ISO 3166-1 alpha-2), e.g. `PL` |

**Example request**

```bash
curl -X POST http://localhost:8080/api/v1/coupon \
  -H "Content-Type: application/json" \
  -d '{"max_usages": 10, "country_code": "PL"}'
```

**Success response — `200 OK`**

```json
{
  "created_at": "2026-05-29T12:00:00Z",
  "code": "ABC123XYZ",
  "country_code": "PL"
}
```

| Field | Type | Description |
|---|---|---|
| `created_at` | ISO-8601 timestamp | When the coupon was created |
| `code` | string | Generated unique coupon code |
| `country_code` | string | Country the coupon is restricted to |

---

### Redeem a coupon

`POST /api/v1/coupon/redeem`

Redeems a coupon by code. The caller's IP address is used to verify that the request originates from the coupon's country.

**Request body**

```json
{
  "code": "ABC123XYZ",
  "userId": "user-42"
}
```

| Field | Type | Required | Constraints |
|---|---|---|---|
| `code` | string | ✅ | Must not be blank |
| `userId` | string | ✅ | Must not be blank |

**Example request**

```bash
curl -X POST http://localhost:8080/api/v1/coupon/redeem \
  -H "Content-Type: application/json" \
  -d '{"code": "ABC123XYZ", "userId": "user-42"}'
```

> **Note:** The country is resolved from the caller's real IP address (or the `X-Forwarded-For` / `X-Real-IP` header when behind a proxy). The coupon will be rejected if the caller's country does not match the coupon's `country_code`.

**Success response — `200 OK`**

Empty body.

---

## Error responses

| HTTP Status | When |
|---|---|
| `400 Bad Request` | Request validation failed, coupon already fully used, or this user already redeemed the coupon |
| `403 Forbidden` | Caller's country does not match the coupon's country |
| `404 Not Found` | No coupon found for the given code |

---

## Health & metrics

| Endpoint | Description |
|---|---|
| `GET /actuator/health` | Application health status |
| `GET /actuator/prometheus` | Prometheus-compatible metrics scrape endpoint |

---

## Running tests

```bash
mvn test
```

Integration tests use **Testcontainers** and spin up a real PostgreSQL container automatically — no local database configuration needed for tests.

