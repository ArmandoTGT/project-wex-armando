
# Project WEX Armando

Spring Boot application to store USD purchases and retrieve them converted to another currency using **Treasury Reporting Rates of Exchange**.  

---

## Tech stack

- Java 17, Spring Boot 3.x (Web, Data JPA)
- H2 (in-memory) + Liquibase (DB migrations & CSV seeding)
- OpenCSV (CSV import), JUnit 5/Mockito (tests)
- Docker

> **Note:** Use JDK **17** (or 21). JDK 24 is not supported by Spring Boot 3.x.

---

## Getting started

### Prerequisites
- JDK 17
- Maven 3.9+
- (Optional) Docker

### Run locally (Maven)

```bash
mvn clean package
java -jar target/project-wex-armando-1.0.0.jar
# or
mvn spring-boot:run
```

Application URL: `http://localhost:8080`

**H2 Console**

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:wex`
- User: `sa` | Password: 123

### Run with Docker

```bash
docker compose up --build
# or
docker build -t armando/project-wex-armando:1.0.0 .
docker run --name wex-api -p 8080:8080 armando/project-wex-armando:1.0.0
```

---

## API overview (4 endpoints)

- **POST `/api/rates/import`**  
  Upload a CSV (Treasury exchange rates). Field name: `file`.  
  EndPoint made to create new rates or update old rates, the parameter file have to be like the csv from https://fiscaldata.treasury.gov/datasets/treasury-reporting-rates-exchange/treasury-reporting-rates-of-exchange.

  *( It is no longer necessary because the migrations load all the rates that are in the link that was passed. )*

- **GET `/api/rates`** (query: `description`)  
  Search currency descriptions (e.g., `Brazil-Real`, `Euro Zone-Euro`). Useful to find the exact description before converting.

- **POST `/api/purchases`**  
  Create a purchase in USD. Body: `description` (≤ 50 chars), `transactionDate` (ISO date), `amountUsd` (positive, 2 decimals). Returns the generated `id`.

- **GET `/api/purchases/{id}/convert`** (query: `currency`)  
  Retrieve a stored purchase converted to the target currency description using the rate **≤ purchase date** and within the last **6 months**.  
  Response includes: purchase data, `exchangeRate` used, and `convertedAmount` (2 decimals). If no eligible rate exists, an error is returned.

**Postman collection**  
A ready-to-use collection is available at the project root: **`Project WEX Armando API.postman_collection`**.  
Set `{{baseUrl}} = http://localhost:8080`.

---

## Database & migrations

To facilitate the loading of initial rates, I created migrations to populate the database.

- Liquibase changelog: `src/main/resources/db/changelog/db.changelog-master.yaml`
- CSV seed: `src/main/resources/seed/initial-rates.csv` 

---

## Author

Armando Salvador
