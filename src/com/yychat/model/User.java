package com.yychat.model;

import java.io.Serializable;

/**
 * 实验 13：登录用户信息，作为客户端发送给服务器的第一个对象。
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userName;
    private String password;

    public User() {
    }

    public User(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
