# Personal Expense Tracker API

A RESTful API for tracking personal expenses, built with Spring Boot, JWT authentication, and Spring Security. Users can manage expenses, view summaries, and analyze their spending by category.

## Features

- User Authentication
    - Signup and login with JWT-based authentication
    - Secure endpoints for authenticated users
- Expense Management
    - Add, update, delete, and fetch personal expenses
    - Categorize expenses
    - Filter by month and year
- Analytics
    - Get total expenses by category
    - Overall total expenses
- Security
    - Stateless JWT-based authentication
    - CSRF disabled for API usage
    - Proper handling of unauthorized, forbidden, and not found requests
- Database
    - MySQL database
    - Referential storage with foreign keys to avoid redundancy

## Getting Started

### Prerequisites
- Java 17+
- Maven
- MySQL 8+

### Run the application
```
mvn spring-boot:run
or
execute BackendApplication.java file 
```

The app will be available at: ```http://localhost:8080```

## API Endpoints

---
## Authentication

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| POST   | `/signup` | Register a new user | `{ "email": "user@example.com", "password": "yourpassword" }` |
| POST   | `/login`  | Login and receive JWT token | `{ "email": "user@example.com", "password": "yourpassword" }` |
---

All endpoints that require authentication must include the header:  
`Authorization: Bearer <JWT_TOKEN>`

## Expenses

| Method | Endpoint         | Description                                | Request Body / Params                                           |
|---|------------------|--------------------------------------------|-----------------------------------------------------------------|
| POST | `/expenses`      | Add a new expense                          | `{ "category": "Food", "amount": 100.0, "date": "yyyy-MM-dd" }` |
| GET | `/expenses`      | Get all expenses for logged-in user        | Optional query params: `category`, `month`, `year`               |
| GET | `/expenses/total` | Get calculated expenses for logged-in user | Optional query params: `category`, `month`, `year`                          |
 |
| PUT | `/expenses/{id}` | Update an existing expense                 | Path param: `id`, body same as POST                             |
| DELETE | `/expenses/{id}` | Delete an expense                          | Path param: `id`                                                |

---

## Expense Analytics

| Method | Endpoint | Description | Query Params                          |
|--------|----------|-------------|---------------------------------------|
| GET    | `/expenses/totalByCategory` | Get total expenses grouped by category | Optional: `month`, `year`             |
| GET    | `/espenses/overallTotal` | Get total expenses for the user | Optional: `category`, `month`, `year` |

---

## Example Request

```bash
curl -X GET "http://localhost:8080/expenses/totalByCategory?month=9&year=2025" \
     -H "Authorization: Bearer <JWT_TOKEN>"
```
## Response:
```
[
{ "category": "Food", "totalAmount": 500.0, "transactionCount": 5 },
{ "category": "Travel", "totalAmount": 1200.0, "transactionCount": 3 },
{ "category": "Overall", "totalAmount": 1700.0, "transactionCount": -1 }
]
```
