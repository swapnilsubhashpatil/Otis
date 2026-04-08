# Library & Digital Resource Subscription - Comprehensive Implementation Plan

## 1. Project Vision

Build a full-stack college project for a **Library & Digital Resource Subscription System** with:

- **Frontend:** React + Tailwind CSS (already configured)
- **Backend:** Spring Boot + JWT authentication
- **Database:** PostgreSQL (local)
- **Database URL:** `postgresql://postgres:swapnilpatil@localhost:5432/fsd?schema=public`

This platform supports physical and digital library operations for students/professionals, including subscription handling, borrowing, reservations, and modern digital-resource access tracking.

---

## 2. Core Scope and Functional Modules

### 2.1 Signup & Member Registration

- User signup with role/type:
  - `STUDENT`
  - `PROFESSIONAL`
- Capture user profile:
  - Full name
  - Email (unique)
  - Password
  - Phone
  - Department / organization (optional)
  - Interests (multi-select categories)
- Account states:
  - Active
  - Suspended
  - Expired

### 2.2 Dashboard

- Member summary:
  - Current membership plan and expiry
  - Active borrow count
  - Pending fines
  - Reserved titles
- Actions:
  - Borrow books
  - Reserve currently unavailable titles
  - Access e-resources (PDF, eBooks, journals, videos)
- Recommendations:
  - Show resources based on interests and prior access logs

### 2.3 Transactions

- Handle financial and operational transactions:
  - Subscription fee payments
  - Late fine payments
  - Printing charges
  - Membership renewal payments
- Generate transaction receipts and status history

### 2.4 Digital Resource Access Logs (Uncommon Twist)

- Track each digital access event:
  - Who accessed
  - What resource
  - When
  - Duration/session metadata
  - Device/IP/user agent (basic optional tracking)
- Dashboard insights:
  - Most accessed resources
  - User-level access history
  - Interest/resource usage mapping

---

## 3. High-Level Architecture

## 3.1 Directory Structure

```text
FSD/
  frontend/      # React + Tailwind UI
  backend/       # Spring Boot REST API + JWT + JPA
  plan.md
  README.md
```

### 3.2 Layered Backend Architecture (Clean & Minimal)

- `controller` -> request/response handling
- `service` -> business logic
- `repository` -> JPA data access
- `entity` -> DB mapped models
- `dto` -> API contract objects
- `security` -> JWT filter, auth config
- `exception` -> centralized error handling

### 3.3 Communication

- Frontend consumes backend REST APIs over HTTP
- JWT token in `Authorization: Bearer <token>`
- CORS configured for frontend dev server

---

## 4. Database Design (PostgreSQL)

## 4.1 Main Entities

### User

- `id` (PK)
- `full_name`
- `email` (unique)
- `password_hash`
- `phone`
- `member_type` (`STUDENT`/`PROFESSIONAL`)
- `status` (`ACTIVE`/`SUSPENDED`/`EXPIRED`)
- `created_at`, `updated_at`

### Role

- `id`, `name` (e.g., `ROLE_MEMBER`, `ROLE_ADMIN`)

### UserRole (join table)

- `user_id`, `role_id`

### Interest

- `id`, `name`

### UserInterest

- `user_id`, `interest_id`

### MembershipPlan

- `id`, `name`, `duration_days`, `price`, `description`

### Membership

- `id`
- `user_id`
- `plan_id`
- `start_date`
- `end_date`
- `is_active`

### Book

- `id`
- `isbn` (unique)
- `title`
- `author`
- `publisher`
- `category`
- `total_copies`
- `available_copies`
- `created_at`

### BorrowRecord

- `id`
- `user_id`
- `book_id`
- `borrowed_at`
- `due_date`
- `returned_at` (nullable)
- `status` (`BORROWED`/`RETURNED`/`OVERDUE`)

### Reservation

- `id`
- `user_id`
- `book_id`
- `reserved_at`
- `expires_at`
- `status` (`ACTIVE`/`FULFILLED`/`CANCELLED`/`EXPIRED`)

### DigitalResource

- `id`
- `title`
- `resource_type` (`EBOOK`/`PDF`/`JOURNAL`/`VIDEO`)
- `category`
- `url_or_path`
- `is_premium`
- `created_at`

### DigitalAccessLog

- `id`
- `user_id`
- `resource_id`
- `accessed_at`
- `session_duration_sec`
- `device_type` (optional)
- `ip_address` (optional)
- `user_agent` (optional)

### Transaction

