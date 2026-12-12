# FPT University Library — Library & Bookstore

A website for a school library. Students can search for books, **borrow** them, or **buy** their own copy. Librarians can add, edit and remove books and see all loans and orders.

It is written in Java (Servlet/JSP) with a SQL Server database and no framework.

> This project is not affiliated with FPT University. The name and colors are only used as a theme.

<!-- Add screenshots to docs/screenshots/ and uncomment:
![Login](docs/screenshots/login.png)
![Catalog](docs/screenshots/catalog.png)
![Cart](docs/screenshots/cart.png)
-->

## Table of contents

1. [Features](#features)
2. [Tech stack](#tech-stack)
3. [Architecture](#architecture)
4. [Database](#database)
5. [Getting started](#getting-started)
6. [Demo accounts and a quick tour](#demo-accounts-and-a-quick-tour)
7. [Business rules](#business-rules)
8. [Security notes](#security-notes)
9. [Project structure](#project-structure)
10. [Troubleshooting](#troubleshooting)
11. [Known limitations and roadmap](#known-limitations-and-roadmap)
12. [Author](#author)

## Features

**For members (students)**

- Sign in, search the catalog by title or author, filter by category, paginated results.
- **Borrow** books (up to 3 at a time, 14 days each) and **return** them online. Overdue loans are flagged.
- **Buy** books: add to a shopping cart, change quantities, check out, and review past orders.
- Checkout is a **demo**: "Pay now" always succeeds, "Cancel" leaves every book in the cart.

**For librarians (admin)**

- Add, edit and remove books (soft delete). Each book has separate counts for copies to **lend** and copies to **sell**, plus a price.
- See every loan and every order across all members.

**Other details**

- Forms are checked on the server, and error messages are shown next to the field that has the problem.
- Borrowing, returning and checkout are saved as a single step, so stock never goes wrong (no selling the same last copy twice).
- Permissions are checked on the server. A member cannot use librarian pages even by typing the address directly.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 8+ |
| Web | Servlet 4.0 (`javax.servlet`), JSP 2.3, JSTL 1.2 |
| Server | Apache Tomcat 9 |
| Database | Microsoft SQL Server, JDBC (`sqljdbc4.jar`) |
| UI | Bootstrap 3 + custom CSS (`Be Vietnam Pro`, `Noto Serif` from Google Fonts) |
| IDE / build | NetBeans (Ant project) |

> The code uses `javax.servlet`, so it needs **Tomcat 9**. Tomcat 10+ uses `jakarta.servlet` and would require renaming the imports.

## Architecture

The app uses the MVC pattern with a **front controller**.

```mermaid
flowchart LR
    B[Browser] -->|"MainController?action=..."| F[AccessFilter]
    F --> M["MainController<br/>role check + dispatch"]
    M -->|forward| C["Sub-controller<br/>extends BaseController"]
    C --> D[Dao classes] --> DB[(SQL Server)]
    C -->|forward| J[JSP view]
```

- **`MainController`** reads the `action` parameter, checks the user's role, and forwards to the right sub-controller. It also sets UTF-8 before reading any parameter.
- **`BaseController`** is the shared skeleton of every sub-controller: it runs `handle()`, logs exceptions, and always forwards to the returned URL.
- **Sub-controllers** (`LoginController`, `SearchBookController`, `BorrowController`, ...) hold one use case each.
- **DAO / DTO**: `BookDao`, `LoanDao`, `OrderDao`, `UserDao` talk to SQL Server with `PreparedStatement` and try-with-resources. DTOs are plain serializable beans.
- **`AccessFilter`** runs only for direct requests: JSPs require a logged-in user, and typing `/SaveBookController` in the address bar returns 404 (forwards from `MainController` skip the filter).
- **Views** are JSP + JSTL. `welcome.jsp` is the shared header and flash-message area.

### Actions

| `action` | Controller | Who | Result |
|---|---|---|---|
| `Login` | `LoginController` | everyone | create session, go to catalog |
| `Logout` | `LogoutController` | logged in | destroy session |
| `Search` | `SearchBookController` | logged in | catalog with keyword, category, page |
| `Loans` | `LoanListController` | logged in | own loans (admin: all loans) |
| `Borrow` | `BorrowController` | member | borrow one copy |
| `Return` | `ReturnController` | logged in | return a loan (member: own only) |
| `NewBook` / `Edit` | `EditBookController` | admin | open the book form |
| `Save` | `SaveBookController` | admin | validate, insert or update |
| `Delete` | `DeleteBookController` | admin | soft-delete a book |
| `AddToCart` | `AddToCartController` | member | add one copy to the cart |
| `UpdateCart` | `UpdateCartController` | member | change quantity or remove |
| `Cart` | `ViewCartController` | member | show the cart |
| `Checkout` | `CheckoutController` | member | review the order |
| `Pay` | `PayController` | member | create the order (payment simulated) |
| `Orders` | `OrderListController` | logged in | own orders (admin: all orders) |

### Shopping cart

`Cart` wraps a `HashMap<Integer, CartItem>` (book id → item), stored in the session. It is created as a `LinkedHashMap`, which is a `HashMap` that keeps insertion order, so items appear in the order they were added.

## Database

Script: [`sql/LibraryManagement.sql`](sql/LibraryManagement.sql) (creates the database, tables, indexes and sample data).

```mermaid
erDiagram
    tblUsers ||--o{ tblLoans : borrows
    tblUsers ||--o{ tblOrders : places
    tblBooks ||--o{ tblLoans : "is lent in"
    tblBooks ||--o{ tblOrderDetails : "is sold in"
    tblOrders ||--|{ tblOrderDetails : contains
```

| Table | Purpose | Notes |
|---|---|---|
| `tblUsers` | accounts | `roleID` is `AD` (librarian) or `MB` (member); password is a SHA-256 hex string |
| `tblBooks` | catalog | `quantity` = copies to lend, `stock` = copies to sell, `price` in VND, `status = 0` means removed |
| `tblLoans` | borrow history | `returnDate IS NULL` means still borrowed |
| `tblOrders` | purchases | one row per checkout |
| `tblOrderDetails` | order lines | keeps the price at purchase time |

Important constraints:

- `UX_Loans_Active` is a **unique filtered index** on `(userID, bookId) WHERE returnDate IS NULL`: a member can never hold two active loans of the same book, even with concurrent requests.
- `CHECK` constraints keep quantities and prices valid; foreign keys protect history.

## Getting started

### Prerequisites

- JDK 8 or newer
- Apache Tomcat 9
- Microsoft SQL Server (Express is fine) with **TCP/IP enabled on port 1433** and **SQL Server authentication** (mixed mode) turned on
- NetBeans (the project is a NetBeans Ant project)

### Steps

1. **Clone** the repository.
   ```bash
   git clone https://github.com/pnthienhao/LibraryManagement.git
   ```
2. **Create the database.** Open `sql/LibraryManagement.sql` in SQL Server Management Studio and run the whole script.
   > The script **drops and recreates** the `LibraryManagement` database. Do not run it again if you want to keep your data.
3. **Configure the connection** in `src/java/lms/utils/DbUtils.java`:
   ```java
   private static final String DB_NAME = "LibraryManagement";
   private static final String DB_USER_NAME = "SA";
   private static final String DB_PASSWORD = "12345";
   ```
4. **Open the project** in NetBeans (File → Open Project → `LibraryManagement`). Make sure `lib/sqljdbc4.jar` and the JSTL library are in the project's Libraries.
5. **Run** the project with Tomcat 9, then open:
   ```
   http://localhost:8080/LibraryManagement/login.jsp
   ```
   The context path comes from `web/META-INF/context.xml`.

## Demo accounts and a quick tour

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Librarian |
| `member` | `member123` | Member |

**Member tour:** sign in as `member` → search "java" → click **Borrow** on a book → open **My loans** and **Return** it → click **Add to cart** on two books → open the **Cart**, change a quantity → **Checkout** → try **Cancel** (items stay in the cart) → checkout again and **Pay now** → see the order under **My orders**.

**Librarian tour:** sign in as `admin` → **Add a book** (try leaving fields empty to see validation) → edit it → look at **All loans** and **All orders** → remove a book.

### Adding another user

`userID` is the primary key, so every account needs a **unique** username (max 20 characters):

```sql
INSERT tblUsers VALUES
('tiendo', N'Tien Do', 'MB', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','your-password'), 2), 1);
```

## Business rules

| Rule | Value |
|---|---|
| Max active loans per member | 3 |
| Loan period | 14 days |
| Same book borrowed twice at once | not allowed |
| Page size | 8 books |
| Book title / author length | up to 100 / 50 characters |
| Copies to lend / to sell | 0 to 999 |
| Price | 0 to 10,000,000 VND |
| Duplicate book | same title + author is rejected |
| Remove a book | refused while any copy is still borrowed |
| Librarians | cannot borrow or use the cart |

**Checkout** runs in one transaction. For every cart line it executes an atomic `UPDATE tblBooks SET stock = stock - ? ... WHERE stock >= ?` that also returns the current price (`OUTPUT inserted.price`). If any book is short, the whole order is rolled back and the cart is left untouched. Prices always come from the database, never from the cart.

## Security notes

- All SQL uses `PreparedStatement` (no string concatenation of user input; the only concatenated values are integer ids).
- User-supplied text is escaped with `<c:out>` in JSPs (XSS).
- A new session is created at login (prevents session fixation).
- Passwords are stored as SHA-256 hashes.
- Every state-changing action is a POST form, and roles are enforced in `MainController`.
- Sub-controllers and JSPs are protected from direct access by `AccessFilter`.

## Project structure

```
LibraryManagement/
├── sql/LibraryManagement.sql         # schema + sample data
├── lib/sqljdbc4.jar                  # SQL Server JDBC driver
├── nbproject/, build.xml             # NetBeans Ant project files
├── src/java/lms/
│   ├── controllers/                  # MainController, BaseController, 15 sub-controllers, AccessFilter
│   ├── model/                        # Dao + Dto + error objects (UserError, BookError), Cart, CartItem
│   └── utils/                        # DbUtils, PasswordUtils
└── web/
    ├── login.jsp                     # sign-in page with library intro
    ├── welcome.jsp                   # shared header + flash messages
    ├── search.jsp                    # catalog (book cards, filters, pagination)
    ├── bookform.jsp                  # add / edit book (admin)
    ├── loans.jsp                     # loans
    ├── cart.jsp, checkout.jsp        # shopping cart and checkout
    ├── orders.jsp                    # order history
    ├── styles/                       # library.css + Bootstrap 3
    ├── scripts/, fonts/              # Bootstrap assets
    └── WEB-INF/web.xml
```

## Troubleshooting

| Problem | Fix |
|---|---|
| `Cannot insert duplicate key ... tblUsers` | Two users share the same `userID`. Usernames must be unique. |
| Login or any page shows a connection error | Check SQL Server is running, TCP/IP is enabled on port 1433, SQL authentication is on, and `DbUtils` has the right user and password. |
| `The driver could not establish a secure connection` | The old `sqljdbc4.jar` cannot talk TLS to newer SQL Server versions. Switch to Microsoft's current `mssql-jdbc` driver and append `;encrypt=false;trustServerCertificate=true` to the URL in `DbUtils`. |
| Vietnamese text looks broken | Make sure the file encoding is UTF-8 in NetBeans and that you ran the script as-is (it uses `NVARCHAR` and `N'...'`). |
| `JasperException ... Failed to parse the expression` | In EL, words such as `empty`, `not`, `div`, `mod`, `and`, `or` are reserved and cannot be used as property names after a dot. |
| `ClassNotFoundException` for `javax.servlet` | You are running on Tomcat 10 or newer. Use Tomcat 9. |
| Opening a controller URL returns 404 | By design. Everything goes through `MainController?action=...`. |

## Known limitations and roadmap

- Passwords use unsalted SHA-256. A production system should use BCrypt or Argon2.
- There are no CSRF tokens.
- Payment is simulated; there is no real gateway.
- Because messages travel in the request, actions use `forward`, so refreshing a result page re-sends the last POST. Duplicate borrows are blocked by the unique index, and a second checkout finds an empty cart.
- Book covers are generated with CSS; there is no image upload.

Ideas for next steps: user registration and profile page, password change, book cover upload, loan renewal and fines, admin dashboard with statistics, unit tests for the DAO layer, and a Maven or Docker setup.

## Author

Hao Pham Nguyen Thien
