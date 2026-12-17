package com.JavaChatClient.view;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * 实验 8：好友聊天界面。
 * 点击“发送”后，把输入框中的内容追加到聊天显示区域。
 */
public class FriendChat extends JFrame implements ActionListener {
    JTextArea jta;
    JScrollPane jsp;
    JTextField jtf;
    JButton jb;

    public FriendChat() {
        this("聊天界面", false);
    }

    /**
     * 实验 9：由好友列表双击打开，形参格式为“发送者 to 接收者”。
     */
    public FriendChat(String oneToAnother) {
        this(oneToAnother, true);
    }

    private FriendChat(String title, boolean appendSuffix) {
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
        // 实验 9：关闭聊天窗口时不能退出整个客户端，主窗口要继续保留
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setTitle(appendSuffix ? title + " 的聊天界面" : title);
        this.setIconImage(ImageLoader.load("images/duck2.gif").getImage());
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == jb) {
            jta.append(jtf.getText() + "\r\n");
            jtf.setText("");
        }
    }

    public static void main(String[] args) {
        new FriendChat();
    }
}
