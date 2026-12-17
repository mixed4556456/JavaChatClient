package com.JavaChatClient.view;

import java.awt.*;          // BorderLayout / GridLayout / CardLayout 在这里
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.*;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.Message;
import com.yychat.model.MessageType;

// 继承 JFrame 作为主窗口
public class FriendList extends JFrame implements ActionListener, MouseListener {

    // ================= 定义卡片 1 (好友面板) 中的组件 =================
    JPanel friendPanel; // 卡片 1 中组件的容器
    JButton myFriendButton1;
    JButton myStrangerButton1;
    JButton blackListButton1;
    JScrollPane friendListScrollPane; // 好友列表的滚动条面板
    JPanel friendListPanel; // 好友列表面板
    final int MYFRIENDCOUNT = 50; // 最多显示 50 个好友
    JLabel friendLabel[] = new JLabel[MYFRIENDCOUNT]; // 定义好友图标数组
    // 实验 21：用好友名字快速找到对应图标，供在线状态激活使用
    final HashMap<String, JLabel> friendLabelByName = new HashMap<>();
    final List<String> friendNames = new ArrayList<>();
    // 实验 23：添加好友面板和按钮
    JPanel addFriendPanel;
    JButton addFriendButton;

    // ================= 定义卡片 2 (陌生人面板) 中的组件 =================
    JPanel strangerPanel; // 卡片 2 中组件的容器
    JButton myFriendButton2;
    JButton myStrangerButton2;
    JButton blackListButton2;
    JScrollPane strangerListScrollPane; // 陌生人的滚动条面板
    JPanel strangerListPanel; // 陌生人列表面板
    final int STRANGERCOUNT = 20; // 20个陌生人
    JLabel strangerLabel[] = new JLabel[STRANGERCOUNT];

    // 实验 7：登录成功后传入当前用户的名字
    String name;
    // 实验 21：当前用户的全部好友名字字符串
    String allFriend;
    // 实验 16：保存“当前用户to好友”对应的聊天窗口
    public static final HashMap<String, FriendChat> hmFriendChat = new HashMap<>();

    public FriendList() {
        this("测试用户", "");
    }

    public FriendList(String name) {
        this(name, "");
    }

