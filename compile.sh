#!/bin/sh
mkdir -p bin
javac -cp "lib/*" -d bin src/lifelink/*.java
