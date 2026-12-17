package com.yychat.control;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Date;
import com.yychat.model.Message;

/**
 * 数据库工具类。
 * 实验 19：查询 user 表验证登录。
 * 实验 20：把连接和登录验证数据库代码封装到 DBUtil。
 * 实验 21：从 userrelation 表查询好友列表。
 * 实验 22：查询用户名是否存在，并向 user 表注册新用户。
 * 实验 23：查询并写入好友关系。
 * 实验 24：把聊天消息保存到 message 表。
 *
 * 默认连接 MySQL 的 yychat2022s 数据库；如果本机没有启动 MySQL，
 * 会自动回退到项目目录下的 H2 文件数据库（data/yychat），便于直接运行。
 */
public final class DBUtil {
    public static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";
    public static final String H2_DRIVER = "org.h2.Driver";
    public static final String MYSQL_URL =
            "jdbc:mysql://127.0.0.1:3306/yychat2022s?useUnicode=true&characterEncoding=utf-8"
                    + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai"
                    + "&connectTimeout=3000";
    public static final String H2_URL =
            "jdbc:h2:file:./data/yychat;MODE=MySQL;NON_KEYWORDS=USER;DATABASE_TO_LOWER=TRUE";

    public static String dbUrl = System.getProperty("yychat.db.url", MYSQL_URL);
    public static String dbUsername = System.getProperty("yychat.db.user", "root");
    public static String dbPassword = System.getProperty("yychat.db.password", "");
    public static String dbDriver = System.getProperty("yychat.db.driver", MYSQL_DRIVER);

    public static Connection conn;

    private static boolean explicitConfig = System.getProperty("yychat.db.url") != null;
    private static boolean fallbackTried;
    private static boolean usingFallback;
    private static String loadedDriver;

    private DBUtil() {
    }

    /**
     * 测试或本地运行时可以指定数据库连接参数。
     */
    public static synchronized void configure(String url, String user, String password, String driver) {
        dbUrl = url;
        dbUsername = user;
        dbPassword = password;
        dbDriver = driver;
        explicitConfig = true;
        fallbackTried = false;
        usingFallback = false;
        loadedDriver = null;
        closeConnection();
    }

