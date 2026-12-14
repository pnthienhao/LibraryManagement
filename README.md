# FPT University Library — Library & Bookstore

A website for a school library. Students can search for books, **borrow** them, or **buy** their own copy. Librarians manage books, categories, authors, users and orders, and get a dashboard with charts.

It is written in Java (Servlet/JSP) with a SQL Server database and no framework.

> This project is not affiliated with FPT University. The name and colors are only used as a theme.

## Table of contents

1. [Features](#features)

1. [How the app works](#how-the-app-works)

1. [Tech stack](#tech-stack)

1. [Architecture](#architecture)

1. [Database](#database)

1. [Getting started](#getting-started)

1. [Demo accounts and a quick tour](#demo-accounts-and-a-quick-tour)

1. [Business rules](#business-rules)

1. [Security notes](#security-notes)

1. [Project structure](#project-structure)

1. [Troubleshooting](#troubleshooting)

1. [Known limitations and roadmap](#known-limitations-and-roadmap)

1. [Credits](#credits)

1. [Author](#author)

## Features

**For everyone**

- Create an account, sign in, edit your profile (name, email, phone) and change your password.

- Search the catalog by title or author, filter by category and price range, show only books you can borrow or buy, and sort by newest, price or title. Results are paginated.

**For members (students)**

- **Borrow** books (up to 3 at a time, 14 days each), **renew** a loan once for 7 more days, and **return** books online. Overdue loans are flagged and late returns get a fee (2,000 ₫ per day). The fee is paid in **My loans** (online, simulated) or collected by the librarian at the desk. An overdue book or an unpaid fee blocks borrowing and renewing until it is cleared.

- **Buy** books: add to a shopping cart, change quantities, check out, choose **pick up at the library** or **home delivery**, and follow the order status (pending, confirmed, completed, cancelled).

- A member can cancel an order while it is still pending. The books go back in stock automatically.

- Checkout is a **demo**: "Pay now" always succeeds, "Cancel" leaves every book in the cart.

**For librarians (admin)**

- Add, edit and remove books (soft delete). Each book has its own author, category, price, and separate counts for copies to **lend** and copies to **sell**.

- Manage **categories** and **authors** on their own pages (add, rename, disable).

- Manage **users**: search members, lock and unlock accounts.

- Confirm, complete or cancel orders, and see every loan and order.
- Mark a late fee as collected when a member pays at the desk.

- **Dashboard** with revenue for the last 6 months, most borrowed books, overdue loans and books running low on stock (charts use Chart.js).

**Other details**

- Forms are checked on the server, and error messages are shown next to the field that has the problem. They travel in error objects (`UserError`, `BookError`, `OrderError`) as request attributes, not in the session.

- Borrowing, returning, renewing, checkout and cancelling an order are saved as a single step, so stock never goes wrong (no selling the same last copy twice).

- Permissions are checked on the server. A member cannot use librarian pages even by typing the address directly.

## How the app works

This part explains the whole flow in plain words, from the first click to the last page.

### The big picture

There are three kinds of people: a **visitor** (not signed in), a **member** (a student) and a **librarian**. Everyone starts at the sign-in page.

```mermaid
flowchart TD
    V["Visitor"] --> L["Sign-in page"]
    V --> R["Create account page"]
    R --> L
    L -->|"valid account"| C["Catalog (home page)"]
    C --> LN["My loans"]
    C --> CT["Cart"]
    CT --> CK["Checkout"]
    CK --> O["My orders"]
    C --> P["Profile"]
    C -.->|"librarian only"| AD["Dashboard, Users, Categories, Authors, book form"]
```

### 1. Getting in

1. A visitor opens the site and sees the **sign-in page**. A new person taps **Create an account**, picks a username, enters a full name and a password (email and phone are optional), and is sent back to sign-in.

1. After signing in, everyone lands on the **catalog**, which is the home page. It greets you by the time of day, for example "Good morning, An Tran".

1. A locked account cannot sign in. It sees a message asking to contact the librarian.

1. The name in the top bar opens the **profile**, where you can change your details and your password. **Log out** ends the session.

### 2. Finding a book

- Type in the search box (title or author), tap a **category tile**, or use the bar under the tiles to sort, set a price range, or show only books you can borrow or buy.

- Every book is a card with its cover, title, author, price (or "Not for sale right now") and how many copies can be borrowed or bought.

- Results come 8 per page. Whatever you do on the page (borrow, add to cart, edit a book...) brings you back to the same search and the same page.

### 3. Borrowing a book (member)

1. Tap **Borrow** on a book that has copies to lend. You can hold at most 3 books at a time and not the same book twice.

1. The book appears in **My loans** with its due date, 14 days from today.

1. Before the due date you can tap **Renew** once to get 7 more days.

1. Tap **Return** when you are done. If you are late, a fee of 2,000 ₫ per late day is fixed at that moment and shown in the list.
5. A late fee must be paid before you can borrow or renew again. Tap **Pay fee** in the list (the payment is simulated), or the librarian marks it as collected when you pay at the desk. While a book is overdue, or a fee is unpaid, **Borrow** and **Renew** are refused with a message that says why.

```mermaid
flowchart LR
    A["Borrow"] --> B["On loan for 14 days"]
    B -->|"Renew once, +7 days"| B
    B -->|"Return on time"| C["Returned, no fee"]
    B -->|"Return after the due date"| D["Returned, 2,000 per late day"]
```

### 4. Buying a book (member)

1. Tap **Add to cart** on a book that is in stock. The cart badge in the top bar counts your items.

1. In the **Cart** you can change quantities or remove books. The cart lives in your session, so it stays until you pay or sign out. A quantity above the copies in stock is refused (the cart keeps its old number), each line shows how many are in stock, and **Checkout** stays locked while any line asks for more than that.

1. **Checkout** shows the order and asks how you want to get the books: **pick up at the library** or **home delivery** (an address is needed).

1. **Cancel** takes you back to the cart with every book still inside. **Pay now** is simulated and always succeeds: the stock is reduced, the cart is emptied and the order is created as **Pending**.

1. The librarian confirms the order and later marks it completed. A member can cancel while it is still pending. Cancelling puts the books back in stock.

```mermaid
stateDiagram-v2
    [*] --> PENDING: member pays
    PENDING --> CONFIRMED: librarian confirms
    CONFIRMED --> COMPLETED: librarian marks completed
    PENDING --> CANCELLED: member or librarian cancels
    CONFIRMED --> CANCELLED: librarian cancels
    COMPLETED --> [*]
    CANCELLED --> [*]
```

### 5. The librarian's day

- **Dashboard:** revenue of the last 6 months, most borrowed books, overdue loans and books that are running low.

- **Orders:** confirm new orders, mark them completed, or cancel them.

- **Loans:** see every loan and return a book for a member.

- **Books:** add, edit or remove books from the catalog. A book needs an author and a category from the lists, copies to lend, copies to sell and a price.

- **Categories and Authors:** add, rename or disable them. An item that active books still use cannot be disabled.

- **Users:** search members and lock or unlock an account.

### 6. What happens when you click a button

Every click goes to one single door, `MainController`, with an `action` such as `Borrow` or `Pay`. It checks that you are signed in and allowed to do that, then hands the job to the right controller. The controller asks the DAO to talk to the database, puts the result in the request, and a JSP draws the page.

```mermaid
sequenceDiagram
    actor M as Member
    participant MC as MainController
    participant BC as BorrowController
    participant DAO as LoanDao and SQL Server
    participant SC as SearchBookController
    participant JSP as search.jsp
    M->>MC: Borrow (book id)
    MC->>MC: signed in? member?
    MC->>BC: forward
    BC->>DAO: borrow(member, book)
    DAO-->>BC: ok, or the reason it was refused
    BC->>SC: forward with a message
    SC->>JSP: the same catalog page
    JSP-->>M: page with a green or red message
```

- A **green box** means success. A **red box** means the action was refused (for example "You can borrow at most 3 books at a time").

- On forms, each wrong field gets its own message under it. These messages travel in small error objects (`UserError`, `BookError`, `OrderError`), not in the session.

- If something unexpected breaks, the error is written to the server log and the user sees a short, friendly message.

- Typing a controller address such as `/SaveBookController` in the browser returns 404, and a member who types a librarian address is sent back to the catalog with a message.

### Page map

| Page | Who | What it is for |
| --- | --- | --- |
| `login.jsp` | visitor | sign in |
| `register.jsp` | visitor | create a member account |
| `search.jsp` | signed in | catalog: search, categories, filters, borrow and add to cart |
| `loans.jsp` | signed in | loans, renew, return, late fees |
| `cart.jsp`, `checkout.jsp` | member | cart, then delivery choice and payment |
| `orders.jsp` | signed in | order history and status buttons |
| `profile.jsp` | signed in | own details and password |
| `bookform.jsp` | librarian | add or edit a book |
| `users.jsp` | librarian | list members, lock or unlock |
| `lookups.jsp` | librarian | manage categories or authors |
| `dashboard.jsp` | librarian | statistics and charts |
| `welcome.jsp`, `filterfields.jsp` | shared pieces | header with messages, and the hidden fields that keep the catalog filter |

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Java 8+ |
| Web | Servlet 4.0 (`javax.servlet`), JSP 2.3, JSTL 1.2 |
| Server | Apache Tomcat 9 |
| Database | Microsoft SQL Server, JDBC (`sqljdbc4.jar`) |
| UI | Bootstrap 3 + custom CSS, Be Vietnam Pro and Noto Serif fonts, Chart.js 4 for the dashboard (all bundled, see below) |
| IDE / build | NetBeans (Ant project) |

> **Works offline.** Fonts, Bootstrap and Chart.js are copied into `web/styles` and `web/scripts`, so the site needs no internet connection.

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
| --- | --- | --- | --- |
| `Login` | `LoginController` | visitor | create session (locked accounts are refused) |
| `Register` | `RegisterController` | visitor | create a member account |
| `Logout` | `LogoutController` | logged in | destroy session |
| `Profile`, `UpdateProfile`, `ChangePassword` | `ProfileController` | logged in | show or edit own profile, change password |
| `Search` | `SearchBookController` | logged in | catalog with search, category, price, availability, sort, page |
| `Loans` | `LoanListController` | logged in | own loans (admin: all loans) |
| `Borrow` | `BorrowController` | member | borrow one copy |
| `Renew` | `RenewController` | member | extend a loan by 7 days (once) |
| `Return` | `ReturnController` | logged in | return a loan and fix the late fee |
| `PayFine` | `PayFineController` | logged in | member pays their own late fee (simulated), librarian marks any fee as collected |
| `AddToCart` | `AddToCartController` | member | add one copy to the cart |
| `UpdateCart` | `UpdateCartController` | member | change quantity or remove |
| `Cart` | `ViewCartController` | member | show the cart |
| `Checkout` | `CheckoutController` | member | review the order and pick pickup or delivery |
| `Pay` | `PayController` | member | create the order (payment simulated) |
| `Orders` | `OrderListController` | logged in | own orders (admin: all orders) |
| `OrderStatus` | `OrderStatusController` | logged in | confirm, complete or cancel (the DAO checks who may do what) |
| `NewBook`, `Edit` | `EditBookController` | admin | open the book form |
| `Save` | `SaveBookController` | admin | validate, insert or update |
| `Delete` | `DeleteBookController` | admin | soft-delete a book |
| `Users`, `ToggleUser` | `UserListController` | admin | list members, lock or unlock |
| `Lookup`, `LookupSave`, `LookupToggle` | `LookupController` | admin | manage categories or authors (`type=category` or `type=author`) |
| `Dashboard` | `DashboardController` | admin | statistics and charts |

### Catalog filter

All search, filter, sort and page values live in one `BookFilter` object, sent to the JSP as the `FILTER` attribute. Forms keep it with a small shared fragment (`filterfields.jsp`), so after borrowing, adding to cart, editing or deleting you land on the same page of the same search. The sort key is checked against a whitelist and never put into SQL directly.

### Shopping cart

`Cart` wraps a `HashMap<Integer, CartItem>` (book id → item), stored in the session. It is created as a `LinkedHashMap`, which is a `HashMap` that keeps insertion order, so items appear in the order they were added.

## Database

Script: [`sql/LibraryManagement.sql`](sql/LibraryManagement.sql) (creates the database, tables, indexes and sample data, including a few loans and orders so the dashboard has something to show).

```mermaid
erDiagram
    tblUsers ||--o{ tblLoans : borrows
    tblUsers ||--o{ tblOrders : places
    tblCategories ||--o{ tblBooks : groups
    tblAuthors ||--o{ tblBooks : writes
    tblBooks ||--o{ tblLoans : "is lent in"
    tblBooks ||--o{ tblOrderDetails : "is sold in"
    tblOrders ||--|{ tblOrderDetails : contains
```

| Table | Purpose | Notes |
| --- | --- | --- |
| `tblUsers` | accounts | `roleID` is `AD` (librarian) or `MB` (member); SHA-256 password; email, phone; `status = 0` means locked |
| `tblCategories`, `tblAuthors` | lookup lists | unique names; `status = 0` means disabled |
| `tblBooks` | catalog | `authorID`, `categoryID`; `quantity` = copies to lend, `stock` = copies to sell, `price` in VND, `status = 0` means removed |
| `tblLoans` | borrow history | `returnDate IS NULL` means still borrowed; `renewCount`; `fine` is fixed when the book is returned; `finePaidDate` stays empty until the fee is paid |
| `tblOrders` | purchases | `status` (PENDING, CONFIRMED, COMPLETED, CANCELLED), `deliveryMethod` (PICKUP, DELIVERY), `address` |
| `tblOrderDetails` | order lines | keeps the price at purchase time |

Important constraints:

- `UX_Loans_Active` is a **unique filtered index** on `(userID, bookId) WHERE returnDate IS NULL`: a member can never hold two active loans of the same book, even with concurrent requests.

- `CHECK` constraints keep quantities, prices, roles and order statuses valid; foreign keys protect history.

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

1. **Create the database.** Open `sql/LibraryManagement.sql` in SQL Server Management Studio and run the whole script.

   > The script **drops and recreates** the `LibraryManagement` database. Do not run it again if you want to keep your data.

1. **Configure the connection** in `src/java/lms/utils/DbUtils.java`:

   ```java
   private static final String DB_NAME = "LibraryManagement";
   private static final String DB_USER_NAME = "SA";
   private static final String DB_PASSWORD = "12345";
   ```

1. **Open the project** in NetBeans (File → Open Project → `LibraryManagement`). Make sure `lib/sqljdbc4.jar` and the JSTL library are in the project's Libraries.

1. **Run** the project with Tomcat 9, then open:

   ```
   http://localhost:8080/LibraryManagement/login.jsp
   ```

   The context path comes from `web/META-INF/context.xml`.

## Demo accounts and a quick tour

| Username | Password | Role |
| --- | --- | --- |
| `admin` | `admin123` | Librarian |
| `member` | `member123` | Member (has an overdue loan and a renewed loan) |
| `binz` | `binz123` | Member (has an unpaid late fee) |

You can also create your own account on the **Create an account** page.

**Member tour:** sign in as `member` → open **My loans** and see the overdue book and its growing late fee → **Return** it (the fee is fixed) → notice that the loan which was already renewed has no **Renew** button anymore → in the catalog try the **sort** and **price** filters → **Add to cart** two books → **Checkout**, pick **Home delivery**, try leaving the address empty → **Cancel** (items stay in the cart) → checkout again and **Pay now** → in **My orders** cancel the new pending order and watch the stock come back.Then sign in as `binz` and try to borrow a book: it is refused until the unpaid late fee is paid in **My loans**.

**Librarian tour:** sign in as `admin` → open the **Dashboard** → **Orders**: confirm the pending order, then mark the confirmed ones completed → **Users**: lock `binz` and try to sign in as that user → **Categories** and **Authors**: add one, rename one, try to disable one that books still use → **Add a book** using the new author and category.

### Adding another user by SQL

`userID` is the primary key, so every account needs a **unique** username (max 20 characters):

```sql
INSERT tblUsers(userID, fullName, roleID, password) VALUES
('newuser', N'New User', 'MB', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','your-password'), 2));
```

## Business rules

| Rule | Value |
| --- | --- |
| Max active loans per member | 3 |
| Loan period | 14 days |
| Renewal | once, +7 days, not allowed after the due date |
| Late fee | 2,000 ₫ per day, fixed when the book is returned |
| Paying a late fee | the member pays online (simulated) or the librarian marks it as collected |
| Overdue book or unpaid fee | the member cannot borrow or renew until both are cleared |
| Same book borrowed twice at once | not allowed |
| Page size | 8 books |
| Book title length | up to 100 characters |
| Copies to lend / to sell | 0 to 999 |
| Price | 0 to 10,000,000 VND |
| Price filter in the catalog | "from" and "to" are optional (blank = no limit), whole numbers from 0 to 10,000,000, and "from" cannot be higher than "to" |
| Cart quantity | a whole number of 1 or more, up to the copies in stock (use Remove to delete a line) |
| Duplicate book | same title + same author is rejected |
| Remove a book | refused while any copy is still borrowed |
| Disable a category or author | refused while active books use it |
| Username | 4 to 20 letters, digits or underscores, unique |
| Password | 6 to 50 characters |
| Home delivery | needs an address of 10 to 200 characters |
| Order flow | pending → confirmed → completed; cancel allowed while pending or confirmed (librarian) or pending (member) |
| Locking | only members can be locked |
| Librarians | cannot borrow or use the cart |
| "Running low" on the dashboard | 3 or fewer copies left to sell |
| Revenue on the dashboard | confirmed and completed orders only |

**Checkout** runs in one transaction. For every cart line it executes an atomic `UPDATE tblBooks SET stock = stock - ? ... WHERE stock >= ?` that also returns the current price (`OUTPUT inserted.price`). If any book is short, the whole order is rolled back and the cart is left untouched. Prices always come from the database, never from the cart. **Cancelling** an order locks the order row, checks the move is allowed, and puts every book back in stock in the same transaction.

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
│   ├── controllers/                  # MainController, BaseController, 23 sub-controllers, AccessFilter
│   ├── model/                        # Dao + Dto classes, error objects, Cart, CartItem, BookFilter
│   └── utils/                        # DbUtils, PasswordUtils
└── web/
    ├── images/
    │   └── Logo_FPT_Education.png    # school logo shown in the header and on the sign-in page
    ├── login.jsp, register.jsp       # public pages
    ├── welcome.jsp                   # shared header + flash messages
    ├── filterfields.jsp              # hidden fields that keep the catalog filter
    ├── search.jsp, bookform.jsp      # catalog and book form
    ├── loans.jsp                     # loans, renew, late fee
    ├── cart.jsp, checkout.jsp        # shopping cart and checkout
    ├── orders.jsp                    # order history and status buttons
    ├── profile.jsp                   # profile and password
    ├── users.jsp, lookups.jsp        # librarian: users, categories and authors
    ├── dashboard.jsp                 # librarian: statistics
    ├── styles/                       # library.css, fonts.css, fonts/ (woff2 files) + Bootstrap 3
    ├── scripts/                      # Chart.js and Bootstrap scripts
    ├── fonts/                        # Bootstrap glyphicons
    └── WEB-INF/web.xml
```

## Troubleshooting

| Problem | Fix |
| --- | --- |
| `Cannot insert duplicate key ... tblUsers` | Two users share the same `userID`. Usernames must be unique. |
| Login or any page shows a connection error | Check SQL Server is running, TCP/IP is enabled on port 1433, SQL authentication is on, and `DbUtils` has the right user and password. |
| `The driver could not establish a secure connection` | The old `sqljdbc4.jar` cannot talk TLS to newer SQL Server versions. Switch to Microsoft's current `mssql-jdbc` driver and append `;encrypt=false;trustServerCertificate=true` to the URL in `DbUtils`. |
| Vietnamese text looks broken | Make sure the file encoding is UTF-8 in NetBeans and that you ran the script as-is (it uses `NVARCHAR` and `N'...'`). |
| `JasperException ... Failed to parse the expression` | In EL, words such as `empty`, `not`, `div`, `mod`, `and`, `or` are reserved and cannot be used as property names after a dot. |
| `ClassNotFoundException` for `javax.servlet` | You are running on Tomcat 10 or newer. Use Tomcat 9. |
| Opening a controller URL returns 404 | By design. Everything goes through `MainController?action=...`. |
| `Invalid column name 'finePaidDate'` | The database was created before late fees could be paid. Run `ALTER TABLE tblLoans ADD finePaidDate DATE NULL;`, or re-run the whole script (it recreates the database). |
| A locked member is still signed in | Locking blocks the next sign-in. A session that is already open stays valid until it ends. |

## Known limitations and roadmap

- Passwords use unsalted SHA-256. A production system should use BCrypt or Argon2.

- There are no CSRF tokens.

- Payment is simulated; there is no real gateway.

- Because messages travel in the request, actions use `forward`, so refreshing a result page re-sends the last POST. Duplicate borrows are blocked by the unique index, a second checkout finds an empty cart, and a repeated status change is refused by the order flow.

- A book has exactly one author, and the late-fee rate and loan limits are constants in `LoanDao`.

- Book covers are generated with CSS; there is no image upload.

Ideas for next steps: book cover upload, reservations (a waiting list for books that are out), fines that must be paid before borrowing again, email notifications, an activity log, unit tests for the DAO layer, and a Maven or Docker setup.

## Credits

Be Vietnam Pro and Noto Serif (SIL Open Font License), Chart.js (MIT), Bootstrap 3 (MIT). The font and chart files are bundled in the project so nothing is loaded from the internet.

## Author

Hao Pham Nguyen Thien