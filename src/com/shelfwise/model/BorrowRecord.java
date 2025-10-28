package com.shelfwise.model;

import java.util.Date;

public class BorrowRecord {
    private int id;
    private String borrowerName;
    private int bookId;
    private String bookTitle;
    private Date borrowDatetime;
    private int copies;
    private String notes;

    // getters / setters
    public int getId(){ return id; }
    public void setId(int id){ this.id = id; }

    public String getBorrowerName(){ return borrowerName; }
    public void setBorrowerName(String borrowerName){ this.borrowerName = borrowerName; }

    public int getBookId(){ return bookId; }
    public void setBookId(int bookId){ this.bookId = bookId; }

    public String getBookTitle(){ return bookTitle; }
    public void setBookTitle(String bookTitle){ this.bookTitle = bookTitle; }

    public Date getBorrowDatetime(){ return borrowDatetime; }
    public void setBorrowDatetime(Date borrowDatetime){ this.borrowDatetime = borrowDatetime; }

    public int getCopies(){ return copies; }
    public void setCopies(int copies){ this.copies = copies; }

    public String getNotes(){ return notes; }
    public void setNotes(String notes){ this.notes = notes; }
}
