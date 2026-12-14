# PHARMACARE — Pharmacy Management System (`JV-HC-003` / `DAS-JV-HC-003`)

A full-stack Java pharmacy management platform built for the **Data Alcott Systems Free Java Full Stack Internship** following every milestone of the official task specification:

- **Official Task Specification:** https://www.freeinternships.in/java-full-stack-internship/online-java-internship-free-pharmacy-management-system-jv-hc-003.php
- **Task ID:** `JV-HC-003` (`DAS-JV-HC-003`)
- **Author:** Vedant Subodh Gawande ([GitHub](https://github.com/Vedant-gawande-24) | [LinkedIn](https://www.linkedin.com/in/vedant-gawande-127ba33a2))

## Tech Stack
- **Backend:** Java 21, Spring Boot 3.4.2, Spring Data JPA / Hibernate
- **Security:** Spring Security 6 (BCrypt password hashing, Role-Based Access Control: `ADMIN`, `PHARMACIST`, `CUSTOMER`)
- **Frontend:** Thymeleaf + Spring Security Extras, responsive CSS3, Vanilla JS
- **Database:** MySQL 8.0 (12 normalized tables in `pharmacare.sql`; H2 in-memory for tests)
- **PDF & Email:** iText PDF (`5.5.13.3`) for tax invoices, Spring Boot Mail (`JavaMailSender`) + Mailpit for local expiry alert testing
- **DevOps:** Maven, Docker & Docker Compose

## Implemented Modules (Days 1–7)
1. **Day 1 – Project Setup & Database Design:** 12 JPA entities (`users`, `categories`, `suppliers`, `products`, `customers`, `prescriptions`, `sales`, `sale_items`, `purchases`, `purchase_items`, `stock_transactions`, `expiry_alerts`) + `pharmacare.sql`.
2. **Day 2 – Authentication & Security:** Custom `UserDetailsService`, registration & login views, and route-level RBAC for Admin, Pharmacist, and Customer.
3. **Day 3 – Product & Category Management:** Full CRUD, search by brand/generic name, category filter, and computed `InventoryStatus` (`In Stock`, `Low Stock`, `Out of Stock`, `Expired`, `Discontinued`).
4. **Day 4 – Inventory & Supplier Management:** Stock adjustments, immutable `stock_transactions` audit log, low-stock reorder list, supplier directory, and supplier purchase order receiving.
5. **Day 5 – Prescription Handling & Customers:** Prescription submission, doctor authorization details, pharmacist dispensing workflow (`Pending`, `Filled`, `Partially Filled`, `Cancelled`), and customer loyalty profiles.
6. **Day 6 – POS Sales, PDF Invoicing & Expiry Alerts:** Multi-item POS checkout with tax/discount calculation, expired-medicine sale block, iText PDF invoice downloads, and scheduled + on-demand 30/15/7-day & expired alert scanner.
7. **Day 7 – Testing & Deployment:** JUnit 5 tests (`PharmacyApplicationTests`, `StockUtilsTest`), `Dockerfile`, `docker-compose.yml`, and submission documentation.

## Quick Start (Local Development)

### 1. Start MySQL 8 & Mailpit with Docker Compose
```bash
docker compose up -d
```
`pharmacare.sql` is automatically imported into MySQL on first startup. Mailpit UI is available at `http://localhost:8025`.

### 2. Run the Spring Boot Application
```bash
mvn spring-boot:run
```
Open `http://localhost:9010` in your browser.

### 3. Default Demo Accounts (Password: `password123`)
| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@pharmacare.com` | `password123` |
| **Pharmacist** | `pharmacist@pharmacare.com` | `password123` |
| **Customer** | `customer@pharmacare.com` | `password123` |

### 4. Run Unit & Integration Tests
```bash
mvn test
```

## Cloud Deployment (Docker)
Build and run the container on Render, Railway, AWS ECS, or Azure Container Apps:
```bash
docker build -t pharmacare-jv-hc-003 .
docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=... -e SPRING_DATASOURCE_USERNAME=... -e SPRING_DATASOURCE_PASSWORD=... pharmacare-jv-hc-003
```
