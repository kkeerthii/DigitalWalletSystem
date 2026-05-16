import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    static final String URL =
            "jdbc:mysql://localhost:3306/digital_wallet";

    static final String USER = "root";

    static final String PASSWORD = "Keerthi165";

    public static Connection getConnection() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                    URL,
                    USER,
                    PASSWORD
            );

        } catch(Exception e) {

            System.out.println(e);
        }

        return null;
    }
}