    /**
     * 实验 21：FriendList 根据数据库返回的好友名字构造好友列表。
     */
    public FriendList(String name, String allFriend) {
        this.name = name;
        this.allFriend = allFriend;
        // 卡片布局：提前声明，方便下面的按钮监听器直接捕获
        CardLayout cl = new CardLayout();

        // 1. 创建卡片 1 (好友面板) 中的组件
        friendPanel = new JPanel(new BorderLayout()); // 卡片 1 设置边界布局模式

        // 实验 23：添加好友按钮和“我的好友”放在卡片 1 顶部
        addFriendPanel = new JPanel(new GridLayout(2, 1));
        addFriendButton = new JButton("添加好友");
        addFriendButton.addActionListener(this);
        myFriendButton1 = new JButton("我的好友");
        addFriendPanel.add(addFriendButton);
        addFriendPanel.add(myFriendButton1);
        friendPanel.add(addFriendPanel, "North");

        // 创建中间的好友列表滚动条面板
        // 实验 21：个数由数据库返回的好友名字决定，不再固定显示 50 个
        friendListPanel = new JPanel(new GridLayout(1, 1));
        buildFriendLabels(allFriend);

        // 创建滚动面板并将列表放入
        friendListScrollPane = new JScrollPane(friendListPanel);
        // 好友滚动条添加到卡片 1 的中部
        friendPanel.add(friendListScrollPane, "Center");

        myStrangerButton1 = new JButton("陌生人");
        blackListButton1 = new JButton("黑名单");

        // 为了容纳 myStrangerButton1 和 blackListButton1 定义一个新 JPanel 面板
        // 2行 1 列的网格布局
        JPanel stranger_BlackPanel = new JPanel(new GridLayout(2, 1));

        stranger_BlackPanel.add(myStrangerButton1);
        stranger_BlackPanel.add(blackListButton1);

        // 添加到卡片 1 的南部
        friendPanel.add(stranger_BlackPanel, "South");

        // 2. 创建卡片 2 (陌生人面板) 中的组件
        strangerPanel = new JPanel(new BorderLayout());

        myFriendButton2 = new JButton("我的好友");
        myStrangerButton2 = new JButton("陌生人");

        // 为了容纳 myFriendButton2 和 myStrangerButton2 定义一个新 JPanel 面板
        // 2行 1 列的网格布局
        JPanel friend_strangerPanel = new JPanel(new GridLayout(2, 1));

        friend_strangerPanel.add(myFriendButton2);
        friend_strangerPanel.add(myStrangerButton2);

        // 添加到卡片 2 的北部
        strangerPanel.add(friend_strangerPanel, "North");

        // 创建中间的陌生人列表滚动条面板
        strangerListPanel = new JPanel(new GridLayout(STRANGERCOUNT, 1));

        for (int i = 0; i < strangerLabel.length; i++) {
            // 这里图片路径固定为 tortoise.gif，与上面好友列表不同
            strangerLabel[i] = new JLabel(i + "号陌生人", ImageLoader.load("images/tortoise.gif"), JLabel.LEFT);
            strangerListPanel.add(strangerLabel[i]);
        }

        strangerListScrollPane = new JScrollPane(strangerListPanel);
        // 陌生人滚动条添加到卡片 2 的中部
        strangerPanel.add(strangerListScrollPane, "Center");

        blackListButton2 = new JButton("黑名单");
        // 添加到卡片 2 的南部
        strangerPanel.add(blackListButton2, "South");

        // 3. 卡片布局（cl 已在构造函数开头创建）
        this.setLayout(cl); // 窗体设置为卡片布局

        // 向窗体中添加卡片
        this.add(friendPanel, "card1");
        this.add(strangerPanel, "card2");

        // 在窗体中显示卡片 1，默认显示卡片 1
        cl.show(this.getContentPane(), "card1");

        // 4. 为卡片切换按钮绑定事件
        //    卡片 1 底部“陌生人” -> 卡片 2
        myStrangerButton1.addActionListener(this);
        //    卡片 2 顶部“我的好友” -> 卡片 1
        myFriendButton2.addActionListener(this);

        // 设置窗口图标
        this.setIconImage(ImageLoader.load("images/duck2.gif").getImage());

        // 设置窗口基本属性（建议补充，否则窗口可能不显示）
        this.setTitle(name + " 的好友列表");
        this.setSize(300, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    /**
     * 实验 21：解析服务器返回的 " 大海 蓝天" 形式好友名字，并重绘好友列表。
     */
    private void buildFriendLabels(String allFriend) {
        friendListPanel.removeAll();
        friendLabelByName.clear();
        friendNames.clear();
        for (int i = 0; i < friendLabel.length; i++) {
            friendLabel[i] = null;
        }

        String trimmed = allFriend == null ? "" : allFriend.trim();
        if (!trimmed.isEmpty()) {
            String[] names = trimmed.split("\\s+");
            for (String friendName : names) {
                if (!friendName.isEmpty()) {
                    friendNames.add(friendName);
                }
            }
        }

        int count = friendNames.size();
        friendListPanel.setLayout(new GridLayout(Math.max(1, count), 1));
        if (count == 0) {
            JLabel emptyLabel = new JLabel("暂无好友", JLabel.CENTER);
            emptyLabel.setEnabled(false);
            friendListPanel.add(emptyLabel);
            return;
        }

        for (int i = 0; i < count && i < friendLabel.length; i++) {
            String friendName = friendNames.get(i);
            // 实验 17：好友图标使用固定图片，全部默认是非激活状态
            String imageStr = "images/" + (i % 6) + ".jpg";
            ImageIcon imageIcon = ImageLoader.load(imageStr);
            JLabel label = new JLabel(friendName, imageIcon, JLabel.LEFT);
            label.setEnabled(false);
            // 实验 9：好友标签响应鼠标悬停和双击
            label.addMouseListener(this);
            friendLabel[i] = label;
            friendLabelByName.put(friendName, label);
            friendListPanel.add(label);
        }
    }

    /**
     * 实验 23：好友列表发生变化（例如添加好友成功）后刷新界面。
     */
    public void showAllFriend(String allFriend) {
        this.allFriend = allFriend;
        buildFriendLabels(allFriend);
        friendListPanel.revalidate();
        friendListPanel.repaint();
    }

    /**
     * 实验 6/9：在“我的好友”和“陌生人”两张卡片之间切换。
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addFriendButton) {
            // 实验 23：输入新好友名字，并发送添加好友请求
            String newFriend = JOptionPane.showInputDialog(this, "请输入新好友的名字：");
            if (newFriend != null && !newFriend.trim().isEmpty()) {
                Message addFriendMess = new Message();
                addFriendMess.setSender(name);
                addFriendMess.setContent(newFriend.trim());
                addFriendMess.setMessageType(MessageType.ADD_NEW_FRIEND);
                try {
                    YychatClientConnection.send(addFriendMess);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
            return;
        }

        CardLayout cl = (CardLayout) this.getContentPane().getLayout();
        if (e.getSource() == myFriendButton2) {
            cl.show(this.getContentPane(), "card1");
        }
        if (e.getSource() == myStrangerButton1) {
            cl.show(this.getContentPane(), "card2");
        }
    }

    /**
     * 实验 9：双击好友标签，打开与该好友的聊天窗口。
     * 实验 23：添加好友按钮的事件处理。
     */
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2 && e.getSource() instanceof JLabel label) {
            String toName = label.getText();
            // 实验 15/16：创建聊天窗口并保存到 HashMap 中
            openChatWindow(toName);
        }
    }

