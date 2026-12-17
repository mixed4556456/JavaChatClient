package com.yychat.model;

import java.io.Serializable;

/**
 * 实验 14：服务器和客户端之间传递的消息对象。
 */
public class Message implements Serializable, MessageType {
    private static final long serialVersionUID = 1L;

    private String messageType;
    // 实验 15：聊天消息的发送者、接收者和内容
    private String sender;
    private String receiver;
    private String content;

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

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
