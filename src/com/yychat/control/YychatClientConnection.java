package com.yychat.control;

import java.io.IOException;
import java.net.Socket;

/**
 * 客户端与服务器的 Socket 连接。
 * 实验 12：点击登录按钮后创建 Socket，连接服务器。
 */
public class YychatClientConnection {
    public static Socket socket;

    public YychatClientConnection() {
        try {
            connect();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized void connect() throws IOException {
        close();
        socket = new Socket(getHost(), getPort());
        System.out.println("客户端连接成功：" + socket);
    }

    public static synchronized void close() {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            socket = null;
        }
    }

    public static String getHost() {
        return System.getProperty("yychat.host", "127.0.0.1");
    }

    public static int getPort() {
        return Integer.getInteger("yychat.port", 3456);
    }

    public static Socket getSocket() {
        return socket;
    }
}
