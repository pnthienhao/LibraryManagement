-- Run this on an EXISTING LibraryManagement database to add late-fee payments without losing any data.
-- (If you prefer a fresh start, run LibraryManagement.sql instead: it recreates the whole database.)
USE LibraryManagement;
GO
IF COL_LENGTH('tblLoans', 'finePaidDate') IS NULL
    ALTER TABLE tblLoans ADD finePaidDate DATE NULL;   -- NULL = the late fee is not paid yet
GO
