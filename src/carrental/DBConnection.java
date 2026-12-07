package carrental;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://sql.freedb.tech:3306/freedb_P7F2eYwq?useSSL=true";

    private static final String USER = "u_0nbLdl";

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("CAR_RENTAL_DB_URL", URL);
        String user = System.getenv().getOrDefault("CAR_RENTAL_DB_USER", USER);
        String password = System.getenv().getOrDefault("CAR_RENTAL_DB_PASSWORD", "");
        if (URL.equals(url) && password.isEmpty()) {
            throw new SQLException("Укажите CAR_RENTAL_DB_PASSWORD для FreeDB.", "28000");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
