import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        // Railway connection details - point directly to stray_dog_welfare
        String url = "jdbc:mysql://crossover.proxy.rlwy.net:43198/stray_dog_welfare";
        String user = "teamuser"; // or "root" if you prefer
        String password = "mypassword123"; // your Railway password for teamuser

        // Load MySQL JDBC driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        // Return a connection
        return DriverManager.getConnection(url, user, password);
    }
}
