# Online Book Store Backend (Spring Boot + MySQL)

A **RESTful API** backend that lets users register, browse books, place orders, and view order history.

**Tech Stack:** Spring Boot, Spring Web, Spring Data JPA, MySQL, Bean Validation (Jakarta), JUnit 5 (with H2 for tests)  
**Architecture:** Layered (**Controller → Service → Repository**), DTO-based API, Transactional order flow

---

## Features
- **User registration** (stores password with BCrypt hash)
- **Book catalog**: create, list (paging/sorting), read, update, delete, keyword search
- **Orders**: place order, compute totals, deduct stock, get order by id, list orders by user
- **Validation & error handling**: friendly API errors, input validation
- **Unit tests**: JUnit 5 with H2 for reproducible CI

---

## Quick Start

### 1) Start MySQL via Docker (recommended)
```bash
docker compose up -d
```
This starts MySQL 8 with DB `online_book_store`, user `root/rootpass` on port `3307` (host).

### 2) Configure DB (optional)
The app defaults are production-ready for the above Docker compose.  
You can override with env vars:
```bash
export DB_URL="jdbc:mysql://localhost:3307/online_book_store?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER="root"
export DB_PASSWORD="rootpass"
```

### 3) Build & Run
```bash
./mvnw -q -DskipTests package || mvn -q -DskipTests package
java -jar target/online-book-store-1.0.0.jar
```
The server starts at **http://localhost:8080**.

### 4) Sample Requests
Create a user:
```bash
curl -X POST http://localhost:8080/api/users/register   -H "Content-Type: application/json"   -d '{"name":"Alice","email":"alice@example.com","password":"password"}'
```

Create a book:
```bash
curl -X POST http://localhost:8080/api/books   -H "Content-Type: application/json"   -d '{"title":"Clean Code","author":"Robert C. Martin","isbn":"9780132350884","price":450.00,"stock":10}'
```

List books (page 0, size 5, sort by price asc):
```bash
curl "http://localhost:8080/api/books?page=0&size=5&sort=price,asc"
```

Place an order:
```bash
curl -X POST http://localhost:8080/api/orders   -H "Content-Type: application/json"   -d '{"userId":1,"items":[{"bookId":1,"quantity":2},{"bookId":2,"quantity":1}]}'
```

Get user order history:
```bash
curl http://localhost:8080/api/orders/user/1
```

---

## Project Layout
```
online-book-store-backend/
├─ README.md
├─ pom.xml
├─ .gitignore
├─ docker-compose.yml
├─ requests.http
├─ .github/workflows/maven.yml
├─ src/main/resources/
│  └─ application.properties
└─ src/main/java/com/ujjwal/obs/
   ├─ OnlineBookStoreApplication.java
   ├─ config/PasswordEncoderConfig.java
   ├─ controller/
   │  ├─ BookController.java
   │  ├─ OrderController.java
   │  └─ UserController.java
   ├─ dto/
   │  ├─ BookRequest.java
   │  ├─ BookResponse.java
   │  ├─ RegisterUserRequest.java
   │  ├─ UserResponse.java
   │  └─ order/
   │     ├─ OrderItemRequest.java
   │     ├─ OrderItemResponse.java
   │     ├─ OrderResponse.java
   │     └─ PlaceOrderRequest.java
   ├─ entity/
   │  ├─ Book.java
   │  ├─ Order.java
   │  ├─ OrderItem.java
   │  ├─ OrderStatus.java
   │  └─ User.java
   ├─ exception/
   │  ├─ ApiError.java
   │  ├─ ApiExceptionHandler.java
   │  ├─ BadRequestException.java
   │  └─ NotFoundException.java
   ├─ repository/
   │  ├─ BookRepository.java
   │  ├─ OrderItemRepository.java
   │  ├─ OrderRepository.java
   │  └─ UserRepository.java
   └─ service/
      ├─ BookService.java
      ├─ OrderService.java
      ├─ UserService.java
      └─ impl/
         ├─ BookServiceImpl.java
         ├─ OrderServiceImpl.java
         └─ UserServiceImpl.java
```
Tests live under `src/test/java`. They use **H2** in-memory DB so CI doesn’t need MySQL.

---

## Push to GitHub (username: `ujjwal02tiwari-rgb`)
Create a repo (e.g., `online-book-store-backend`) then run from project root:

**HTTPS**
```bash
git init
git add .
git commit -m "feat: Online Book Store Backend (Spring Boot + JPA + MySQL)"
git branch -M main
git remote add origin https://github.com/ujjwal02tiwari-rgb/online-book-store-backend.git
git push -u origin main
```

**SSH**
```bash
git init
git add .
git commit -m "feat: Online Book Store Backend (Spring Boot + JPA + MySQL)"
git branch -M main
git remote add origin git@github.com:ujjwal02tiwari-rgb/online-book-store-backend.git
git push -u origin main
```

---

## Notes
- **No auth/JWT** implemented (only registration). Easy to extend later.
- Passwords are stored as **BCrypt hashes**.
- Tests run against **H2**, application runs with **MySQL**.
- Change server port or DB via `application.properties` or env vars.
