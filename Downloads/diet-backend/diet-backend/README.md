# Diet Platform Backend (Spring Boot 3, Java 17, PostgreSQL)

## 1. Create the database
```sql
CREATE DATABASE diet_db;
```

## 2. Edit src/main/resources/application.properties
Set `spring.datasource.password` to your Postgres password.
Tables are created automatically on first run (ddl-auto=update).

## 3. Run
```
mvn spring-boot:run
```
API base URL: http://localhost:8080/api

## First admin (created automatically)
email: admin@diet.com   password: Admin@123   (change in application.properties)
Diet categories Keto, Vegan, Low-carb, High-protein, Balanced are seeded too.
