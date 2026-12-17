package com.JavaChatClient.view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.HashMap;
import javax.swing.*;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.Message;
import com.yychat.model.MessageType;
import com.yychat.model.User;
import com.yychat.model.UserType;

public class ClientLoginV2 extends JFrame implements ActionListener {
    // 实验 17：保存用户名对应的好友列表窗口
    public static HashMap<String, FriendList> hmFriendList = new HashMap<>();
    JLabel j1;// 定义标签组件
    JButton jb1, jb2, jb3;
    JPanel jp;

    // 定义登陆界面中间部分的组件
    JLabel j11, j12, j13, j14;
    JTextField jtf;
    JPasswordField jpf;
    JButton jb4;
    JCheckBox jc1, jc2;
    JPanel jp1, jp2, jp3;
    JTabbedPane jtp;

    public ClientLoginV2() {
        // 头像（北部）：统一用 ImageLoader 加载，避免依赖启动目录
        j1 = new JLabel(ImageLoader.load("images/head.gif"));
        this.add(j1, "North");

        // 创建登陆界面中间部分的组件
        j11 = new JLabel("YY 号码：", JLabel.CENTER);
        j12 = new JLabel("YY 密码：", JLabel.CENTER);
        j13 = new JLabel("忘记密码", JLabel.CENTER);
        j13.setForeground(Color.blue);// 设置字体蓝色
        j14 = new JLabel("申请密码保护", JLabel.CENTER);
        
        jb4 = new JButton(ImageLoader.load("images/clear.gif"));
        jtf = new JTextField();//定义
        jpf = new JPasswordField();//定义
        jc1 = new JCheckBox("隐身登陆");
        jc2 = new JCheckBox("记住密码");

        jp1 = new JPanel(new GridLayout(3, 3));// 设置网格布局模式
        // 在面板中添加9个组件
        jp1.add(j11);
        jp1.add(jtf);
        jp1.add(jb4);
        jp1.add(j12);
        jp1.add(jpf);
        jp1.add(j13);
        jp1.add(jc1);
        jp1.add(jc2);
        jp1.add(j14);

        jtp = new JTabbedPane();// 创建选项卡面板
        jtp.add(jp1, "YY号码");// 在选项卡中添加3个JPane1 面板
        jp2 = new JPanel();
        jp3 = new JPanel();
        jtp.add(jp2, "手机号码");
        jtp.add(jp3, "电子邮箱");

        this.add(jtp, "Center");// 选项卡面板添加到窗体中部
        jb1 = new JButton(ImageLoader.load("images/login.gif"));// 图片按钮
        jb1.addActionListener(this);// 实验 7：登录按钮注册监听器
        jb2 = new JButton(ImageLoader.load("images/register.gif"));// 注册按钮
        jb2.addActionListener(this);// 实验 22：注册按钮注册监听器
        jb3 = new JButton(ImageLoader.load("images/cancel.gif"));// 取消按钮

        jp = new JPanel();// 创建面板对象
        jp.add(jb1);// 在JPane1面板中添加按钮
        jp.add(jb2);// 默认FlowLayout流式布局
        jp.add(jb3);// 在JPane1面板中添加按钮3

        // jl=new JLabe1 ("JAVA教学聊天室")://文本标签
        this.add(jp, "South");// JPane1组件添加到窗体南部
        // this.setBounds (800,600,350,250)://设置窗体边界(位置和大小)
        this.setLocationRelativeTo(null);// 设置相对位置为null
        this.setSize(350, 250);// 窗体大小
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);// 点击窗体的关闭按钮时，退出程序
        this.setTitle("JAVA 教学聊天室");// 设置窗体标题
        this.setVisible(true);// 显示窗体可视化
    }

    /**
     * 实验 7：点击登录按钮，读取 YY 号码，打开好友列表并关闭登录窗口。
     * 实验 21：根据数据库返回的好友名字动态生成好友列表。
     * 实验 22：点击注册按钮，把新用户写入数据库。
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == jb2) {
            // 实验 22：读取用户名和密码，发送注册请求
            String name = jtf.getText().trim();
            String password = new String(jpf.getPassword()).trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入YY号码！");
                return;
            }
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入YY密码！");
                return;
            }
            if (name.length() > 20 || password.length() > 20) {
                JOptionPane.showMessageDialog(this, "YY号码和密码不能超过20个字符！");
                return;
            }
            User user = new User(name, password);
            user.setUserType(UserType.USER_REGISTER);
            if (YychatClientConnection.registerUser(user)) {
                JOptionPane.showMessageDialog(this, name + " 用户，注册成功了！");
            } else {
                JOptionPane.showMessageDialog(this, "用户名重复，请重新注册！");
            }
            return;
        }

        if (e.getSource() == jb1) {
            String name = jtf.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入YY号码！");
                return;
            }
            String password = new String(jpf.getPassword()).trim();
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入YY密码！");
                return;
            }
            // 实验 12/13：把用户名和密码封装成 User 发送给服务器
            User user = new User(name, password);
            user.setUserType(UserType.USER_LOGIN_VALIDATE);
            // 实验 21：登录验证消息的 content 保存数据库中的全部好友名字
            Message mess = YychatClientConnection.loginValidate1(user);
            if (mess != null
                    && MessageType.LOGIN_VALIDATE_SUCCESS.equals(mess.getMessageType())) {
                String allFriend = mess.getContent();
                // 实验 17：创建好友列表后保存到 HashMap，并请求在线好友名单
                FriendList friendList = new FriendList(name, allFriend);
                hmFriendList.put(name, friendList);
                sendOnlineFriendRequest(name);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "密码错误，请重新登陆！");
            }
        }
    }

    /**
     * 实验 17：向服务器请求在线好友名字。
     */
    private void sendOnlineFriendRequest(String name) {
        try {
            Message request = new Message();
            request.setSender(name);
            request.setMessageType(MessageType.REQUEST_ONLINE_FRIEND);
            YychatClientConnection.send(request);

            // 实验 18：通知服务器自己上线，让其他在线用户激活自己的图标
            Message newOnline = new Message();
            newOnline.setSender(name);
            newOnline.setMessageType(MessageType.NEW_ONLINE_TO_ALL_FRIEND);
            YychatClientConnection.send(newOnline);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // 构造函数里已完成 setVisible(true)，这里只需在 EDT 上创建窗口
        SwingUtilities.invokeLater(ClientLoginV2::new);
    }
}