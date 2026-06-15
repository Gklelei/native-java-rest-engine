import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:academy.db";

    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

    public static void initializeDatabase() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS players ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " name TEXT NOT NULL,"
                    + " position TEXT NOT NULL);";
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean addPlayer(String name, String position) {
        String sql = "INSERT INTO players (name, position) VALUES (?, ?)";

        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, position);
            pstmt.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error adding player: " + e.getMessage());
            return false; // Failed
        }
    }

    public static String getAllPlayersAsJson() {
        StringBuilder json = new StringBuilder("[\n");
        String sql = "SELECT * FROM players";

        try (Connection conn = connect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            boolean hasData = false;
            while (rs.next()) {
                if (hasData)
                    json.append(",\n");

                json.append("  {")
                        .append("\"id\": ").append(rs.getInt("id")).append(", ")
                        .append("\"name\": \"").append(rs.getString("name")).append("\", ")
                        .append("\"position\": \"").append(rs.getString("position")).append("\"")
                        .append("}");
                hasData = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        json.append("\n]");
        return json.toString();
    }
}