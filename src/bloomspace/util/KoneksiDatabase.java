package bloomspace.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDatabase {

    private static final String URL = System.getProperty(
            "bloomspace.db.url",
            "jdbc:mysql://localhost:3306/bloomspace?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
    );
    private static final String USER = System.getProperty("bloomspace.db.user", "root");
    private static final String PASSWORD = System.getProperty("bloomspace.db.password", "");

    private KoneksiDatabase() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL Connector/J tidak ditemukan di classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
