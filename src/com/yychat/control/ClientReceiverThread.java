package com.yychat.control;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.SocketException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import com.JavaChatClient.view.ClientLoginV2;
import com.JavaChatClient.view.FriendChat;
import com.JavaChatClient.view.FriendList;
import com.yychat.model.Message;
import com.yychat.model.MessageType;

/**
 * 客户端接收线程。
 * 实验 16：接收服务器转发来的聊天消息，并显示在聊天窗口中。
 * 实验 23：接收添加好友结果并刷新好友列表。
 */
public class ClientReceiverThread extends Thread {
    private final Socket socket;

    public ClientReceiverThread(Socket socket) {
        this.socket = socket;
        this.setDaemon(true);
        this.setName("client-receiver-" + socket.getPort());
    }

    @Override
    public void run() {
        try {
            // 登录时已经创建并读取过流头，这里必须复用同一个 ObjectInputStream
            ObjectInputStream in = YychatClientConnection.in;
            if (in == null) {
                in = new ObjectInputStream(socket.getInputStream());
            }
            while (true) {
                Object object = in.readObject();
                if (object instanceof Message) {
                    dispatch((Message) object);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("服务器连接已断开");
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * 实验 16：根据 receiver 和 sender 找到对应的 FriendChat 并追加消息。
     */
    public static void dispatch(Message mess) {
        if (MessageType.COMMON_CHAT_MESSAGE.equals(mess.getMessageType())) {
            String receiver = mess.getReceiver();
            String sender = mess.getSender();
            SwingUtilities.invokeLater(() -> {
                FriendChat fc = FriendList.hmFriendChat.get(receiver + "to" + sender);
                if (fc != null && fc.isDisplayable()) {
                    fc.append(mess);
                } else {
                    System.out.println("请打开 " + receiver + "to" + sender + " 的聊天界面");
                }
            });
        } else if (MessageType.RESPONSE_ONLINE_FRIEND.equals(mess.getMessageType())) {
            // 实验 17：激活在线好友图标
            SwingUtilities.invokeLater(() -> {
                FriendList friendList = ClientLoginV2.hmFriendList.get(mess.getReceiver());
                if (friendList != null) {
                    friendList.activeOnLineFriendIcon(mess);
                }
            });
        } else if (MessageType.NEW_ONLINE_FRIEND.equals(mess.getMessageType())) {
            // 实验 18：有新用户上线，激活其好友图标
            SwingUtilities.invokeLater(() -> {
                FriendList friendList = ClientLoginV2.hmFriendList.get(mess.getReceiver());
                if (friendList != null) {
                    friendList.activeNewOnLineFriendIcon(mess.getSender());
                }
            });
        } else if (MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER.equals(mess.getMessageType())) {
            // 实验 23：新好友名字不存在
            SwingUtilities.invokeLater(() -> {
                FriendList friendList = ClientLoginV2.hmFriendList.get(mess.getReceiver());
                JOptionPane.showMessageDialog(friendList, "新好友名字不存在，添加好友失败！");
            });
        } else if (MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND.equals(mess.getMessageType())) {
            // 实验 23：对方已经是好友
            SwingUtilities.invokeLater(() -> {
                FriendList friendList = ClientLoginV2.hmFriendList.get(mess.getReceiver());
                JOptionPane.showMessageDialog(friendList, "该用户已经是好友了，不能重复添加！");
            });
        } else if (MessageType.ADD_NEW_FRIEND_SUCCESS.equals(mess.getMessageType())) {
            // 实验 23：添加好友成功，刷新好友列表并重新查询在线好友
            SwingUtilities.invokeLater(() -> {
                FriendList friendList = ClientLoginV2.hmFriendList.get(mess.getReceiver());
                if (friendList != null) {
                    friendList.showAllFriend(mess.getContent());
                    Message request = new Message();
                    request.setSender(mess.getReceiver());
                    request.setMessageType(MessageType.REQUEST_ONLINE_FRIEND);
                    try {
                        YychatClientConnection.send(request);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                JOptionPane.showMessageDialog(friendList, "添加好友成功！");
            });
        }
    }
}
