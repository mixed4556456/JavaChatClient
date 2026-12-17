package com.yychat.model;

import java.io.Serializable;

/**
 * 实验 14：服务器和客户端之间传递的消息对象。
 */
public class Message implements Serializable, MessageType {
    private static final long serialVersionUID = 1L;

    private String messageType;

    public Message() {
    }

    public Message(String messageType) {
        this.messageType = messageType;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
}
