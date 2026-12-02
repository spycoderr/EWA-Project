# Code walkthrough — viva ke liye

Backend ki Java files `backend/src/main/java/com/example/expenseapproval/` ke andar hain.
Folders responsibility ke hisaab se hain; API URLs aur database table names same hain.

## Pehle ye flow samjho

```text
React form
    → HTTP request /api/...
    → Controller: input aur current user
    → Service: permission aur business rule
    → Repository: database operation
    → MySQL
```

Spring Boot browser screen nahi banata. Website ki screens `frontend/src/` mein React se banti hain.
Backend data, login checks aur expense approvals handle karta hai.

## 1. Application start

**File:** `ExpenseApprovalApplication.java`

`main()` Java ka entry point hai. `SpringApplication.run()` Spring Boot aur embedded Tomcat
server start karta hai. `@SpringBootApplication` ke through niche ke packages mein components
scan hote hain. Password encoder ki configuration alag `security/` folder mein hai.

## 2. Database — `database/`

### `database/model/`: tables aur fixed values

| File | Kaam |
| --- | --- |
| `Company.java` | Company ki ID aur naam |
| `AppUser.java` | User, company, role aur password hash |
| `ApprovalRule.java` | Ek company ka Finance approval threshold |
| `ExpenseRequest.java` | Expense details, status aur saved approval route |
| `ApprovalAction.java` | Kisne, kab, kya decision liya |
| `Role.java` | Employee, Manager, Finance, Admin |
| `RequestStatus.java` | Pending Manager, Pending Finance, Approved, Rejected |
| `ApprovalActionType.java` | History mein allowed action names |

`@Entity` table mapping batata hai, `@Id` primary key aur `@JoinColumn` foreign-key column.
Money `BigDecimal` mein hai; MySQL columns `DECIMAL(12,2)` hain.

### `database/repository/`: database access

| File | Kaam |
| --- | --- |
| `CompanyRepository.java` | Company lookup aur save |
| `UserRepository.java` | User lookup, especially login email |
| `ApprovalRuleRepository.java` | Company ka threshold fetch/save |
| `ExpenseRequestRepository.java` | Company/user ke expenses; review ke waqt row lock |
| `ApprovalActionRepository.java` | History save aur chronological fetch |

Ye interfaces `JpaRepository` extend karti hain. Spring Data implementation provide karta hai.
Hibernate SQL banata hai aur MySQL Connector/J driver database se communicate karta hai.

### `database/setup/DemoDataSeeder.java`: initial demo data

Startup par missing Alpha/Beta companies, demo users aur rules add karta hai.
Existing thresholds aur expenses reset nahi karta. Demo passwords BCrypt se hash hote hain.

### Connection settings

`backend/src/main/resources/application.properties` mein JDBC URL, username aur password ki
configuration hai. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables defaults ko
override kar sakte hain. Prepared Mac helper MySQL port 3307 use karta hai; default URL 3306 hai.

## 3. Login — `login/`

| File | Kaam |
| --- | --- |
| `AuthController.java` | `/api/auth/login`, `/me`, `/logout` HTTP endpoints |
| `AuthService.java` | Password verify, session user load, role check, logout |
| `dto/LoginRequestDto.java` | Login email/password ka validation |
| `dto/CurrentUserDto.java` | Browser ko safe user details; password hash nahi |

Login flow:

1. React email/password POST karta hai.
2. `AuthService` email se user load karta hai.
3. BCrypt `matches()` entered password ko stored hash se verify karta hai.
4. Login successful ho toh session ID rotate hoti hai aur `USER_ID` server session mein save hota hai.
5. Browser session cookie ke through subsequent requests identify karta hai.

JWT use nahi hua. Logout session invalidate karta hai. Default in-memory session server restart par
reset hota hai; database mein saved expenses rehte hain.

## 4. Password hashing — `security/`

**File:** `PasswordConfig.java`

`@Configuration` aur `@Bean` se ek shared `BCryptPasswordEncoder` provide hota hai.
Seeder `encode()` se hashes save karta hai aur login service `matches()` se verify karti hai.
Hash ko decrypt nahi karte. Ye full Spring Security filter-chain setup nahi hai.

## 5. Website ke API endpoints — `website/`

### `website/controller/`

