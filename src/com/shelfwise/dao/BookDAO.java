package com.shelfwise.dao;

import com.shelfwise.model.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> getAll(){
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                Book b = new Book();
                b.setId(rs.getInt("id"));
                b.setTitle(rs.getString("title"));
                b.setAuthor(rs.getString("author"));
                b.setGenre(rs.getString("genre"));
                b.setPublicationYear(rs.getInt("publication_year"));
                b.setQuantity(rs.getInt("quantity"));
                b.setAvailable(rs.getInt("available"));
                list.add(b);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean add(Book b){
        String sql = "INSERT INTO books (title,author,genre,publication_year,quantity,available) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setString(1, b.getTitle());
            p.setString(2, b.getAuthor());
            p.setString(3, b.getGenre());
            p.setInt(4, b.getPublicationYear());
            p.setInt(5, b.getQuantity());
            p.setInt(6, b.getQuantity());
            return p.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id){
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Book b){
        String sql = "UPDATE books SET title=?, author=?, genre=?, publication_year=?, quantity=?, available=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setString(1, b.getTitle());
            p.setString(2, b.getAuthor());
            p.setString(3, b.getGenre());
            p.setInt(4, b.getPublicationYear());
            p.setInt(5, b.getQuantity());
            p.setInt(6, b.getAvailable());
            p.setInt(7, b.getId());
            return p.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Optional: get book by id (useful for borrowers)
    public Book findById(int id) {
        String sql = "SELECT * FROM books WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement p = con.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    Book b = new Book();
                    b.setId(rs.getInt("id"));
                    b.setTitle(rs.getString("title"));
                    b.setAuthor(rs.getString("author"));
                    b.setGenre(rs.getString("genre"));
                    b.setPublicationYear(rs.getInt("publication_year"));
                    b.setQuantity(rs.getInt("quantity"));
                    b.setAvailable(rs.getInt("available"));
                    return b;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