- `id`
- `user_id`
- `transaction_type` (`SUBSCRIPTION_FEE`/`LATE_FINE`/`PRINTING_CHARGE`/`RENEWAL`)
- `amount`
- `currency`
- `status` (`PENDING`/`SUCCESS`/`FAILED`)
- `reference_code`
- `description`
- `created_at`

### PrintJob (optional but useful)

- `id`
- `user_id`
- `pages`
- `cost_per_page`
- `total_amount`
- `status`
- `created_at`

## 4.2 Constraints and Rules

- Unique email, unique ISBN
- `available_copies` cannot go below zero
- Borrow only if:
  - Membership active
  - No critical unpaid fines above threshold
  - Book copy available
- Late fine rule:
  - Fine = days_late \* per_day_rate
- Reservation expiry auto-updates via scheduler

## 4.3 Migration Strategy

Use Flyway (recommended) or Liquibase:

- `V1__init_schema.sql`
- `V2__seed_roles_plans.sql`
- `V3__books_resources.sql`

---

## 5. Backend Implementation Plan (Spring Boot)

## 5.1 Tech Choices

- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- JWT library (jjwt)
- PostgreSQL driver
- Flyway
- Lombok (optional)
- Validation (`spring-boot-starter-validation`)

## 5.2 Backend Folder Layout

```text
backend/src/main/java/com/fsd/library/
  config/
  security/
  controller/
  service/
  repository/
  entity/
  dto/
  mapper/
  exception/
  util/
```

## 5.3 API Contracts (Phase-wise)

### Auth APIs

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

### User/Profile APIs

- `GET /api/users/me`
- `PUT /api/users/me`
- `GET /api/users/me/interests`
- `PUT /api/users/me/interests`

### Membership APIs

- `GET /api/memberships/plans`
- `POST /api/memberships/subscribe`
- `POST /api/memberships/renew`
- `GET /api/memberships/me`

### Book APIs

- `GET /api/books`
- `GET /api/books/{id}`
- `POST /api/books/borrow/{bookId}`
- `POST /api/books/return/{borrowRecordId}`
- `POST /api/books/reserve/{bookId}`
- `GET /api/books/my/borrowed`
- `GET /api/books/my/reservations`

### Digital Resource APIs

- `GET /api/resources`
- `GET /api/resources/{id}`
- `POST /api/resources/{id}/access-log`
- `GET /api/resources/my/access-history`

### Transaction APIs

- `POST /api/transactions/pay`
- `GET /api/transactions/my`
- `GET /api/transactions/{id}`

### Admin APIs (Optional but recommended)

- Manage books/resources/plans/users
- `GET /api/admin/analytics/top-resources`
- `GET /api/admin/analytics/fines`

## 5.4 Security Plan

- Password hashing with BCrypt
- JWT access token with expiration
- Stateless auth (no server session)
- Route guards:
  - Public: register/login
  - Member: dashboard, borrow, reserve, resources
  - Admin: management endpoints
- Exception responses:
  - 401 unauthorized
  - 403 forbidden
  - 404 not found
  - 422 validation errors

## 5.5 Business Logic Rules

- Borrow:
  - Check active membership
  - Check availability
  - Decrement available copies atomically
- Return:
  - Update return date/status
  - Increment available copies
  - Calculate late fine transaction if overdue
- Reservation:
  - Allow only if no copies available
  - Time-bound reservation
- Digital logs:
  - On resource open/close, insert access event
  - Support aggregated queries for reports

## 5.6 Validation & Error Handling

- DTO validations:
  - email format
  - password length/complexity
  - positive transaction amounts
- `@ControllerAdvice` for standardized API errors
- Response wrapper structure:
  - `success`, `message`, `data`, `timestamp`

## 5.7 Testing Plan (Backend)

- Unit tests:
  - Service layer (borrow, return, fine calculation)
- Integration tests:
  - Auth, book borrow lifecycle, transactions
- Security tests:
  - unauthorized access blocked

---

## 6. Frontend Implementation Plan (React + Tailwind)

## 6.1 Frontend Architecture

- React with functional components
- Routing via React Router
- API layer using Axios or Fetch wrapper
- State handling:
  - Context for auth/session
  - Local component state for simple pages

## 6.2 Frontend Pages

- Public:
  - Login
  - Signup
- Protected:
  - Dashboard
  - Book Catalog
  - My Borrowed Books
  - Reservations
  - Digital Resources
  - Transactions
  - Profile & Interests

## 6.3 UI Components

- Navbar with auth-aware links
- Sidebar (desktop) + drawer (mobile)
- Reusable cards:
  - Book card
  - Resource card
  - Transaction card
- Tables/lists with filters and pagination
- Form components with validation messages

## 6.4 Frontend Data Flow

