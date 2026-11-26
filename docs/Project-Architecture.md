# Architecture and five modules

Package root: `com.sprint.bank`

- `controller`: AuthController, CustomerController, AccountController, TransactionController, AdminController, PageController
- `service`: UserService, CustomerService, AccountService, TransactionService, AdminService, PasswordResetService
- `repository`: UserRepository, CustomerProfileRepository, AccountRepository, TransactionRepository
- `entity`: User, CustomerProfile, Account, BankTransaction and enums
- `dto`: request DTOs with Bean Validation
- `security`: SecurityConfig, JwtUtil, JwtFilter, BankUserDetailsService
- `exception`: BankingException, GlobalExceptionHandler

## Relationships
- User ↔ CustomerProfile: one-to-one
- CustomerProfile → Account: one-to-many
- Account → BankTransaction: one-to-many

## Module ownership
1. Authentication & Security: registration, form login/logout, BCrypt, roles, JWT API support.
2. Customer Profile: create, view and update full name, phone and address.
3. Account Management: savings/current accounts, generated account number, balance, status.
4. Transactions: deposit, withdraw, transfer, insufficient balance validation and transactional transfer.
5. Admin Dashboard & Integration: dashboard, customer/account views, freeze/close, date/type filters with Streams, Thymeleaf integration.

## Request flow
Browser/API → Controller → Service → Repository → MySQL. Controllers handle routing and binding; services contain business rules; repositories perform persistence.
