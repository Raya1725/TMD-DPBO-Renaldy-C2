#!/bin/bash
set -e
cd "$(dirname "$0")"
rm -rf /tmp/eco-out
javac -cp "lib/mysql-connector-j-26.7.0.jar" -d /tmp/eco-out model/*.java intent/*.java view/*.java Main.java
java -cp "/tmp/eco-out:lib/mysql-connector-j-26.7.0.jar" Main