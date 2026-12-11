package com.taskmanager.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kết nối CSDL TiDB Cloud (tương thích MySQL).
 */
public final class DBContext {

    private static final String URL = "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/taskmanager"
            + "?useUnicode=true&characterEncoding=UTF-8"
            + "&serverTimezone=Asia/Ho_Chi_Minh"
            + "&sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3";
    private static final String USER = "38mzA5umFLTpUy7.root";
    private static final String PASSWORD = "DIEN_MAT_KHAU_TIDB_VAO_DAY";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Không tìm thấy MySQL JDBC Driver", e);
        }
    }

    private DBContext() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL") != null ? System.getenv("DB_URL") : URL;
        String user = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : USER;
        String pass = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : PASSWORD;
        return DriverManager.getConnection(url, user, pass);
    }
}