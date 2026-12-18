package hospital.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/hospital_db";

    private static final String USER = "root";

    // Replace with your actual MySQL password
    private static final String PASSWORD = "root";

    public static Connection getConnection() {

        try {
            Connection connection =
                DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("MySQL Database Connected Successfully!");

            return connection;

        } catch (SQLException e) {

            System.out.println("Database Connection Failed!");
            e.printStackTrace();

            return null;
        }
    }
}