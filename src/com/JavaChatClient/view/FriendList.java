package com.JavaChatClient.view;

import java.awt.*;          // BorderLayout / GridLayout / CardLayout 在这里
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashMap;
import javax.swing.*;
import com.yychat.model.Message;

// 继承 JFrame 作为主窗口
public class FriendList extends JFrame implements ActionListener, MouseListener {

    // ================= 定义卡片 1 (好友面板) 中的组件 =================
    JPanel friendPanel; // 卡片 1 中组件的容器
    JButton myFriendButton1;
    JButton myStrangerButton1;
    JButton blackListButton1;
    JScrollPane friendListScrollPane; // 好友列表的滚动条面板
    JPanel friendListPanel; // 好友列表面板
    final int MYFRIENDCOUNT = 50; // 50个好友
    JLabel friendLabel[] = new JLabel[MYFRIENDCOUNT]; // 定义好友图标数组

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
    // 实验 16：保存“当前用户to好友”对应的聊天窗口
    public static final HashMap<String, FriendChat> hmFriendChat = new HashMap<>();

    public FriendList() {
        this("测试用户");
    }

    public FriendList(String name) {
        this.name = name;
        // 卡片布局：提前声明，方便下面的按钮监听器直接捕获
        CardLayout cl = new CardLayout();

        // 1. 创建卡片 1 (好友面板) 中的组件
        friendPanel = new JPanel(new BorderLayout()); // 卡片 1 设置边界布局模式

        myFriendButton1 = new JButton("我的好友");
        friendPanel.add(myFriendButton1, "North"); // 把我的好友按钮添加到卡片 1 的北部

        // 创建中间的好友列表滚动条面板
        // 好友列表面板 50 行 1 列
        friendListPanel = new JPanel(new GridLayout(MYFRIENDCOUNT, 1));
        
        for (int i = 0; i < friendLabel.length; i++) {
            // 实验 17：好友图标使用固定图片，全部默认是非激活状态
            String imageStr = "images/" + (i % 6) + ".jpg";
            ImageIcon imageIcon = ImageLoader.load(imageStr);
            
            // 创建标签：显示 "i号好友" 和对应的固定头像，左对齐
            friendLabel[i] = new JLabel(i + "号好友", imageIcon, JLabel.LEFT);
            // 实验 19：数据库用户名为非数字，暂时取消按编号激活自己的图标
            // if (!name.equals(String.valueOf(i))) {
            //     friendLabel[i].setEnabled(false);
            // }
            friendLabel[i].setEnabled(false);
            // 实验 9：好友标签响应鼠标悬停和双击
            friendLabel[i].addMouseListener(this);
            
            // 好友图标添加到好友列表面板中
            friendListPanel.add(friendLabel[i]);
        }

        // 创建滚动面板并将列表放入
        //friendListScrollPane=new JScrollPane () ; 
        //friendListscrollPane add (friendListPane1);//不能用这种方法把好友列表添加到滚动条面板
        // 注意：不能直接用 add，必须通过构造函数或 setViewportView 添加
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
        // cl.show(this.getContentPane(), "card2"); // 如果想默认显示卡片 2 可取消注释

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
     * 实验 6/9：在“我的好友”和“陌生人”两张卡片之间切换。
     */
    @Override
    public void actionPerformed(ActionEvent e) {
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
     * 实验 17：根据服务器返回的在线好友名字字符串，激活对应好友图标。
     * 当前版本好友名字是数字编号。
     */
    public void activeOnLineFriendIcon(Message mess) {
        // 实验 19：用户名为数据库中的字符串，在线图标激活代码暂时注释掉
        // String onlineFriend = mess.getContent();
        // if (onlineFriend == null) {
        //     return;
        // }
        // String[] onlineFriendName = onlineFriend.split(" ");
        // for (int i = 1; i < onlineFriendName.length; i++) {
        //     try {
        //         int index = Integer.parseInt(onlineFriendName[i].trim());
        //         if (index >= 0 && index < friendLabel.length) {
        //             friendLabel[index].setEnabled(true);
        //         }
        //     } catch (NumberFormatException ignored) {
        //     }
        // }
    }

    /**
     * 实验 18：有新的用户上线时，激活其好友图标。
     */
    public void activeNewOnLineFriendIcon(String newOnlineFriend) {
        // 实验 19：用户名为数据库中的字符串，新上线图标激活代码暂时注释掉
        // try {
        //     int index = Integer.parseInt(newOnlineFriend.trim());
        //     if (index >= 0 && index < friendLabel.length) {
        //         friendLabel[index].setEnabled(true);
        //     }
        // } catch (NumberFormatException ignored) {
        // }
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
    