package com.JavaChatClient.view;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.Message;
import com.yychat.model.MessageType;

/**
 * 实验 8：好友聊天界面。
 * 实验 9：由好友列表双击打开，标题显示聊天双方。
 * 实验 15：点击发送后把 Message 发给服务器。
 */
public class FriendChat extends JFrame implements ActionListener {
    JTextArea jta;
    JScrollPane jsp;
    JTextField jtf;
    JButton jb;
    // 实验 15：聊天双方的用户名
    String sender;
    String receiver;

    public FriendChat(String sender, String receiver) {
        this.sender = sender;
        this.receiver = receiver;

        jta = new JTextArea();// 多行文本框
        jta.setForeground(Color.red);
        jsp = new JScrollPane(jta);
        this.add(jsp, "Center");

        jtf = new JTextField(25);// 单行文本框
        jb = new JButton("发送");
        jb.addActionListener(this);
        jb.setForeground(Color.blue);

        JPanel jp = new JPanel();
        jp.add(jtf);
        jp.add(jb);
        this.add(jp, "South");

        this.setSize(350, 250);
        this.setLocationRelativeTo(null);
        // 实验 9：关闭聊天窗口时不能退出整个客户端
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setTitle(sender + " to " + receiver + " 的聊天界面");
        this.setIconImage(ImageLoader.load("images/duck2.gif").getImage());
        // 窗口关闭后从 FriendList 的缓存中移除，避免继续向已关闭窗口追加消息
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                FriendList.hmFriendChat.remove(sender + "to" + receiver, FriendChat.this);
            }
        });
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == jb) {
            String content = jtf.getText();
            if (content.trim().isEmpty()) {
                return;
            }

            // 实验 8：先在本窗口显示自己发送的内容
            jta.append(content + "\r\n");

            // 实验 15：创建聊天消息对象并发送到服务器
            Message mess = new Message();
            mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
            mess.setSender(sender);
            mess.setReceiver(receiver);
            mess.setContent(content);
            try {
                YychatClientConnection.send(mess);
            } catch (IOException ex) {
                jta.append("发送失败：" + ex.getMessage() + "\r\n");
            }
            jtf.setText("");
        }
    }

    /**
     * 实验 16：把服务器转发来的消息显示在聊天窗口中。
     * 实验 24：在消息上方显示服务器设置的发送时间。
     */
    public void append(Message mess) {
        if (mess.getSendTime() != null) {
            jta.append(mess.getSendTime().toString() + "\r\n");
        }
        jta.append(mess.getSender() + " 对你说：" + mess.getContent() + "\r\n");
    }
}
