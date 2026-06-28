# BusGo System Architecture & Database Schema

This document provides a detailed overview of the system architecture and database entity-relationship (ER) model for the revamped **BusGo** application.

---

## 1. System Architecture Diagram

The application is structured following clean coding guidelines, separation of concerns, and Spring Boot patterns. It uses an interceptor-based custom security layer for authentication.

```mermaid
graph TD
    classDef client fill:#00f2fe,stroke:#00f2fe,stroke-width:2px,color:#0b0914;
    classDef security fill:#7f00ff,stroke:#7f00ff,stroke-width:2px,color:#fff;
    classDef controller fill:#9c27b0,stroke:#9c27b0,stroke-width:2px,color:#fff;
    classDef service fill:#39ff14,stroke:#39ff14,stroke-width:2px,color:#0b0914;
    classDef repo fill:#ff007f,stroke:#ff007f,stroke-width:2px,color:#fff;
    classDef database fill:#f3f1f6,stroke:#a49fc6,stroke-width:2px,color:#0b0914;

    Client["Client (Postman / HTTP Requests)"]:::client
    
    subgraph Security Layer
        Interceptor["AuthInterceptor<br>(Extracts Bearer Token)"]:::security
        SessionStore["SessionService<br>(In-Memory Token Cache)"]:::security
    end
    
    subgraph Controller Layer [REST Endpoints]
        AuthController["AuthController<br>(/api/auth/*)"]:::controller
        UserController["UserController<br>(/api/users/*)"]:::controller
        BusController["BusController<br>(/api/buses/*)"]:::controller
        RouteController["RouteController<br>(/api/routes/*)"]:::controller
        ScheduleController["ScheduleController<br>(/api/schedules/*)"]:::controller
        BookingController["BookingController<br>(/api/bookings/*)"]:::controller
    end

    subgraph Service Layer [Business Logic]
        UserService["UserService / UserServiceImpl"]:::service
        BusService["BusService / BusServiceImpl"]:::service
        BookingService["BookingService / BookingServiceImpl"]:::service
    end

    subgraph Repository Layer [Spring Data JPA]
        UserRepository["UserRepository"]:::repo
        BusRepository["BusRepository"]:::repo
        RouteRepository["RouteRepository"]:::repo
        ScheduleRepository["ScheduleRepository"]:::repo
        BookingRepository["BookingRepository"]:::repo
    end

    Database[("H2 In-Memory Database")]:::database

    %% Connections
    Client -->|1. REST Requests| Interceptor
    Interceptor -->|2. Validate Session| SessionStore
    Interceptor -->|3. Forward Request| AuthController & UserController & BusController & RouteController & ScheduleController & BookingController
    
    AuthController & UserController --> UserServiceImpl
    BusController & RouteController & ScheduleController --> BusServiceImpl
    BookingController --> BookingServiceImpl
    
    UserServiceImpl --> UserRepository
    BusServiceImpl --> BusRepository & RouteRepository & ScheduleRepository & BookingRepository
    BookingServiceImpl --> BookingRepository & ScheduleRepository
    
    UserRepository & BusRepository & RouteRepository & ScheduleRepository & BookingRepository -->|Hibernate ORM| Database
```

---

## 2. Database Entity Relationship Diagram (ERD)

The database schema is fully normalized up to 3NF. Foregin keys are explicitly indexed to optimize JOIN performance under heavy concurrency.

```mermaid
erDiagram
    users {
        Long id PK
        String username UK
        String email UK
        String password
        String role
        LocalDateTime created_at
        LocalDateTime updated_at
    }

    buses {
        Long id PK
        String bus_number UK
        String type
        Integer total_seats
        LocalDateTime created_at
        LocalDateTime updated_at
    }

    routes {
        Long id PK
        String source
        String destination
        Double distance_km
        Double duration_hours
        LocalDateTime created_at
        LocalDateTime updated_at
    }

    schedules {
        Long id PK
        Long bus_id FK
        Long route_id FK
        LocalDateTime departure_time
        LocalDateTime arrival_time
        BigDecimal price
        LocalDateTime created_at
        LocalDateTime updated_at
    }

    bookings {
        Long id PK
        Long user_id FK
        Long schedule_id FK
        BigDecimal total_amount
        String status
        LocalDateTime booking_date
        LocalDateTime created_at
        LocalDateTime updated_at
    }

    booking_seats {
        Long booking_id FK
        Integer seat_number
    }

    %% Relationships
    users ||--o{ bookings : "makes"
    buses ||--o{ schedules : "assigned-to"
    routes ||--o{ schedules : "linked-to"
    schedules ||--o{ bookings : "reserved-for"
    bookings ||--|{ booking_seats : "contains"
```

### Table Descriptions & Normalization Notes

1. **`users`**:
   - Stores account credentials. The `username` and `email` fields have UNIQUE constraints.
   - Hashed passwords are saved for security.
2. **`buses`**:
   - Tracks the physical fleet vehicles. `bus_number` is unique.
3. **`routes`**:
   - Stores connections between cities. It has a compound unique constraint on `(source, destination)` to prevent duplicate routes.
4. **`schedules`**:
   - Binds a specific bus to a specific route on a travel datetime slot.
   - Foreign key indexes (`idx_schedules_bus`, `idx_schedules_route`) are declared to optimize scheduling lookups.
5. **`bookings`**:
   - Records successful and cancelled ticket transactions.
6. **`booking_seats`**:
   - Normalized sub-table representing the selected seat numbers for a booking (mapped as a JPA `@ElementCollection`).
   - Includes a joint index on `seat_number` to expedite availability checks.
