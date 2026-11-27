# SecureBank360

Full-stack digital banking system built with Spring Boot and React, featuring JWT-secured REST APIs, 6-digit UPI PIN authorization, atomic fund transfers, and role-based admin controls.

## Tech Stack
- **Backend:** Java 17, Spring Boot 4.1.1, Spring Security, Spring Data JPA, Jakarta Bean Validation, Maven
- **Auth & Security:** Stateless JWT (`jjwt 0.12.6`), BCrypt password & UPI PIN hashing, Role-Based Access Control (`CUSTOMER`, `ADMIN`)
- **Database:** MySQL
- **Testing:** JUnit 5 & Mockito (9 automated unit tests)
- **Frontend:** [SecureBank360-Frontend (React 19 + Vite + Material UI)](https://github.com/Karthik1668/SecureBank360-Frontend)

## Key Features
- **Stateless JWT Authentication & Ownership Checks:** 24-hour JWT tokens with strict owner/admin checks (`403 Forbidden` on unauthorized account/statement access).
- **6-Digit UPI PIN Step-Up Auth:** BCrypt-hashed 6-digit UPI PIN required to authorize every fund transfer, plus self-service password & PIN updates.
- **Atomic Fund Transfers (Account Number or UPI ID):** Transfers run inside `@Transactional` blocks with automatic rollback; supports both 10-digit account numbers and `@securebank360` UPI IDs.
- **Surviving Audit Logs:** Failed transfers (e.g., insufficient balance) are logged in an independent transaction (`Propagation.REQUIRES_NEW`) so the audit record survives rollback.
- **Loan Workflow & Admin Controls:** Customers can apply for up to 3 pending loans; admins can approve (automatically crediting the borrower's balance and logging `"Loan disbursement"`), reject, or deposit funds into customer accounts.
- **Clean API Design:** Flat Request/Response DTOs (preventing entity/password leaks), `@Valid` input validation, and centralized JSON error responses via `GlobalExceptionHandler`.

## Architecture
`Controller` -> `Service` -> `Repository` -> `Entity` (MySQL) with `DTO` + `GlobalExceptionHandler`

## Database
4 tables: `users`, `accounts`, `transactions`, `loans`
- `accounts.userId` -> `users` (one-to-one)
- `loans.user_id` -> `users` (many-to-one)
- `transactions.from_account_id`, `transactions.to_account_id` -> `accounts` (many-to-one)
- Roles (`CUSTOMER`, `ADMIN`) stored as an enum column in `users`; BCrypt-hashed `upi_pin` stored on `users`

## How to Run
1. Create a MySQL database named `securebank360db`
2. Set environment variables: `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`
3. Run the application:
   ```bash
   mvn spring-boot:run