package application;

import java.sql.*;
import java.util.Hashtable;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/lotto_db";

    private static final String USER = "root";

    private static final String PASSWORD = "2509@Shuvra";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD);
    }

    public static void saveResult(
            int runNumber, int min, int max,
            int quantity, String numbers)
            throws SQLException {

        String sql = "INSERT INTO lotto_results "
                + "(run_number, minimum_number, "
                + "maximum_number, quantity, lotto_numbers) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, runNumber);
            stmt.setInt(2, min);
            stmt.setInt(3, max);
            stmt.setInt(4, quantity);
            stmt.setString(5, numbers);

            stmt.executeUpdate();
        }
    }

    public static Hashtable<Integer, String> loadResults()
            throws SQLException {

        Hashtable<Integer, String> results =
                new Hashtable<>();

        String sql =
                "SELECT id, lotto_numbers FROM lotto_results";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                results.put(
                        rs.getInt("id"),
                        rs.getString("lotto_numbers"));
            }
        }

        return results;
    }
}