- Store JWT after login (prefer secure approach; for college project localStorage is acceptable)
- Add auth header via interceptor
- Route protection for private pages
- Graceful token expiry handling (logout + redirect)

## 6.5 Dashboard Widgets

- Membership status and expiry
- Borrowed count and overdue count
- Fine summary and pending amounts
- Top recently accessed digital resources

## 6.6 UX Requirements

- Responsive UI for desktop/mobile
- Loading, empty, and error states on all list views
- Confirmation dialogs for borrow/return/reserve
- Toast notifications for transaction and action feedback

## 6.7 Testing Plan (Frontend)

- Component tests for forms and dashboard widgets
- Basic integration tests for auth flow and protected routes
- Manual QA checklist for end-to-end scenarios

---

## 7. API + Data Contract Documentation

Create a lightweight API document containing:

- Endpoint
- Method
- Auth required?
- Request JSON
- Response JSON
- Error responses

Also define key enums in one place:

- MemberType
- MembershipStatus
- TransactionType
- ResourceType
- BorrowStatus

This avoids mismatch between frontend and backend.

---

## 8. Detailed Execution Roadmap (Milestones)

## Milestone 1: Project Initialization

- Setup backend Spring Boot app in `backend`
- Configure PostgreSQL connection
- Add dependencies and base packages
- Setup Flyway and first migration
- Setup frontend env constants (`VITE_API_BASE_URL`)

## Milestone 2: Authentication + Member Registration

- Build register/login APIs
- Implement JWT issuance and filter
- Add signup/login pages in frontend
- Store token and protect routes

## Milestone 3: Membership + Profile + Interests

- Membership plans and subscription APIs
- Profile read/update API
- Interest mapping APIs
- Dashboard header cards

## Milestone 4: Library Book Operations

- Book catalog API + filters
- Borrow/return/reserve APIs with business rules
- My borrowed and reservation pages
- Overdue calculation logic

## Milestone 5: Transactions Module

- Transaction entity and payment APIs
- Integrate charge creation from fines/renewals/printing
- Transaction history page

## Milestone 6: Digital Resources + Access Logs

- Digital resource listing APIs
- Access log create/list APIs
- Dashboard insights from logs
- Optional admin analytics page

## Milestone 7: Testing + Hardening

- Unit + integration tests
- Validation and edge case fixes
- Security review (auth bypass checks)
- Performance checks on list endpoints

## Milestone 8: Final Polish + Demo Readiness

- Seed realistic demo data
- Add screenshots and API examples
- Final README and architecture diagrams
- Prepare viva/demo script

---

## 9. Suggested Timeline (4 Weeks)

### Week 1

- Setup + auth + member onboarding

### Week 2

- Membership, profile, book catalog, borrow/return flows

### Week 3

- Transactions + digital resources + access logs

### Week 4

- Testing, bug fixes, polishing, documentation, demo prep

---

## 10. Non-Functional Requirements

- Clean code conventions and meaningful naming
- Minimal but structured layering
- Consistent API response shape
- Database indexing:
  - `users.email`
  - `books.isbn`
  - `borrow_record.user_id`
  - `digital_access_log.resource_id`
  - `transactions.user_id`
- Basic pagination for list endpoints
- Logging for critical events (auth, borrow, payment)

---

## 11. Risks and Mitigation

- **Risk:** Complex business rules get messy
  - **Mitigation:** Keep rules in service methods and add unit tests
- **Risk:** JWT/security misconfiguration
  - **Mitigation:** Test all protected routes and role checks early
- **Risk:** Feature overload for timeline
  - **Mitigation:** Keep optional admin analytics as stretch goal
- **Risk:** Frontend-backend contract mismatch
  - **Mitigation:** Maintain API docs and shared enums early

---

## 12. Definition of Done (DoD)

Project is complete when:

- User can register/login with JWT auth
- User can subscribe/renew membership
- User can borrow/return/reserve books
- User can access digital resources and logs are recorded
- User can view/pay transactions (fees/fines/printing)
- Dashboard shows meaningful metrics
- README + setup instructions + demo data are available
- Critical flows tested and stable

---

## 13. Future Enhancements (Optional)

- Email reminders for due dates and expiries
- QR-based book issue/return
- Online payment gateway integration
- Recommendation engine from access logs
- Admin export reports (CSV/PDF)

---

## 14. Minimal Deliverables Checklist

- [ ] Backend running with PostgreSQL
- [ ] Frontend connected to backend
- [ ] Auth + protected routes
- [ ] Book borrow/return/reserve complete
- [ ] Transactions complete
- [ ] Digital access logs complete
- [ ] Full documentation complete
- [ ] Demo script prepared
