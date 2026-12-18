# 📚 BookStore Management System

A web-based BookStore Management System built with Java Spring Boot, Spring Security, Thymeleaf, and MySQL.

## 🚀 Technologies

- Java
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- Thymeleaf
- Maven
- Lombok

## ✨ Features

- User Registration and Login
- Role-Based Access Control
- Book Management
- Category Management
- Shopping Cart
- Checkout
- Order Management
- Book Image Upload
- Admin and Manager Management

## 👥 User Roles

- ADMIN
- MANAGER
- CUSTOMER

## ⚙️ Requirements

- Java JDK
- MySQL
- Maven

## 🛠️ Installation

### 1. Clone Repository

```bash
git clone YOUR_REPOSITORY_URL
cd bookStore
```

### 2. Create Database

```sql
CREATE DATABASE book_store_db;
```

### 3. Configure Database

Set your environment variable:

```text
DB_PASSWORD=your_mysql_password
```

Configure `application.properties`:

```properties
server.port=8000
spring.datasource.url=jdbc:mysql://localhost:3306/book_store_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

### 4. Run Application

Windows:

```bash
mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

### 5. Open Application

```text
http://localhost:8000
```

## 🔐 Security

- Passwords should never be committed to GitHub.
- Environment variables are used for sensitive configuration.
- Access is controlled using Spring Security and user roles.

## 👨‍💻 Author

Developed as a Java Spring Boot learning project.
