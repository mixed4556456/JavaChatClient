package com.yychat.control;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import com.yychat.model.Message;
import com.yychat.model.MessageType;
import com.yychat.model.User;

/**
 * 服务器端为每个客户端创建的接收线程。
 * 实验 13：读取客户端发送的 User 对象并打印。
 * 实验 14：验证密码并把登录结果 Message 发送回客户端。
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
        try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
            Object first = in.readObject();
            if (!(first instanceof User user)) {
                return;
            }
            System.out.println("收到登录请求：用户名=" + user.getUserName()
                    + "，密码=" + user.getPassword());

            Message response = new Message();
            if ("123456".equals(user.getPassword())) {
                response.setMessageType(MessageType.LOGIN_VALIDATE_SUCCESS);
                out.writeObject(response);
                out.flush();
            } else {
                response.setMessageType(MessageType.LOGIN_VALIDATE_FAILURE);
                out.writeObject(response);
                out.flush();
                return; // 登录失败，关闭连接
            }

            // 登录成功后连接保持，继续接收后续实验中的 Message 对象
            while (true) {
                Object object = in.readObject();
                if (object instanceof Message mess
                        && MessageType.COMMON_CHAT_MESSAGE.equals(mess.getMessageType())) {
                    // 实验 15：服务器打印收到的聊天消息
                    System.out.println(mess.getSender() + " 对 " + mess.getReceiver()
                            + " 说：" + mess.getContent());
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("客户端断开连接：" + socket.getPort());
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
