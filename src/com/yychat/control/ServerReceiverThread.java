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
import com.yychat.model.UserType;

/**
 * 服务器端为每个客户端创建的接收线程。
 * 实验 13：读取客户端发送的 User 对象并打印。
 * 实验 14：验证密码并把登录结果 Message 发送回客户端。
 * 实验 16：把聊天消息转发给接收方。
 * 实验 19：登录密码从数据库 user 表中查询。
 * 实验 21：登录成功后从数据库读取好友列表并返回给客户端。
 * 实验 22：根据 User.userType 处理新用户注册。
 * 实验 24：保存聊天消息并带上发送时间转发。
 */
public class ServerReceiverThread extends Thread {
    private final Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private String currentUser;

    public ServerReceiverThread(Socket socket) {
        this.socket = socket;
        this.setDaemon(true);
        this.setName("server-receiver-" + socket.getPort());
    }

    @Override
    public void run() {
        try {
            in = new ObjectInputStream(socket.getInputStream());
            Object first = in.readObject();
            if (!(first instanceof User)) {
                return;
            }
            User user = (User) first;
            System.out.println("收到登录请求：用户名=" + user.getUserName()
                    + "，密码=" + user.getPassword());

            // 收到 User 之后再创建输出流，避免客户端和服务器同时等待对方的流头
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            Message response = new Message();
            // 实验 22：根据 userType 区分注册请求和登录请求
            if (UserType.USER_REGISTER.equals(user.getUserType())) {
                String userName = user.getUserName();
                String password = user.getPassword();
                if (userName == null || userName.trim().isEmpty()
                        || password == null || password.isEmpty()
                        || userName.length() > 20 || password.length() > 20) {
                    response.setMessageType(MessageType.USER_REGISTER_FAILURE);
                } else if (DBUtil.seekUser(userName)) {
                    // 有同名用户，不能注册
                    response.setMessageType(MessageType.USER_REGISTER_FAILURE);
                } else if (DBUtil.insertIntoUser(userName, password) > 0) {
                    response.setMessageType(MessageType.USER_REGISTER_SUCCESS);
                } else {
                    response.setMessageType(MessageType.USER_REGISTER_FAILURE);
                }
                out.writeObject(response);
                out.flush();
                out.reset();
                // 注册完成后关闭 Socket，由 finally 统一关闭
                return;
            }

            // 实验 19/20：调用 DBUtil 查询数据库 user 表验证用户名和密码
            boolean loginSuccess = DBUtil.loginValidate(user.getUserName(), user.getPassword());
            if (!loginSuccess) {
                response.setMessageType(MessageType.LOGIN_VALIDATE_FAILURE);
                out.writeObject(response);
                out.flush();
                return;
            }

            currentUser = user.getUserName();
            // 实验 16：保存在线用户和对应的输出流
            YychatServer.hmSocket.put(currentUser, socket);
            YychatServer.hmOut.put(currentUser, out);

            response.setMessageType(MessageType.LOGIN_VALIDATE_SUCCESS);
            // 实验 21：登录成功后把该用户的所有好友名字写入 content
            response.setContent(DBUtil.seekAllFriend(currentUser, 1));
            out.writeObject(response);
            out.flush();

            // 登录成功后连接保持，继续接收客户端消息
            while (true) {
                Object object = in.readObject();
                if (object instanceof Message) {
                    handleMessage((Message) object);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("客户端断开连接：" + socket.getPort());
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            if (currentUser != null) {
                YychatServer.hmSocket.remove(currentUser, socket);
                YychatServer.hmOut.remove(currentUser, out);
            }
            closeQuietly(out);
            closeQuietly(in);
            closeQuietly(socket);
        }
    }

    private void handleMessage(Message mess) throws IOException {
        if (MessageType.COMMON_CHAT_MESSAGE.equals(mess.getMessageType())) {
            String receiver = mess.getReceiver();
            System.out.println(mess.getSender() + " 对 " + receiver + " 说：" + mess.getContent());

            // 实验 24：以服务器时间为准，先保存聊天消息，再转发给接收方
            mess.setSendTime(new java.util.Date());
            DBUtil.saveMessage(mess);

            // 实验 16：从 hmOut 取出接收方的输出流，在同一个对象流上转发
            ObjectOutputStream receiverOut = YychatServer.hmOut.get(receiver);
            if (receiverOut != null && YychatServer.hmSocket.get(receiver) != null) {
                synchronized (receiverOut) {
                    receiverOut.writeObject(mess);
                    receiverOut.flush();
                    receiverOut.reset();
                }
            } else {
                System.out.println(receiver + " 不在线");
            }
        } else if (MessageType.REQUEST_ONLINE_FRIEND.equals(mess.getMessageType())) {
            // 实验 17：把当前所有在线用户名拼成 " 名字1 名字2" 返回给请求者
            StringBuilder onlineFriend = new StringBuilder();
            for (String onlineUser : YychatServer.hmSocket.keySet()) {
                onlineFriend.append(" ").append(onlineUser);
            }
            Message response = new Message();
            response.setReceiver(mess.getSender());
            response.setSender("server");
            response.setMessageType(MessageType.RESPONSE_ONLINE_FRIEND);
            response.setContent(onlineFriend.toString());
            YychatServer.sendMessage(mess.getSender(), response);
        } else if (MessageType.NEW_ONLINE_TO_ALL_FRIEND.equals(mess.getMessageType())) {
            // 实验 18：把“新用户上线”通知广播给所有在线用户
            String newOnlineUser = mess.getSender();
            for (String onlineUser : YychatServer.hmSocket.keySet()) {
                Message notification = new Message();
                notification.setMessageType(MessageType.NEW_ONLINE_FRIEND);
                notification.setSender(newOnlineUser);
                notification.setReceiver(onlineUser);
                try {
                    YychatServer.sendMessage(onlineUser, notification);
                } catch (IOException e) {
                    System.out.println("通知用户 " + onlineUser + " 失败：" + e.getMessage());
                }
            }
        } else if (MessageType.ADD_NEW_FRIEND.equals(mess.getMessageType())) {
            // 实验 23：添加新好友
            String sender = mess.getSender();
            String newFriend = mess.getContent() == null ? "" : mess.getContent().trim();
            Message response = new Message();
            response.setSender(sender);
            response.setReceiver(sender);

            if (!DBUtil.seekUser(newFriend)) {
                response.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER);
            } else if (sender.equals(newFriend) || DBUtil.seekFriend(sender, newFriend, 1)) {
                response.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND);
            } else if (DBUtil.insertIntoFriend(sender, newFriend, 1) > 0) {
                // 双向建立好友关系，方便双方互相看到并聊天
                if (!DBUtil.seekFriend(newFriend, sender, 1)) {
                    DBUtil.insertIntoFriend(newFriend, sender, 1);
                }
                response.setContent(DBUtil.seekAllFriend(sender, 1));
                response.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS);
            } else {
                response.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND);
            }
            YychatServer.sendMessage(sender, response);
        }
    }

    private static void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception ignored) {
            }
        }
    }
}
