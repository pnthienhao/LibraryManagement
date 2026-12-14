-- Re-run from scratch: this script drops the old database.
USE master;
GO
IF DB_ID('LibraryManagement') IS NOT NULL
BEGIN
    ALTER DATABASE LibraryManagement SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE LibraryManagement;
END
GO
CREATE DATABASE LibraryManagement;
GO
USE LibraryManagement;
GO
CREATE TABLE tblUsers(
    userID    VARCHAR(20)   PRIMARY KEY,
    fullName  NVARCHAR(50)  NOT NULL,
    roleID    CHAR(2)       NOT NULL CHECK (roleID IN ('AD','MB')),  -- AD: librarian, MB: member
    password  VARCHAR(64)   NOT NULL,                                -- SHA-256 (hex)
    email     VARCHAR(100)  NULL,
    phone     VARCHAR(15)   NULL,
    status    BIT           NOT NULL DEFAULT 1,                      -- 0 = locked
    createdAt DATETIME      NOT NULL DEFAULT GETDATE()
);
CREATE TABLE tblCategories(
    id     INT IDENTITY PRIMARY KEY,
    name   NVARCHAR(30) NOT NULL UNIQUE,
    status BIT          NOT NULL DEFAULT 1
);
CREATE TABLE tblAuthors(
    id     INT IDENTITY PRIMARY KEY,
    name   NVARCHAR(50) NOT NULL UNIQUE,
    status BIT          NOT NULL DEFAULT 1
);
CREATE TABLE tblBooks(
    id         INT IDENTITY PRIMARY KEY,
    title      NVARCHAR(100) NOT NULL,
    authorID   INT           NOT NULL REFERENCES tblAuthors(id),
    categoryID INT           NOT NULL REFERENCES tblCategories(id),
    quantity   INT           NOT NULL CHECK (quantity BETWEEN 0 AND 999),  -- copies to LEND (available now)
    price      INT           NOT NULL CHECK (price >= 0),                  -- VND
    stock      INT           NOT NULL CHECK (stock BETWEEN 0 AND 999),     -- copies to SELL
    status     BIT           NOT NULL DEFAULT 1                            -- 0 = removed (soft delete)
);
CREATE TABLE tblLoans(
    id         INT IDENTITY PRIMARY KEY,
    userID     VARCHAR(20) NOT NULL REFERENCES tblUsers(userID),
    bookId     INT         NOT NULL REFERENCES tblBooks(id),
    borrowDate DATE        NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    dueDate    DATE        NOT NULL,
    returnDate DATE        NULL,
    renewCount INT         NOT NULL DEFAULT 0,
    fine       INT         NOT NULL DEFAULT 0,                             -- late fee (VND), set when returned
    finePaidDate DATE      NULL,                                           -- day the late fee was paid (NULL = not paid yet)
    CHECK (dueDate >= borrowDate)
);
CREATE UNIQUE INDEX UX_Loans_Active ON tblLoans(userID, bookId) WHERE returnDate IS NULL;
CREATE INDEX IX_Books_Title ON tblBooks(title);
CREATE TABLE tblOrders(
    id             INT IDENTITY PRIMARY KEY,
    userID         VARCHAR(20)  NOT NULL REFERENCES tblUsers(userID),
    orderDate      DATETIME     NOT NULL DEFAULT GETDATE(),
    total          BIGINT       NOT NULL,
    status         VARCHAR(10)  NOT NULL DEFAULT 'PENDING'
                   CHECK (status IN ('PENDING','CONFIRMED','COMPLETED','CANCELLED')),
    deliveryMethod VARCHAR(10)  NOT NULL DEFAULT 'PICKUP' CHECK (deliveryMethod IN ('PICKUP','DELIVERY')),
    address        NVARCHAR(200) NULL
);
CREATE TABLE tblOrderDetails(
    id       INT IDENTITY PRIMARY KEY,
    orderID  INT NOT NULL REFERENCES tblOrders(id),
    bookId   INT NOT NULL REFERENCES tblBooks(id),
    price    INT NOT NULL,                       -- price at the time of purchase
    quantity INT NOT NULL CHECK (quantity > 0)
);

