package com.yychat.model;

/**
 * 实验 22：用户请求类型。
 * 客户端发送 User 对象时，用 userType 区分登录验证和注册。
 */
public interface UserType {
    String USER_LOGIN_VALIDATE = "1";
    String USER_REGISTER = "2";
}
