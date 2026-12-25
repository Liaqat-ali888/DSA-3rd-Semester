@echo off
if not exist bin mkdir bin
javac -cp "lib\*" -d bin src\lifelink\*.java