-- ===================== sample data =====================
INSERT tblUsers(userID, fullName, roleID, password, email, phone) VALUES
('admin',  N'Hao Pham Nguyen Thien', 'AD', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','admin123'),  2), 'haopnt@fe.edu.vn',  NULL),
('member', N'An Tran',                'MB', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','member123'), 2), 'an@example.com',      '0901234567'),
('binz', N'Nguyen Su Bin',                'MB', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','binz123'),    2), 'binz@example.com',    NULL);

INSERT tblCategories(name) VALUES (N'Literature'),(N'Technology'),(N'History'),(N'Science'),(N'Other');
INSERT tblAuthors(name) VALUES (N'Tô Hoài'),(N'Paulo Coelho'),(N'Vũ Trọng Phụng'),(N'Robert C. Martin'),(N'Kathy Sierra'),
 (N'Joshua Bloch'),(N'Yuval Noah Harari'),(N'Jared Diamond'),(N'Stephen Hawking'),(N'Richard Dawkins'),(N'Carl Sagan'),(N'James Clear');

INSERT tblBooks(title, authorID, categoryID, quantity, price, stock) VALUES
(N'Dế Mèn phiêu lưu ký', 1, 1, 5,  52000, 20),
(N'Nhà giả kim',         2, 1, 5,  79000, 15),
(N'Số đỏ',               3, 1, 2,  65000,  8),
(N'Clean Code',          4, 2, 3, 389000,  3),
(N'Head First Java',     5, 2, 2, 420000,  2),
(N'Effective Java',      6, 2, 3, 465000,  5),
(N'Sapiens',             7, 3, 4, 189000, 12),
(N'Guns, Germs, and Steel', 8, 3, 2, 215000, 0),
(N'A Brief History of Time', 9, 4, 3, 135000, 9),
(N'The Selfish Gene',   10, 4, 2, 169000, 7),
(N'Cosmos',             11, 4, 5, 175000, 10),
(N'Atomic Habits',      12, 5, 7,  99000, 25);

-- loans: one overdue, one renewed, a few returned (one late, with a fine)
DECLARE @t DATE = CAST(GETDATE() AS DATE);
INSERT tblLoans(userID, bookId, borrowDate, dueDate, returnDate, renewCount, fine) VALUES
('member', 3, DATEADD(DAY,-20,@t), DATEADD(DAY, -6,@t), NULL,               0, 0),
('binz', 2, DATEADD(DAY,-10,@t), DATEADD(DAY,  4,@t), NULL,               0, 0),
('member', 6, DATEADD(DAY,-15,@t), DATEADD(DAY,  6,@t), NULL,               1, 0),
('member', 1, DATEADD(DAY,-40,@t), DATEADD(DAY,-26,@t), DATEADD(DAY,-30,@t), 0, 0),
('binz', 4, DATEADD(DAY,-50,@t), DATEADD(DAY,-36,@t), DATEADD(DAY,-30,@t), 0, 12000),
('member', 4, DATEADD(DAY,-70,@t), DATEADD(DAY,-56,@t), DATEADD(DAY,-60,@t), 0, 0);

-- a late return whose fee was already paid (the other late return above is still unpaid)
INSERT tblLoans(userID, bookId, borrowDate, dueDate, returnDate, renewCount, fine, finePaidDate) VALUES
('member', 7, DATEADD(DAY,-80,@t), DATEADD(DAY,-66,@t), DATEADD(DAY,-60,@t), 0, 12000, DATEADD(DAY,-58,@t));

-- orders spread over the last months so the dashboard chart has data
INSERT tblOrders(userID, orderDate, total, status, deliveryMethod, address) VALUES
('member', DATEADD(MONTH,-4,GETDATE()), 389000, 'COMPLETED', 'PICKUP',   NULL),
('member', DATEADD(MONTH,-3,GETDATE()), 347000, 'COMPLETED', 'DELIVERY', N'12 Nguyen Hue, District 1, Ho Chi Minh City'),
('binz', DATEADD(MONTH,-2,GETDATE()), 465000, 'COMPLETED', 'PICKUP',   NULL),
('member', DATEADD(MONTH,-1,GETDATE()), 373000, 'CONFIRMED', 'PICKUP',   NULL),
('binz', DATEADD(DAY,-3,GETDATE()),   420000, 'PENDING',   'DELIVERY', N'5 Tran Phu Street, Phan Thiet, Lam Dong');
INSERT tblOrderDetails(orderID, bookId, price, quantity) VALUES
(1, 4, 389000, 1),
(2, 2,  79000, 2), (2, 7, 189000, 1),
(3, 6, 465000, 1),
(4, 11, 175000, 1), (4, 12, 99000, 2),
(5, 5, 420000, 1);
