@echo off
cd /d "%~dp0.."
if not exist "out\com\JavaChatClient\view\ClientLoginV2.class" call "%~dp0build.cmd"
java -cp "out;lib/*" com.JavaChatClient.view.ClientLoginV2
