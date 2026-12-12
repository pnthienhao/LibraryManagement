package lms.model;

import java.io.Serializable;
import java.sql.Date;

public class LoanDto implements Serializable {

    private int id;
    private String userID;
    private String bookTitle;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;

    public LoanDto() {
    }

    public LoanDto(int id, String userID, String bookTitle, Date borrowDate, Date dueDate, Date returnDate) {
        this.id = id;
        this.userID = userID;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public Date getBorrowDate() { return borrowDate; }
    public void setBorrowDate(Date borrowDate) { this.borrowDate = borrowDate; }
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    /** Not returned yet and past the due date. */
    public boolean isOverdue() {
        return returnDate == null && dueDate != null && dueDate.before(Date.valueOf(java.time.LocalDate.now()));
    }
}
