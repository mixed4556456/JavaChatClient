package com.yychat.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 实验 14：服务器和客户端之间传递的消息对象。
 * 实验 24：增加消息发送时间 sendTime。
 */
public class Message implements Serializable, MessageType {
    private static final long serialVersionUID = 1L;

    private String messageType;
    // 实验 15：聊天消息的发送者、接收者和内容
    private String sender;
    private String receiver;
    private String content;
    // 实验 24：服务器发送消息时写入发送时间
    private Date sendTime;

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

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }
}
