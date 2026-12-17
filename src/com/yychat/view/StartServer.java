package com.yychat.view;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;

/**
 * 实验 10：服务器端界面。
 * 窗口里只有“启动服务器”和“停止服务器”两个按钮。
 */
public class StartServer extends JFrame {
    JButton jb1;
    JButton jb2;

    public StartServer() {
        jb1 = new JButton("启动服务器");
        jb1.setFont(new Font("宋体", Font.BOLD, 25));
        jb2 = new JButton("停止服务器");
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

    public static void main(String[] args) {
        new StartServer();
    }
}
