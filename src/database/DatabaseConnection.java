package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://gateway01.ap-northeast-1.prod.aws.tidbcloud.com:4000/programming_reference"
                    + "?sslMode=VERIFY_IDENTITY"
                    + "&serverTimezone=UTC"
                    + "&characterEncoding=UTF-8";

    private static final String USER = "4Hkv1WqfUBjB7M3.root";

    private static final String PASSWORD = "xCF3iWql3uyOnLX2";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD
        );
    }
}