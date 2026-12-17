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
}