- `ExpenseController.java`: expense create/list/detail/history/approve/reject requests.
- `RuleController.java`: current company's threshold read/update requests.

Controllers HTTP request ko Java DTO mein lete hain, validation trigger karte hain aur service
call karte hain. Actual HTML/React screens frontend folder mein hain.

### `website/dto/`

- `CreateExpenseRequestDto.java`: title, description, amount input.
- `ExpenseResponseDto.java`: expense data returned to the browser.
- `HistoryResponseDto.java`: history entry returned to the browser.
- `ReviewRequestDto.java`: approval comment or rejection reason.
- `UpdateRuleRequestDto.java`: Admin ka new threshold input.
- `RuleResponseDto.java`: current company name and threshold output.

DTOs Java records hain. Input DTO mein `@NotBlank`, `@Size`, `@Digits` jaise constraints hain.
Controller ka `@Valid` validation trigger karta hai.

### `website/exception/`

- `ApiException.java`: HTTP status aur readable business-error message.
- `ApiExceptionHandler.java`: exceptions ko consistent JSON responses mein convert karta hai.

400 invalid input; 401 login missing; 403 role forbidden; 404 missing/inaccessible request;
409 wrong/final stage. Unexpected errors ka generic message return hota hai.

## 6. Approval logic — `workflow/`

### `ExpenseService.java`

`createRequest()` ka order:

1. Employee role check.
2. User ki company ka rule load.
3. `amount.compareTo(threshold) > 0` se Finance requirement decide.
4. `requiresFinance` snapshot aur `PENDING_MANAGER` status save.
5. `SUBMITTED` history save.
6. Response DTO return.

Manager approval saved flag ke basis par Approved ya Pending Finance karta hai.
Finance approval final Approved karta hai. Rejection reason required hai.
Approved/Rejected requests final hain. Old requests current threshold dobara nahi padhti hain.

`@Transactional` status aur history writes ko ek transaction mein rakhta hai. Review repository
query row lock leti hai taaki same step par simultaneous decisions coordinate hon.

`listVisibleRequests()` Employee ko apni requests deta hai; doosre roles ko apni company ki.
`getHistory()` pehle visibility check karta hai. Backend permissions frontend buttons se independent hain.

### `RuleService.java`

Admin role check karke apni company ka threshold read/update karta hai.
Rule update future submissions ko affect karta hai.

## 7. React website — `frontend/src/`

| Location | Kaam |
| --- | --- |
| `main.jsx` | React root render aur CSS import |
| `App.jsx` | Current login load aur page routes |
| `api.js` | Fetch, JSON, session credentials aur API errors |
| `format.js` | INR/date formatting aur status labels |
| `pages/LoginPage.jsx` | Sign-in form aur demo accounts |
| `pages/DashboardPage.jsx` | Visible requests se counts aur quick actions |
| `pages/NewRequestPage.jsx` | Expense submission form |
| `pages/RequestsPage.jsx` | Request list aur status filter |
| `pages/RequestDetailPage.jsx` | Details, review form aur history |
| `pages/RuleSettingsPage.jsx` | Admin threshold form |
| `components/` | Shared layout, table aur status badge |
| `styles.css` | Base, login, layout, forms, tables aur responsive styles |

`useState` form/loading/error values rakhta hai. `useEffect` data load karta hai.
`onSubmit` handler mein `preventDefault()` default page reload rokta hai.
Vite `/api` requests ko backend port 8080 par forward karta hai.

## 8. Tests aur run instructions

Tests `backend/src/test/java/com/example/expenseapproval/` mein hain. JUnit aur Mockito use hue hain.
Service rules, session endpoints aur invalid inputs ke tests MySQL ke bina run hote hain.

First-run prerequisites aur commands ke liye root `README.md` padho.
Prepared Mac par `bash scripts/start-backend.sh`, aur alag terminal mein
`cd frontend && npm run dev` use karo. ZIP mein local `.tools` runtimes/database nahi hain;
doosre computer par README ke first-run steps follow karne honge.

## Padhne ka order

Main class → `PasswordConfig` → `AuthController` → `AuthService` → `ExpenseController`
→ `ExpenseService.createRequest()` → entity/repository → `review()` → DTO validation → exceptions.

Viva mein file ke liye teen baatein batao: **input kya hai, processing kya hai, output kya hai**.
