package com.yychat.control;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * YYchat 服务器端核心类。
 * 实验 11：启动服务器，监听 3456 端口。
 * 实验 16：保存在线用户，供聊天消息转发使用。
 */
public class YychatServer {
    public static final int PORT = 3456;

    // 实验 16：在线用户 -> Socket / 对象输出流
    public static final Map<String, Socket> hmSocket = new ConcurrentHashMap<>();
    public static final Map<String, ObjectOutputStream> hmOut = new ConcurrentHashMap<>();

    private final int port;
    private ServerSocket serverSocket;
    private volatile boolean running;
    private Thread acceptThread;

    public YychatServer() {
        this(PORT);
    }

    public YychatServer(int port) {
        this.port = port;
    }

    public synchronized void start() throws IOException {
        if (running) {
            return;
        }
        serverSocket = new ServerSocket(port);
        running = true;
        acceptThread = new Thread(this::acceptLoop, "yychat-accept");
        acceptThread.setDaemon(true);
        acceptThread.start();
        System.out.println("服务器启动成功，正在监听 " + serverSocket.getLocalPort() + " 端口");
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                System.out.println("客户端连接成功：" + socket);
                // 实验 13：每个客户端连接由独立的接收线程处理
                new ServerReceiverThread(socket).start();
            } catch (IOException e) {
                if (running) {
                    e.printStackTrace();
                }
            }
        }
    }

    public synchronized void stop() {
        if (!running) {
            return;
        }
        running = false;
        try {
            serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 关闭所有在线客户端连接
        for (Socket socket : hmSocket.values()) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
        hmSocket.clear();
        hmOut.clear();
    }

    public boolean isRunning() {
        return running;
    }

    public int getPort() {
        return serverSocket == null ? port : serverSocket.getLocalPort();
    }

    public static void main(String[] args) throws IOException {
        new YychatServer().start();
    }
}
