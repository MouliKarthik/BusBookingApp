# BusGo Entity Relationship Diagram (ERD)

This document contains the Entity Relationship Diagram (ERD) for the **BusGo** application database, designed in accordance with the specifications in [erd-diagrams.md](file:///d:/Antigravity/BusBooking%20App/context/erd-diagrams.md).

## Mermaid ERD Spec

```mermaid
erDiagram
    USER ||--o{ BOOKING : "places"
    BUS ||--o{ SCHEDULE : "assigned to"
    ROUTE ||--o{ SCHEDULE : "defines track for"
    SCHEDULE ||--o{ BOOKING : "contains time slot for"
    BOOKING ||--|{ BOOKING_SEAT : "reserves"
    
    USER {
        bigint id PK "AUTO_INCREMENT"
        varchar username UK "NOT NULL"
        varchar email UK "NOT NULL"
        varchar password "NOT NULL"
        varchar role "NOT NULL"
        timestamp created_at "DEFAULT NOW()"
        timestamp updated_at
    }
    
    BUS {
        bigint id PK "AUTO_INCREMENT"
        varchar bus_number UK "NOT NULL"
        varchar type "NOT NULL"
        int total_seats "DEFAULT 40"
        timestamp created_at "DEFAULT NOW()"
        timestamp updated_at
    }
    
    ROUTE {
        bigint id PK "AUTO_INCREMENT"
        varchar source "NOT NULL"
        varchar destination "NOT NULL"
        double distance_km "NOT NULL"
        double duration_hours "NOT NULL"
        timestamp created_at "DEFAULT NOW()"
        timestamp updated_at
    }
    
    SCHEDULE {
        bigint id PK "AUTO_INCREMENT"
        bigint bus_id FK "NOT NULL"
        bigint route_id FK "NOT NULL"
        timestamp departure_time "NOT NULL"
        timestamp arrival_time "NOT NULL"
        decimal price "NOT NULL"
        timestamp created_at "DEFAULT NOW()"
        timestamp updated_at
    }
    
    BOOKING {
        bigint id PK "AUTO_INCREMENT"
        bigint user_id FK "NOT NULL"
        bigint schedule_id FK "NOT NULL"
        decimal total_amount "NOT NULL"
        varchar status "NOT NULL"
        timestamp booking_date "DEFAULT NOW()"
        timestamp created_at "DEFAULT NOW()"
        timestamp updated_at
    }
    
    BOOKING_SEAT {
        bigint booking_id FK "NOT NULL"
        int seat_number "NOT NULL"
    }
```

## Schema Explanation

### 1. USER Entity
Stores application user accounts:
- `role` constraint limits values to either `ADMIN` or `CUSTOMER`.
- `username` and `email` have UNIQUE index constraints to guarantee login identification boundaries.

### 2. BUS Entity
Represents the fleet:
- `type` contains vehicle category configurations (e.g. `AC_SEATER`, `AC_SLEEPER`, `NON_AC_SEATER`, `NON_AC_SLEEPER`).

### 3. ROUTE Entity
Maps paths between cities:
- Compound unique index defined on `(source, destination)` at database constraint level prevents overlapping route profiles.

### 4. SCHEDULE Entity
Maps routes to buses on travel time windows:
- Foreign keys `bus_id` and `route_id` reference back to fleet vehicles and city routes. 

### 5. BOOKING & BOOKING_SEAT Entities
Manages transactions:
- `BOOKING_SEAT` represents a normalized element collection mapping storing individual seats.
- Includes a FK reference to `booking_id` and composite index parameters for real-time seat lookup during search transactions.
