import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/train_booking?useSSL=false",
                "root",
                ""
            );

            return con;

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Database connection failed");
            return null;
        }
    }
}
