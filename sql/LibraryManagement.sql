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
    userID   VARCHAR(20)  PRIMARY KEY,
    fullName NVARCHAR(50) NOT NULL,
    roleID   CHAR(2)      NOT NULL CHECK (roleID IN ('AD','MB')),  -- AD: librarian, MB: member
    password VARCHAR(64)  NOT NULL,                                -- SHA-256 (hex)
    status   BIT          NOT NULL DEFAULT 1
);
CREATE TABLE tblBooks(
    id       INT IDENTITY PRIMARY KEY,
    title    NVARCHAR(100) NOT NULL,
    author   NVARCHAR(50)  NOT NULL,
    category NVARCHAR(30)  NOT NULL,
    quantity INT           NOT NULL CHECK (quantity BETWEEN 0 AND 999),  -- copies to LEND (available now)
    price    INT           NOT NULL CHECK (price >= 0),                  -- VND
    stock    INT           NOT NULL CHECK (stock BETWEEN 0 AND 999),     -- copies to SELL
    status   BIT           NOT NULL DEFAULT 1                            -- 0 = removed (soft delete)
);
CREATE TABLE tblLoans(
    id         INT IDENTITY PRIMARY KEY,
    userID     VARCHAR(20) NOT NULL REFERENCES tblUsers(userID),
    bookId     INT         NOT NULL REFERENCES tblBooks(id),
    borrowDate DATE        NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    dueDate    DATE        NOT NULL,
    returnDate DATE        NULL,
    CHECK (dueDate >= borrowDate)
);
CREATE UNIQUE INDEX UX_Loans_Active ON tblLoans(userID, bookId) WHERE returnDate IS NULL;
CREATE INDEX IX_Books_Title ON tblBooks(title);
CREATE TABLE tblOrders(
    id        INT IDENTITY PRIMARY KEY,
    userID    VARCHAR(20) NOT NULL REFERENCES tblUsers(userID),
    orderDate DATETIME    NOT NULL DEFAULT GETDATE(),
    total     BIGINT      NOT NULL
);
CREATE TABLE tblOrderDetails(
    id       INT IDENTITY PRIMARY KEY,
    orderID  INT NOT NULL REFERENCES tblOrders(id),
    bookId   INT NOT NULL REFERENCES tblBooks(id),
    price    INT NOT NULL,                       -- price at the time of purchase
    quantity INT NOT NULL CHECK (quantity > 0)
);

INSERT tblUsers VALUES
('admin',  N'Lan Nguyen (Librarian)', 'AD', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','admin123'),  2), 1),
('member', N'An Tran',                'MB', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','member123'), 2), 1),
('tiendo', N'Tien Do',                'MB', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','tiendo'), 2), 1);
INSERT tblBooks(title, author, category, quantity, price, stock) VALUES
(N'Dế Mèn phiêu lưu ký', N'Tô Hoài', N'Literature', 5, 52000, 20),
(N'Nhà giả kim', N'Paulo Coelho', N'Literature', 6, 79000, 15),
(N'Số đỏ', N'Vũ Trọng Phụng', N'Literature', 3, 65000, 8),
(N'Clean Code', N'Robert C. Martin', N'Technology', 3, 389000, 6),
(N'Head First Java', N'Kathy Sierra', N'Technology', 2, 420000, 4),
(N'Effective Java', N'Joshua Bloch', N'Technology', 4, 465000, 5),
(N'Sapiens', N'Yuval Noah Harari', N'History', 4, 189000, 12),
(N'Guns, Germs, and Steel', N'Jared Diamond', N'History', 2, 215000, 0),
(N'A Brief History of Time', N'Stephen Hawking', N'Science', 3, 135000, 9),
(N'The Selfish Gene', N'Richard Dawkins', N'Science', 2, 169000, 7),
(N'Cosmos', N'Carl Sagan', N'Science', 5, 175000, 10),
(N'Atomic Habits', N'James Clear', N'Other', 7, 99000, 25);
