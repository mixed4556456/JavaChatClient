package com.yychat.view;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import com.yychat.control.YychatServer;

/**
 * 实验 10：服务器端界面。
 * 实验 11：点击“启动服务器”后创建 YychatServer 并监听 3456 端口。
 * 补充：点击“停止服务器”可关闭监听并断开当前在线用户。
 */
public class StartServer extends JFrame implements ActionListener {
    JButton jb1;
    JButton jb2;
    YychatServer server;

    public StartServer() {
        jb1 = new JButton("启动服务器");
        jb1.addActionListener(this);// 实验 11：在启动按钮上添加动作监听器
        jb1.setFont(new Font("宋体", Font.BOLD, 25));
        jb2 = new JButton("停止服务器");
        jb2.addActionListener(this);
        jb2.setFont(new Font("宋体", Font.BOLD, 25));

        this.setLayout(new GridLayout(1, 2));// 网格布局
        this.add(jb1);
        this.add(jb2);
        this.setSize(400, 100);
        this.setLocationRelativeTo(null);
        this.setIconImage(loadIcon());
        this.setTitle("YYchat 服务器");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    private Image loadIcon() {
        URL url = StartServer.class.getResource("/images/duck2.gif");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        return new ImageIcon("src/images/duck2.gif").getImage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == jb1) {
            try {
                if (server == null || !server.isRunning()) {
                    server = new YychatServer();
                    server.start();
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "服务器启动失败：" + ex.getMessage());
            }
        } else if (e.getSource() == jb2) {
            if (server != null && server.isRunning()) {
                server.stop();
                System.out.println("服务器已停止");
            }
        }
    }

    public static void main(String[] args) {
        new StartServer();
    }
}
