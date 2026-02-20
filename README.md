# 🚀 Product API - Spring Boot REST Application

A secure REST API built using Spring Boot with JWT authentication, refresh tokens, role-based authorization, and full CRUD operations.

---

## 📌 Features

- User Registration & Login
- JWT Authentication
- Refresh Token mechanism
- Role-based authorization (ADMIN / USER)
- Product CRUD operations
- Item management per product
- Global exception handling
- Validation using Jakarta Validation
- Integration & Unit Testing
- H2 (test) + MySQL (production)
- Swagger/OpenAPI documentation

---

## 🛠 Tech Stack

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- H2 (for testing)
- JWT (jjwt)
- Lombok
- JUnit 5 & Mockito
- Swagger (SpringDoc)

---

## 🔐 Authentication Flow

1. Register user
2. Login to receive:
   - Access Token
   - Refresh Token
3. Use Access Token in Authorization header:
   Authorization: Bearer <token>
4. Use Refresh Token to get new Access Token

---

## 📂 Project Structure
com.productapi
├── controller
├── service
├── repository
├── entity
├── dto
├── exception
├── security
└── config


---

## ▶️ Run Locally

### 1️⃣ Clone Repository
git clone https://github.com/YOUR_USERNAME/product-api.git

cd product-api


### 2️⃣ Configure Database

Update `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/productdb
    username: root
    password: yourpassword

3️⃣ Run Application
mvn spring-boot:run

🧪 Run Tests
mvn test
```

📖 API Documentation

After running application:

http://localhost:8080/swagger-ui.html
📬 API Endpoints
Auth

POST /api/v1/auth/register

POST /api/v1/auth/login

POST /api/v1/auth/refresh

Products

GET /api/v1/products

GET /api/v1/products/{id}

POST /api/v1/products (ADMIN)

PUT /api/v1/products/{id} (ADMIN)

DELETE /api/v1/products/{id} (ADMIN)

👤 Author

Rushikesh Harke
Backend Developer (Java | Spring Boot)

📄 License

This project is open source and free to use.


---

# ✅ 4️⃣ Add README to Repo

If already created repo:

```bash
git add README.md
git commit -m "Add professional README"
git push
