# BellaVista Restaurant Manager — Full-Stack Table Reservation & Dining Operations System

A full-stack hospitality and restaurant table reservation platform built with **Spring Boot**, **MySQL**, and a custom **Boutique Hotel Luxury Web UI**. Designed to streamline table turnover, real-time reservation scheduling, digital menu management, and guest directory operations.

---

## Key Features

- **Live Floor & Operations Dashboard:** Real-time KPI overview tracking total reservations, available dining tables, active menu items, and registered guests.
- **Table Reservation Management:** Create, view, and manage bookings with customer assignment, dining table selection, date/time slot scheduling, guest counts, and special requests.
- **Dining Table Inventory:** Track seating capacities, dining sections, and live table statuses (`AVAILABLE`, `RESERVED`, `OCCUPIED`, `MAINTENANCE`).
- **Menu & Category Catalog:** Organize dishes by category with item codes, pricing, dietary labels, and real-time availability toggles.
- **Customer Directory:** Maintain a guest registry with contact details, phone uniqueness validation, and dining preference/allergy notes.
- **Luxury Boutique Hospitality UI:** Custom CSS architecture featuring a midnight-navy top bar, brushed-brass accents, frosted white surface cards, and a subtle geometric diamond-lattice backdrop.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 25 (Target 21), Spring Boot 4.2.0, Spring Web, Spring Data JPA, Hibernate 7 |
| **Database** | MySQL 8.0+ (`restaurant_db` with automated Hibernate DDL schema generation) |
| **Frontend** | HTML5, CSS3 (Custom Hospitality Theme & Grid Layout), Vanilla JavaScript (Fetch API) |
| **Build Tool** | Apache Maven (`mvnw`) |

---

## Project Architecture

The backend follows a clean 4-layer Spring Boot architecture inside `restaurant-backend`:

```text
restaurant-reservation-system/
└── restaurant-backend/
    ├── src/main/java/com/restaurant/restaurant_backend/
    │   ├── controller/      # REST API endpoints (Customer, DiningTable, Menu, Reservation, Payment)
    │   ├── service/         # Business logic and validation rules
    │   ├── repository/      # Spring Data JPA interfaces
    │   ├── model/           # JPA entities mapped to MySQL tables
    │   └── exception/       # Global exception handling & custom error responses
    └── src/main/resources/
        ├── static/          # Frontend UI (index.html, style.css, app.js)
        └── application.properties