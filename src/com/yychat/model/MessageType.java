package com.yychat.model;

/**
 * 实验 14：登录验证结果消息类型。
 */
public interface MessageType {
    String LOGIN_VALIDATE_SUCCESS = "1";
    String LOGIN_VALIDATE_FAILURE = "2";
    // 实验 15：普通聊天消息
    String COMMON_CHAT_MESSAGE = "3";
    // 实验 17：请求在线好友名单 / 服务器返回在线好友名单
    String REQUEST_ONLINE_FRIEND = "4";
    String RESPONSE_ONLINE_FRIEND = "5";
    // 实验 18：客户端通知服务器自己上线 / 服务器通知在线用户有新用户上线
    String NEW_ONLINE_TO_ALL_FRIEND = "6";
    String NEW_ONLINE_FRIEND = "7";
    // 实验 22：用户注册成功 / 失败（用户名重复等）
    String USER_REGISTER_SUCCESS = "8";
    String USER_REGISTER_FAILURE = "9";
    // 实验 23：添加好友请求及三种结果
    String ADD_NEW_FRIEND = "10";
    String ADD_NEW_FRIEND_FAILURE_NO_USER = "11";
    String ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND = "12";
    String ADD_NEW_FRIEND_SUCCESS = "13";
}
