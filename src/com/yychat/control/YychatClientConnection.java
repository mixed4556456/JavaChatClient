package com.yychat.control;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import com.yychat.model.Message;
import com.yychat.model.MessageType;
import com.yychat.model.User;

/**
 * 客户端与服务器的 Socket 连接。
 * 实验 12：点击登录按钮后创建 Socket，连接服务器。
 * 实验 13：发送登录用户对象。
 * 实验 14：等待服务器返回登录验证结果。
 * 实验 15：在同一个 Socket 上继续发送聊天消息。
 */
public class YychatClientConnection {
    // 实验 15：课程使用 static Socket S 保存客户端连接
    public static Socket S;
    public static ObjectOutputStream out;
    public static ObjectInputStream in;

    public YychatClientConnection() {
        try {
            connect();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized void connect() throws IOException {
        close();
        S = new Socket(getHost(), getPort());
        // 先创建输出流，登录时立即发送 User；服务端收到 User 后才创建输出流。
        out = new ObjectOutputStream(S.getOutputStream());
        out.flush();
        System.out.println("客户端连接成功：" + S);
    }

    /**
     * 实验 22：注册新用户。注册使用独立的 Socket，注册完成后关闭。
     */
    public static synchronized boolean registerUser(User user) {
        boolean registerSuccess = false;
        try (Socket socket = new Socket(getHost(), getPort());
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            oos.writeObject(user);
            oos.flush();
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            Message mess = (Message) ois.readObject();
            registerSuccess = MessageType.USER_REGISTER_SUCCESS.equals(mess.getMessageType());
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return registerSuccess;
    }

    /**
     * 实验 21：登录并返回服务器发送的 Message。
     * 消息 type 表示登录成功或失败，content 保存全部好友名字。
     */
    public static synchronized Message loginValidate1(User user) {
        Message response = null;
        try {
            connect();
            out.writeObject(user);
            out.flush();
            // 必须先把 User 发出去，服务器才会创建输出流，此时再创建输入流不会死锁
            in = new ObjectInputStream(S.getInputStream());
            response = (Message) in.readObject();
            if (MessageType.LOGIN_VALIDATE_SUCCESS.equals(response.getMessageType())) {
                // 实验 16：登录成功后启动客户端接收线程
                new ClientReceiverThread(S).start();
            } else {
                close();
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            close();
        }
        return response;
    }

    /**
     * 实验 13：把登录用户对象发送给服务器。
     * 实验 14：等待服务器返回登录验证结果，返回 true 表示密码正确。
     */
    public static boolean loginValidate(User user) {
        Message response = loginValidate1(user);
        return response != null
                && MessageType.LOGIN_VALIDATE_SUCCESS.equals(response.getMessageType());
    }

    /**
     * 实验 15：在登录成功后保持的对象输出流上发送聊天消息。
     */
    public static synchronized void send(Object object) throws IOException {
        if (out == null) {
            throw new IOException("尚未连接服务器");
        }
        out.writeObject(object);
        out.flush();
        out.reset();
    }

    public static synchronized void close() {
        if (in != null) {
            try {
                in.close();
            } catch (IOException ignored) {
            }
            in = null;
        }
        if (out != null) {
            try {
                out.close();
            } catch (IOException ignored) {
            }
            out = null;
        }
        if (S != null) {
            try {
                S.close();
            } catch (IOException ignored) {
            }
            S = null;
        }
    }

    public static String getHost() {
        return System.getProperty("yychat.host", "127.0.0.1");
    }

    public static int getPort() {
        return Integer.getInteger("yychat.port", 3456);
    }

    public static Socket getSocket() {
        return S;
    }
}