    /**
     * 实验 17/21：根据服务器返回的在线好友名字字符串，激活对应好友图标。
     */
    public void activeOnLineFriendIcon(Message mess) {
        if (mess == null || mess.getContent() == null) {
            return;
        }
        String onlineFriend = mess.getContent().trim();
        if (onlineFriend.isEmpty()) {
            return;
        }
        // 课程格式为 " 大海 蓝天"，用空格分隔
        for (String onlineFriendName : onlineFriend.split("\\s+")) {
            activeNewOnLineFriendIcon(onlineFriendName);
        }
    }

    /**
     * 实验 18/21：有新的用户上线时，按名字激活其好友图标。
     */
    public void activeNewOnLineFriendIcon(String newOnlineFriend) {
        if (newOnlineFriend == null) {
            return;
        }
        JLabel label = friendLabelByName.get(newOnlineFriend.trim());
        if (label != null) {
            label.setEnabled(true);
        }
    }

    /**
     * 创建或复用与某个好友的聊天窗口。
     */
    public FriendChat openChatWindow(String toName) {
        String key = name + "to" + toName;
        FriendChat fc = hmFriendChat.get(key);
        if (fc == null || !fc.isDisplayable()) {
            fc = new FriendChat(name, toName);
            hmFriendChat.put(key, fc);
        } else {
            fc.toFront();
        }
        return fc;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        if (e.getSource() instanceof JLabel label) {
            label.setForeground(Color.red); // 鼠标进入时好友名字变为红色
        }
    }

    @Override
    public void mouseExited(MouseEvent e) {
        if (e.getSource() instanceof JLabel label) {
            label.setForeground(Color.blue); // 鼠标离开时好友名字变为蓝色
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    public static void main(String[] args) {
        new FriendList("测试用户");
    }
}
