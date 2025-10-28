package com.shelfwise.dao;

import com.shelfwise.model.BorrowRecord;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {

    public boolean create(BorrowRecord r) {
        String sql = "INSERT INTO borrow_records (borrower_name, book_id, book_title, borrow_datetime, copies, notes) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setString(1, r.getBorrowerName());
            p.setInt(2, r.getBookId());
            p.setString(3, r.getBookTitle());
            p.setTimestamp(4, new Timestamp(r.getBorrowDatetime().getTime()));
            p.setInt(5, r.getCopies());
            p.setString(6, r.getNotes());
            return p.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<BorrowRecord> getAll() {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records ORDER BY borrow_datetime DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {

            while (rs.next()) {
                BorrowRecord br = new BorrowRecord();
                br.setId(rs.getInt("id"));
                br.setBorrowerName(rs.getString("borrower_name"));
                br.setBookId(rs.getInt("book_id"));
                br.setBookTitle(rs.getString("book_title"));
                br.setBorrowDatetime(rs.getTimestamp("borrow_datetime"));
                br.setCopies(rs.getInt("copies"));
                br.setNotes(rs.getString("notes"));
                list.add(br);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean update(BorrowRecord r) {
        String sql = "UPDATE borrow_records SET borrower_name=?, book_id=?, book_title=?, borrow_datetime=?, copies=?, notes=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setString(1, r.getBorrowerName());
            p.setInt(2, r.getBookId());
            p.setString(3, r.getBookTitle());
            p.setTimestamp(4, new Timestamp(r.getBorrowDatetime().getTime()));
            p.setInt(5, r.getCopies());
            p.setString(6, r.getNotes());
            p.setInt(7, r.getId());
            return p.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM borrow_records WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}
