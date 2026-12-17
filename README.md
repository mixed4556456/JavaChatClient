# JavaChatClient - YY 聊天室

这是一个使用 Java Swing + Socket + JDBC 实现的桌面聊天程序，按课程实验 1～24 逐项完成，并持久化用户、好友关系和聊天消息。

- 仓库地址：<https://github.com/mixed4556456/JavaChatClient>
- 客户端主入口：`com.JavaChatClient.view.ClientLoginV2`
- 服务器入口：`com.yychat.view.StartServer`
- 默认服务端口：`3456`

## 已实现功能

- 登录、注册、好友列表、双击好友打开聊天窗口
- 在线好友图标激活、新用户上线广播
- 登录验证、注册、好友列表、添加好友、聊天消息全部走数据库
- 添加好友时校验用户是否存在、是否已经是好友，成功后即时刷新好友列表
- 互为好友时双方都能看到对方并聊天
- 聊天消息带服务器时间显示，并保存到 `message` 表
- 服务器界面支持“启动服务器”和“停止服务器”

## 运行环境

- JDK 21（项目使用 `--release 21` 编译）
- Windows（仓库自带 `scripts/*.cmd`）
- 不需要 Maven / Gradle
- 数据库驱动已放在 `lib/`：
  - `mysql-connector-j-8.4.0.jar`
  - `h2-2.3.232.jar`

## 快速开始

### 1. 编译

在项目根目录执行：

```bat
scripts\build.cmd
```

或者：

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build.ps1
```

编译结果输出到 `out/`，并会自动复制 `src/images`。

### 2. 启动服务器

```bat
scripts\run-server.cmd
```

然后在“YYchat 服务器”窗口点击 **启动服务器**。点击 **停止服务器** 可以停止监听并断开当前在线连接。

也可以直接执行：

```bat
java -cp "out;lib/*" com.yychat.view.StartServer
```

### 3. 启动客户端

```bat
scripts\run-client.cmd
```

需要同时演示两个用户时，再运行一次 `scripts\run-client.cmd` 即可启动第二个客户端。

也可以直接执行：

```bat
java -cp "out;lib/*" com.JavaChatClient.view.ClientLoginV2
```

> 请使用 `ClientLoginV2` 作为客户端入口，旧的 `ClientLogin` 仅保留历史代码。

## 数据库说明

### 方式一：使用 MySQL

1. 确保 MySQL 已启动。
2. 执行 `sql/yychat2022s.sql`，创建 `yychat2022s` 数据库以及 `user`、`userrelation`、`message` 三张表，并插入示例数据。
3. 默认连接参数：
   - 地址：`127.0.0.1:3306`
   - 数据库：`yychat2022s`
   - 用户：`root`
   - 密码：空

如果本机 MySQL 的账号密码不同，可在启动服务器时通过 JVM 参数覆盖：

```bat
java -cp "out;lib/*" ^
  -Dyychat.db.url="jdbc:mysql://127.0.0.1:3306/yychat2022s?useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai" ^
  -Dyychat.db.user=root ^
  -Dyychat.db.password=你的密码 ^
  com.yychat.view.StartServer
```

### 方式二：无需 MySQL，自动使用 H2

如果服务器无法连接默认 MySQL，会自动回退到项目目录下的 H2 文件数据库：

```text
data/yychat.mv.db
```

H2 回退模式会自动建表并写入示例数据，因此不装 MySQL 也可以直接编译、启动和演示。`data/` 已加入 `.gitignore`。

如需显式指定 H2，可在启动命令中加入：

```bat
java -cp "out;lib/*" ^
  -Dyychat.db.driver=org.h2.Driver ^
  -Dyychat.db.url="jdbc:h2:file:./data/yychat;MODE=MySQL;NON_KEYWORDS=USER;DATABASE_TO_LOWER=TRUE" ^
  -Dyychat.db.user=sa ^
  -Dyychat.db.password= ^
  com.yychat.view.StartServer
