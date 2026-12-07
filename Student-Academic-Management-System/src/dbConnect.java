
import java.sql.*;

public class dbConnect {

    public Connection getConnection()
            throws ClassNotFoundException, SQLException {

        String db = System.getenv("DB_NAME");
        String user = System.getenv("DB_USER");
        String pass = System.getenv("DB_PASSWORD");

        String url = "jdbc:mysql://localhost:3306/" + db;

        Class.forName("com.mysql.cj.jdbc.Driver");

        return DriverManager.getConnection(url, user, pass);
    }
}
