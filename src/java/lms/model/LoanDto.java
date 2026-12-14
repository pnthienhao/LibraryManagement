package lms.model;

import java.io.Serializable;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LoanDto implements Serializable {

    private int id;
    private String userID;
    private String bookTitle;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
    private int renewCount;
    private int fine; // stored when the book is returned
    private Date finePaidDate; // null = the fee is not paid yet

    public LoanDto() {
    }

    public LoanDto(int id, String userID, String bookTitle, Date borrowDate, Date dueDate, Date returnDate,
            int renewCount, int fine, Date finePaidDate) {
        this.id = id;
        this.userID = userID;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.renewCount = renewCount;
        this.fine = fine;
        this.finePaidDate = finePaidDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Date borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public int getRenewCount() {
        return renewCount;
    }

    public void setRenewCount(int renewCount) {
        this.renewCount = renewCount;
    }

    public int getFine() {
        return fine;
    }

    public void setFine(int fine) {
        this.fine = fine;
    }

    public Date getFinePaidDate() {
        return finePaidDate;
    }

    public void setFinePaidDate(Date finePaidDate) {
        this.finePaidDate = finePaidDate;
    }

    /**
     * Days past the due date for a loan that is still open (0 otherwise).
     */
    public int getOverdueDays() {
        if (returnDate != null || dueDate == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueDate.toLocalDate(), LocalDate.now());
        return days > 0 ? (int) days : 0;
    }

    public boolean isOverdue() {
        return getOverdueDays() > 0;
    }

    /**
     * Open loan: grows every day. Returned loan: the fee that was fixed on the
     * return day.
     */
    public long getFineAmount() {
        return returnDate == null ? (long) getOverdueDays() * LoanDao.FINE_PER_DAY : fine;
    }

    /**
     * A returned loan with a late fee that nobody has paid yet.
     */
    public boolean isFineDue() {
        return returnDate != null && fine > 0 && finePaidDate == null;
    }

    public boolean isFinePaid() {
        return fine > 0 && finePaidDate != null;
    }

    /**
     * One renewal only, and not once the loan is overdue.
     */
    public boolean isCanRenew() {
        return returnDate == null && renewCount < LoanDao.MAX_RENEWALS && !isOverdue();
    }
}
