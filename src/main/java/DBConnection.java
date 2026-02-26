import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public Connection getConnection()
    {
        try {
            return (DriverManager.getConnection("jdbc:postgresql://localhost:5432/td_push_down_2", "postgres", "postgres"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
