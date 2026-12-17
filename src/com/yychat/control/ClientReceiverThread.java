package com.yychat.control;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.SocketException;
import javax.swing.SwingUtilities;
import com.JavaChatClient.view.ClientLoginV2;
import com.JavaChatClient.view.FriendChat;
import com.JavaChatClient.view.FriendList;
import com.yychat.model.Message;
import com.yychat.model.MessageType;

/**
 * 客户端接收线程。
 * 实验 16：接收服务器转发来的聊天消息，并显示在聊天窗口中。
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
        }
    }
}
