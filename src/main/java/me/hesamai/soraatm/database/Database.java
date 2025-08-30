package me.hesamai.soraatm.database;

import java.sql.*;

public class Database {

    private static Connection connection;

    public static void init(String path) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS cards (" +
                    "uuid TEXT PRIMARY KEY," +
                    "card TEXT UNIQUE," +
                    "balance DOUBLE DEFAULT 0" +
                    ")");
        }
    }

    public static String getCard(String uuid) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT card FROM cards WHERE uuid = ?")) {
            ps.setString(1, uuid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("card");
            }
        }
        return null;
    }

    public static void saveCard(String uuid, String card) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT OR REPLACE INTO cards (uuid, card, balance) VALUES (?, ?, COALESCE((SELECT balance FROM cards WHERE uuid = ?), 0))")) {
            ps.setString(1, uuid);
            ps.setString(2, card);
            ps.setString(3, uuid);
            ps.executeUpdate();
        }
    }

    public static double getCardBalance(String card) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT balance FROM cards WHERE card = ?")) {
            ps.setString(1, card);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        }
        return 0.0;
    }

    public static double getBalance(String uuid) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT balance FROM cards WHERE uuid = ?")) {
            ps.setString(1, uuid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        }
        return 0.0;
    }


    public static void depositCard(String card, double amount) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("UPDATE cards SET balance = balance + ? WHERE card = ?")) {
            ps.setDouble(1, amount);
            ps.setString(2, card);
            ps.executeUpdate();
        }
    }

    public static void withdrawCard(String card, double amount) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("UPDATE cards SET balance = balance - ? WHERE card = ?")) {
            ps.setDouble(1, amount);
            ps.setString(2, card);
            ps.executeUpdate();
        }
    }

    public static boolean cardExists(String card) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM cards WHERE card = ?")) {
            ps.setString(1, card);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static String getUUIDFromCard(String card) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT uuid FROM cards WHERE card = ?")) {
            ps.setString(1, card);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("uuid");
            }
        }
        return null;
    }
}