package com.icet.bookrental.dao;

import com.icet.bookrental.db.DBConnection;
import com.icet.bookrental.model.Rental;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {
    public double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        return overdueDays > 0 ? overdueDays * 50.0 : 0.0;
    }

    public void rentBook(int bookId, int customerId, LocalDate issueDate, LocalDate dueDate) throws Exception {
        Connection con = DBConnection.getConnection();
        try {
            con.setAutoCommit(false);

            PreparedStatement check = con.prepareStatement("SELECT quantity FROM books WHERE id=?");
            check.setInt(1, bookId);
            ResultSet rs = check.executeQuery();

            if (!rs.next() || rs.getInt("quantity") <= 0) {
                throw new Exception("Book is not available in stock.");
            }

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO rentals(book_id, customer_id, issue_date, due_date, status) VALUES(?,?,?,?, 'RENTED')");
            insert.setInt(1, bookId);
            insert.setInt(2, customerId);
            insert.setDate(3, Date.valueOf(issueDate));
            insert.setDate(4, Date.valueOf(dueDate));
            insert.executeUpdate();

            PreparedStatement update = con.prepareStatement("UPDATE books SET quantity = quantity - 1 WHERE id=?");
            update.setInt(1, bookId);
            update.executeUpdate();

            con.commit();
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    public void returnBook(int rentalId, int bookId, LocalDate dueDate, LocalDate returnDate) throws Exception {
        double fine = calculateFine(dueDate, returnDate);

        Connection con = DBConnection.getConnection();
        try {
            con.setAutoCommit(false);

            PreparedStatement updateRental = con.prepareStatement(
                    "UPDATE rentals SET return_date=?, fine=?, status='RETURNED' WHERE id=?");
            updateRental.setDate(1, Date.valueOf(returnDate));
            updateRental.setDouble(2, fine);
            updateRental.setInt(3, rentalId);
            updateRental.executeUpdate();

            PreparedStatement updateBook = con.prepareStatement("UPDATE books SET quantity = quantity + 1 WHERE id=?");
            updateBook.setInt(1, bookId);
            updateBook.executeUpdate();

            con.commit();
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.close();
        }
    }

    public List<Rental> getAll(String keyword) {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT r.*, b.title, c.name FROM rentals r " +
                "JOIN books b ON r.book_id = b.id " +
                "JOIN customers c ON r.customer_id = c.id " +
                "WHERE b.title LIKE ? OR c.name LIKE ? OR r.status LIKE ? " +
                "ORDER BY r.id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Date returnDate = rs.getDate("return_date");
                list.add(new Rental(
                        rs.getInt("id"),
                        rs.getInt("book_id"),
                        rs.getInt("customer_id"),
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getDate("issue_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate(),
                        returnDate == null ? null : returnDate.toLocalDate(),
                        rs.getDouble("fine"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public int countActiveRentals() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM rentals WHERE status='RENTED'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) { return 0; }
    }

    public double totalFine() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COALESCE(SUM(fine),0) FROM rentals");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (Exception e) { return 0; }
    }
}
