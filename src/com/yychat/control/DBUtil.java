package com.yychat.control;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据库工具类。
 * 实验 19：使用 MySQL 的 user 表验证用户名和密码。
 */
public final class DBUtil {
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/yychat2022s?useUnicode=true&characterEncoding=utf-8"
                    + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String driver = System.getProperty("yychat.db.driver", DEFAULT_DRIVER);
    private static String url = System.getProperty("yychat.db.url", DEFAULT_URL);
    private static String user = System.getProperty("yychat.db.user", DEFAULT_USER);
    private static String password = System.getProperty("yychat.db.password", DEFAULT_PASSWORD);
    private static String loadedDriver;

    private DBUtil() {
    }

    /**
     * 测试或本地运行时可以指定数据库连接参数。
     */
    public static synchronized void configure(String url, String user, String password, String driver) {
        DBUtil.url = url;
        DBUtil.user = user;
        DBUtil.password = password;
        DBUtil.driver = driver;
        loadedDriver = null;
    }

    private static void loadDriver() throws SQLException {
        if (driver.equals(loadedDriver)) {
            return;
        }
        try {
            Class.forName(driver);
            loadedDriver = driver;
        } catch (ClassNotFoundException e) {
            throw new SQLException("找不到数据库驱动：" + driver, e);
        }
    }

    public static Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * 实验 19：SELECT * FROM user WHERE username=? AND password=?
     */
    public static boolean loginValidate(String userName, String password) throws SQLException {
        String sql = "select * from user where username=? and password=?";
        try (Connection conn = getConnection();
             PreparedStatement psmt = conn.prepareStatement(sql)) {
            psmt.setString(1, userName);
            psmt.setString(2, password);
            try (ResultSet rs = psmt.executeQuery()) {
                return rs.next();
            }
        }
    }
}