    private static void loadDriver() throws SQLException {
        if (dbDriver.equals(loadedDriver)) {
            return;
        }
        try {
            Class.forName(dbDriver);
            loadedDriver = dbDriver;
        } catch (ClassNotFoundException e) {
            throw new SQLException("找不到数据库驱动：" + dbDriver, e);
        }
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    return conn;
                }
            } catch (SQLException ignored) {
            }
        }
        try {
            return connect();
        } catch (SQLException primaryFailure) {
            // 没有配置数据库地址时，MySQL 不可用则回退到 H2 文件数据库
            if (explicitConfig || fallbackTried) {
                throw primaryFailure;
            }
            fallbackTried = true;
            usingFallback = true;
            dbDriver = H2_DRIVER;
            dbUrl = H2_URL;
            dbUsername = "sa";
            dbPassword = "";
            loadedDriver = null;
            try {
                Files.createDirectories(Paths.get("data"));
            } catch (IOException e) {
                throw new SQLException("无法创建 data 目录", e);
            }
            System.out.println("MySQL 连接失败，改用 H2 本地数据库：" + dbUrl);
            return connect();
        }
    }

    private static Connection connect() throws SQLException {
        loadDriver();
        conn = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
        initSchema();
        if (isH2()) {
            seedH2IfEmpty();
        }
        return conn;
    }

    public static boolean isUsingFallback() {
        return usingFallback;
    }

    private static boolean isH2() {
        return dbUrl != null && dbUrl.startsWith("jdbc:h2:");
    }

    /**
     * 自动创建实验所需的数据表；已经存在时不会重复创建。
     */
    private static void initSchema() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS user ("
                    + "id INT NOT NULL AUTO_INCREMENT,"
                    + "username VARCHAR(20),"
                    + "password VARCHAR(20),"
                    + "PRIMARY KEY (id),"
                    + "CONSTRAINT uk_user_username UNIQUE (username)"
                    + ")");
            // 实验 21：用户关系表，relation=1 表示好友，relation=0 表示陌生人
            st.execute("CREATE TABLE IF NOT EXISTS userrelation ("
                    + "id INT NOT NULL AUTO_INCREMENT,"
                    + "masteruser VARCHAR(20),"
                    + "slaveuser VARCHAR(20),"
                    + "relation INT NOT NULL,"
                    + "PRIMARY KEY (id),"
                    + "CONSTRAINT uk_userrelation UNIQUE (masteruser, slaveuser, relation),"
                    + "CONSTRAINT fk_userrelation_master FOREIGN KEY (masteruser) REFERENCES user(username),"
                    + "CONSTRAINT fk_userrelation_slave FOREIGN KEY (slaveuser) REFERENCES user(username)"
                    + ")");
            // 实验 24：聊天消息表
            st.execute("CREATE TABLE IF NOT EXISTS message ("
                    + "id INT NOT NULL AUTO_INCREMENT,"
                    + "sender VARCHAR(20),"
                    + "receiver VARCHAR(20),"
                    + "content VARCHAR(255),"
                    + "sendtime TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (id)"
                    + ")");
        }
    }

    /**
     * H2 回退库里放入课程示例账号，保证没有 MySQL 时也能直接登录测试。
     */
    private static void seedH2IfEmpty() throws SQLException {
        try (PreparedStatement count = conn.prepareStatement("select count(*) from user");
             ResultSet rs = count.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        String insert = "insert into user(username,password) values(?,?)";
        try (PreparedStatement psmt = conn.prepareStatement(insert)) {
            String[][] users = {
                    {"pdh", "123456"},
                    {"大海", "你好"},
                    {"蓝天", "123"},
                    {"白云", "123"}
            };
            for (String[] user : users) {
                psmt.setString(1, user[0]);
                psmt.setString(2, user[1]);
                psmt.addBatch();
            }
            psmt.executeBatch();
        }
        // 实验 21：为示例用户 pdh 添加两个好友
        String insertRelation = "insert into userrelation(masteruser,slaveuser,relation) values(?,?,?)";
        try (PreparedStatement psmt = conn.prepareStatement(insertRelation)) {
            psmt.setString(1, "pdh");
            psmt.setString(2, "大海");
            psmt.setInt(3, 1);
            psmt.addBatch();
            psmt.setString(1, "pdh");
            psmt.setString(2, "蓝天");
            psmt.setInt(3, 1);
            psmt.addBatch();
            // 互为好友，便于开箱即用演示双向聊天
            psmt.setString(1, "大海");
            psmt.setString(2, "pdh");
            psmt.setInt(3, 1);
            psmt.addBatch();
            psmt.setString(1, "蓝天");
            psmt.setString(2, "pdh");
            psmt.setInt(3, 1);
            psmt.addBatch();
            psmt.executeBatch();
        }
    }

    /**
     * 实验 21：从 userrelation 表查询某个用户的全部好友名字。
     * 返回格式与课程一致：每个名字前面有一个空格，例如 " 大海 蓝天"。
     */
    public static synchronized String seekAllFriend(String userName, int friendType) {
        String allFriend = "";
        String userrelation_queryStr =
                "select slaveuser from userrelation where masteruser=? and relation=?";
        try (PreparedStatement psmt = getConnection().prepareStatement(userrelation_queryStr)) {
            psmt.setString(1, userName);
            psmt.setInt(2, friendType);
            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    allFriend = allFriend + " " + rs.getString(1);
                }
            }
            System.out.println(userName + " 全部好友：" + allFriend);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allFriend;
    }

    /**
     * 实验 22：查询 user 表中是否存在指定用户名。
     */
    public static synchronized boolean seekUser(String userName) {
        boolean seekSuccess = false;
        String userQueryStr = "select * from user where username=?";
        try (PreparedStatement psmt = getConnection().prepareStatement(userQueryStr)) {
            psmt.setString(1, userName);
            try (ResultSet rs = psmt.executeQuery()) {
                seekSuccess = rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seekSuccess;
    }

    /**
     * 实验 22：向 user 表插入新注册的用户。
     *
     * @return 成功插入的记录数，失败返回 0
     */
    public static synchronized int insertIntoUser(String userName, String password) {
        int count = 0;
        String userInsertStr = "insert into user(username,password) values(?,?)";
        try (PreparedStatement psmt = getConnection().prepareStatement(userInsertStr)) {
            psmt.setString(1, userName);
            psmt.setString(2, password);
            count = psmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    /**
     * 实验 23：查询 sender 是否已经把 newFriend 加为指定关系（1=好友）。
     */
    public static synchronized boolean seekFriend(String sender, String newFriend, int friendType) {
        boolean seekSuccess = false;
        String userrelation_queryStr =
                "select * from userrelation where masteruser=? and slaveuser=? and relation=?";
        try (PreparedStatement psmt = getConnection().prepareStatement(userrelation_queryStr)) {
            psmt.setString(1, sender);
            psmt.setString(2, newFriend);
            psmt.setInt(3, friendType);
            try (ResultSet rs = psmt.executeQuery()) {
                seekSuccess = rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seekSuccess;
    }

    /**
     * 实验 23：把好友关系写入 userrelation 表。
     *
     * @return 成功插入的记录数，失败返回 0
     */
    public static synchronized int insertIntoFriend(String sender, String newFriend, int friendType) {
        int count = 0;
        String userrelation_insertIntoStr =
                "insert into userrelation(masteruser,slaveuser,relation) values(?,?,?)";
        try (PreparedStatement psmt = getConnection().prepareStatement(userrelation_insertIntoStr)) {
            psmt.setString(1, sender);
            psmt.setString(2, newFriend);
            psmt.setInt(3, friendType);
            count = psmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    /**
     * 实验 24：把聊天消息保存到 message 表。
     */
    public static synchronized void saveMessage(Message mess) {
        String message_insertIntoStr =
                "insert into message(sender,receiver,content,sendtime) values(?,?,?,?)";
        Date sendTime = mess.getSendTime();
        if (sendTime == null) {
            sendTime = new Date();
            mess.setSendTime(sendTime);
        }
        try (PreparedStatement psmt = getConnection().prepareStatement(message_insertIntoStr)) {
            psmt.setString(1, mess.getSender());
            psmt.setString(2, mess.getReceiver());
            psmt.setString(3, mess.getContent());
            psmt.setTimestamp(4, new Timestamp(sendTime.getTime()));
            psmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static synchronized boolean loginValidate(String userName, String password) {
        boolean loginSuccess = false;
        String userQueryStr = "select * from user where username=? and password=?";
        try (PreparedStatement psmt = getConnection().prepareStatement(userQueryStr)) {
            psmt.setString(1, userName);
            psmt.setString(2, password);
            try (ResultSet rs = psmt.executeQuery()) {
                loginSuccess = rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loginSuccess;
    }

    public static synchronized void closeConnection() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
            conn = null;
        }
    }
}
