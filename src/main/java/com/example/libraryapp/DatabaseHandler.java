package com.example.libraryapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {
    private Connection conn;

    public void connect() throws Exception {
        Class.forName("org.sqlite.JDBC");
        conn = DriverManager.getConnection("jdbc:sqlite:library.db");
        System.out.println("Подключено к базе данных");

        // Автоматическое создание таблицы при подключении
        createTableIfNotExists();
    }

    private void createTableIfNotExists() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS Books (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                author TEXT NOT NULL,
                year INTEGER,
                genre TEXT,
                is_available INTEGER DEFAULT 1
            )
            """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Таблица Books создана или уже существует");
        }
    }

    // Остальные методы остаются без изменений...
    public void addBook(Book book) throws SQLException {
        String sql = "INSERT INTO Books (title, author, year, genre, is_available) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setInt(3, book.getYear());
            pstmt.setString(4, book.getGenre());
            pstmt.setInt(5, book.isAvailable() ? 1 : 0);
            pstmt.executeUpdate();
        }
    }

    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year"),
                        rs.getString("genre"),
                        rs.getInt("is_available") == 1
                );
                books.add(book);
            }
        }
        return books;
    }

    public void updateBook(Book book) throws SQLException {
        String sql = "UPDATE Books SET title = ?, author = ?, year = ?, genre = ?, is_available = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setInt(3, book.getYear());
            pstmt.setString(4, book.getGenre());
            pstmt.setInt(5, book.isAvailable() ? 1 : 0);
            pstmt.setInt(6, book.getId());
            pstmt.executeUpdate();
        }
    }

    public void deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM Books WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public List<Book> searchBooks(String searchTerm, boolean exactMatch) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql;
        if (exactMatch) {
            sql = "SELECT * FROM Books WHERE title = ?";
        } else {
            sql = "SELECT * FROM Books WHERE title LIKE ? OR author LIKE ?";
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (exactMatch) {
                pstmt.setString(1, searchTerm);
            } else {
                String likeTerm = "%" + searchTerm + "%";
                pstmt.setString(1, likeTerm);
                pstmt.setString(2, likeTerm);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year"),
                        rs.getString("genre"),
                        rs.getInt("is_available") == 1
                );
                books.add(book);
            }
        }
        return books;
    }

    public List<Book> getSortedBooks(String sortBy) throws SQLException {
        List<Book> books = new ArrayList<>();
        // Безопасная сортировка - проверяем допустимые поля
        String[] allowedSorts = {"title", "author", "year", "genre"};
        boolean isValid = false;
        for (String allowed : allowedSorts) {
            if (allowed.equals(sortBy)) {
                isValid = true;
                break;
            }
        }

        if (!isValid) {
            sortBy = "title"; // значение по умолчанию
        }

        String sql = "SELECT * FROM Books ORDER BY " + sortBy;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year"),
                        rs.getString("genre"),
                        rs.getInt("is_available") == 1
                );
                books.add(book);
            }
        }
        return books;
    }
}