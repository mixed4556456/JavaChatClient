package com.yychat.control;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.SocketException;
import com.yychat.model.User;

/**
 * 服务器端为每个客户端创建的接收线程。
 * 实验 13：读取客户端发送的 User 对象并打印。
 */
public class ServerReceiverThread extends Thread {
    private final Socket socket;

    public ServerReceiverThread(Socket socket) {
        this.socket = socket;
        this.setDaemon(true);
        this.setName("server-receiver-" + socket.getPort());
    }

    @Override
    public void run() {
        try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
            Object first = in.readObject();
            if (first instanceof User user) {
                System.out.println("收到登录请求：用户名=" + user.getUserName()
                        + "，密码=" + user.getPassword());
            }
            // 当前连接还要继续接收后续实验中的 Message 对象
            while (true) {
                in.readObject();
            }
        } catch (EOFException | SocketException e) {
            System.out.println("客户端断开连接：" + socket.getPort());
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
