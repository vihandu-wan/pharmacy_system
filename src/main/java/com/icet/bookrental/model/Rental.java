package com.icet.bookrental.model;

import java.time.LocalDate;

public class Rental {
    private int id;
    private int bookId;
    private int customerId;
    private String bookTitle;
    private String customerName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;
    private String status;

    public Rental() {}

    public Rental(int id, int bookId, int customerId, String bookTitle, String customerName,
                  LocalDate issueDate, LocalDate dueDate, LocalDate returnDate, double fine, String status) {
        this.id = id;
        this.bookId = bookId;
        this.customerId = customerId;
        this.bookTitle = bookTitle;
        this.customerName = customerName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getCustomerId() { return customerId; }
    public String getBookTitle() { return bookTitle; }
    public String getCustomerName() { return customerName; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }
    public String getStatus() { return status; }
}
