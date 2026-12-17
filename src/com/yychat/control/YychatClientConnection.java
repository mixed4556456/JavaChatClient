package com.yychat.control;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import com.yychat.model.User;

/**
 * 客户端与服务器的 Socket 连接。
 * 实验 12：点击登录按钮后创建 Socket，连接服务器。
 * 实验 13：发送登录用户对象。
 */
public class YychatClientConnection {
    public static Socket socket;
    public static ObjectOutputStream out;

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
        // 先创建输出流，登录时立即发送 User；服务端收到 User 后才创建输出流。
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        System.out.println("客户端连接成功：" + socket);
    }

    /**
     * 实验 13：把登录用户对象发送给服务器。
     */
    public static boolean loginValidate(User user) {
        try {
            connect();
            out.writeObject(user);
            out.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static synchronized void close() {
        if (out != null) {
            try {
                out.close();
            } catch (IOException ignored) {
            }
            out = null;
        }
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
