# BusGo API

BusGo is a next-generation backend REST API service for bus booking. Built with **Spring Boot 3.3.1**, **Java 21**, **JPA Hibernate**, and **H2 In-Memory Database**. 

---

## 📋 Features

- **User Authentication**: Secure token-based registration and login system with role separation (`ADMIN`, `CUSTOMER`).
- **Fleet & Routing**: CRUD management for buses and travel routes.
- **Scheduling**: Links buses and routes to custom dates, times, and pricing.
- **Interactive Seat Selection**: Conflicting seat booking validation preventing double-booking.
- **Auto-Seeding**: The database is initialized with default users, routes, buses, and schedules for quick testing.

---

## 🛠️ Prerequisites

- **Java Development Kit (JDK)**: Version 21.
- **Apache Maven**: Version 3.8+ (or Maven wrapper).

---

## 🗄️ Database Configuration

The application uses an **H2 In-Memory Database**, requiring zero configuration or external setup to run.

- **Type**: Relational In-Memory Database (data is maintained in RAM and persists as long as the application runs).
- **Configurations**: Located in `src/main/resources/application.yml`.
  - JDBC URL: `jdbc:h2:mem:busbookingdb`
  - Driver: `org.h2.Driver`
  - Username: `sa`
  - Password: `password`
- **Schema Strategy**: Hibernate ORM automatically generates the SQL schema tables from the Java `@Entity` class definitions upon startup using `ddl-auto: update`.
- **Database Seeding**: The `DataInitializer.java` component automatically runs at startup to seed the initial buses, routes, schedules, and test accounts.

### Accessing the Web DB Console
1. Ensure the application is running.
2. Open your browser and navigate to: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
3. Enter the connection settings:
   - **Driver Class**: `org.h2.Driver`
   - **JDBC URL**: `jdbc:h2:mem:busbookingdb`
   - **User Name**: `sa`
   - **Password**: `password`
4. Click **Connect** to query tables and view table records dynamically.

---

## 🚀 Getting Started & Running

1. **Clone or Open the Project** in your workspace directory.
2. **Build and Run the Application**:
   Execute the following command in the project root folder:
   ```bash
   mvn spring-boot:run
   ```
3. The server will start on port **`8080`**.

---

## 📖 API Documentation & Swagger

OpenAPI Specification documentation is auto-generated and served interactively via Swagger UI:

- **Swagger UI URL**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **JSON API Specs**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Authorizing in Swagger:
Protected endpoints require a session token.
1. Authenticate by making a `POST /api/auth/login` request.
2. Copy the `token` string from the JSON response.
3. Click the **Authorize** lock icon at the top of the Swagger page, paste the token directly, and click **Authorize**.

---

## 💡 API Usage Guide (How to Use & Test)

You can interact with the API endpoints using **Postman** or **Swagger UI**.

### 1. User Registration & Login
- **Register a New Account**:
  - Endpoint: `POST /api/auth/register`
  - Body:
    ```json
    {
      "username": "jane_doe",
      "email": "jane@busgo.com",
      "password": "securepassword",
      "role": "CUSTOMER"
    }
    ```
- **Login**:
  - Endpoint: `POST /api/auth/login`
  - Body:
    ```json
    {
      "usernameOrEmail": "jane_doe",
      "password": "securepassword"
    }
    ```
  - Response:
    ```json
    {
      "id": 3,
      "username": "jane_doe",
      "email": "jane@busgo.com",
      "role": "CUSTOMER",
      "token": "4ea82079-05df-4d57-b08e-5b1234c9c22b"
    }
    ```
  - **Copy the `token` value**. You will need to include it in the `Authorization` header of all protected requests.

### 2. Standard Booking Flow (Customer)
1. **Search Bus Schedules**:
   - Endpoint: `GET /api/schedules/search?source=New York&destination=Boston&date=2026-06-29`
   - Returns list of schedules including prices, departure time, and available seats.
2. **View Seat Layout**:
   - Endpoint: `GET /api/schedules/{scheduleId}`
   - Returns detailed schedule details including a list of `bookedSeats` (occupied seat numbers 1 to 40).
3. **Book Ticket Seats**:
   - Endpoint: `POST /api/bookings`
   - Header: `Authorization: Bearer <your_session_token>`
   - Body:
     ```json
     {
       "scheduleId": 1,
       "seatNumbers": [5, 6]
     }
     ```
4. **View My Bookings**:
   - Endpoint: `GET /api/bookings/my`
   - Header: `Authorization: Bearer <your_session_token>`
5. **Cancel Reservation**:
   - Endpoint: `POST /api/bookings/{bookingId}/cancel`
   - Header: `Authorization: Bearer <your_session_token>`

### 3. Fleet & Route Administration (Admin Only)
- Authenticate using the Admin credentials to get an admin session token.
- **Add a Bus**: `POST /api/buses` (with `Authorization` header)
- **Add a Route**: `POST /api/routes` (with `Authorization` header)
- **Add a Schedule**: `POST /api/schedules` (with `Authorization` header)
- **View All Bookings**: `GET /api/bookings` (with `Authorization` header)

---

## 🧪 Testing with Postman

An interactive Postman collection is included in the workspace root:
- **File**: Refer to the `BusGo_Postman_Collection.json` file in the project root.
- **Importing**: Open Postman, click **Import**, select this file, and run.
- **Automatic Auth**: Login requests contain post-request scripts that automatically extract the session token and store it as collection variables (`adminToken` and `customerToken`).

---

## 🔑 Default Seed Credentials

For quick testing, use the following seeded accounts:
* **Administrator**:
  - Username: `admin`
  - Password: `admin123`
* **Customer**:
  - Username: `customer`
  - Password: `customer123`

---

## 📐 System & Database Architecture

Detailed architecture and design blueprints:

- 📊 **System Architecture**: Refer to the `architecture.md` file for the client-to-database layout, detailing the interceptor, controller, service, and repository layers.
- 🗄️ **Database ERD**: Refer to the `erd-diagram.md` file for the Normalized Relational Database Entity Relationship schema, showing table fields, data types, keys, and cardinalities.