```

## 示例账号

| 用户名 | 密码 |
| --- | --- |
| `pdh` | `123456` |
| `大海` | `你好` |
| `蓝天` | `123` |
| `白云` | `123` |

示例好友关系：`pdh` 与 `大海`、`蓝天` 互为好友；`白云` 可用于演示“添加好友”。

## 常用操作流程

1. 启动服务器。
2. 启动两个客户端。
3. 用 `pdh / 123456` 和 `大海 / 你好` 分别登录。
4. 在好友列表中可以看到对方图标被激活（头像启用）。
5. 双击好友名字打开聊天窗口，输入消息后点击发送。
6. 对方窗口会显示发送时间和 `xxx 对你说：...`。
7. 也可以点击 **添加好友**，输入 `白云`，成功后好友列表立即刷新。
8. 在登录界面点击注册按钮，可以注册新用户；重复用户名会注册失败。

## 目录结构

```text
src/com/JavaChatClient/view/   客户端界面（登录、好友列表、聊天窗口）
src/com/yychat/view/           服务器界面
src/com/yychat/control/        Socket 连接、收发线程、服务器、DBUtil
src/com/yychat/model/          User、UserType、Message、MessageType
src/images/                    界面图片素材
lib/                           MySQL 与 H2 JDBC 驱动
sql/yychat2022s.sql            MySQL 建库、建表和示例数据脚本
scripts/                       编译与启动脚本
out/                           编译输出（不提交）
```

## 实验完成清单

| 实验 | 内容 | 主要位置 |
| --- | --- | --- |
| 1 | 第一个简单窗体程序 | `ClientLoginV2` 等早期界面 |
| 2 | 创建登录窗体（1） | `ClientLoginV2` |
| 3 | 创建登录窗体（2）并增加中间选项卡 | `ClientLoginV2` |
| 4 | 创建好友列表（1）实现卡片布局 | `FriendList` |
| 5 | 创建好友列表（2）实现两张卡片中的列表 | `FriendList` |
| 6 | 我的好友和陌生人两张卡片切换 | `FriendList.actionPerformed` |
| 7 | 从登录界面切换到好友列表 | `ClientLoginV2.actionPerformed` |
| 8 | 实现好友聊天界面 | `FriendChat` |
| 9 | 好友列表双击打开聊天窗口、悬停高亮 | `FriendList.mouseClicked` |
| 10 | 实现服务器端界面 | `StartServer` |
| 11 | 启动服务器并监听 3456 端口 | `YychatServer` |
| 12 | 客户端连接服务器 | `YychatClientConnection.connect` |
| 13 | 客户端通过 Socket 发送 User 对象 | `YychatClientConnection.loginValidate1` |
| 14 | 服务器端登录验证并返回结果 | `ServerReceiverThread` |
| 15 | 客户端发送聊天消息到服务器 | `FriendChat.actionPerformed` |
| 16 | 服务器转发聊天消息并由接收线程显示 | `ServerReceiverThread`、`ClientReceiverThread` |
| 17 | 激活在线好友图标 | `FriendList.activeOnLineFriendIcon` |
| 18 | 新用户上线时通知并激活图标 | `ServerReceiverThread`、`ClientReceiverThread` |
| 19 | 使用数据库 `user` 表实现登录验证 | `DBUtil.loginValidate` |
| 20 | 登录验证数据库代码封装为 `DBUtil` | `DBUtil` |
| 21 | 使用数据库中的好友更新好友列表 | `DBUtil.seekAllFriend`、`FriendList(name, allFriend)` |
| 22 | 注册新用户到 `user` 表 | `UserType`、`YychatClientConnection.registerUser` |
| 23 | 添加新好友后更新好友列表 | `DBUtil.seekFriend`、`insertIntoFriend`、`FriendList.showAllFriend` |
| 24 | 保存聊天消息到 `message` 表并显示发送时间 | `DBUtil.saveMessage`、`Message.sendTime`、`FriendChat.append` |

实验 7～24 均在 Git 历史中有独立提交，并按实验顺序推送到 GitHub。

## 其他说明

- 修改服务端口可加 `-Dyychat.port=端口号`；修改服务器地址可加 `-Dyychat.host=主机`。
- 在线用户和输出流保存在 `YychatServer.hmSocket`、`YychatServer.hmOut` 中。
- 每收到一条普通聊天消息，服务器先写入 `message` 表，再转发给接收方。
- `message.content` 按课程结构使用 `VARCHAR(255)`；过长内容可能无法写入数据库。
- H2 回退文件已存在时不会重复写入示例数据；如需重置本地演示数据，删除 `data/` 目录后重新启动服务器。
