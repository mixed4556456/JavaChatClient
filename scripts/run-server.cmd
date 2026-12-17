@echo off
cd /d "%~dp0.."
if not exist "out\com\yychat\view\StartServer.class" call "%~dp0build.cmd"
java -cp "out;lib/*" com.yychat.view.StartServer
