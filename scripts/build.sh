#!/bin/bash
# 编译打包
set -e

PD="$(cd "$(dirname "$0")/.." && pwd)"
CD="$PD/code"
BD="$PD/build"

# 检查环境
[ -z "$JAVA_HOME" ] && { echo "JAVA_HOME 未设置"; exit 1; }
[ -z "$HADOOP_HOME" ] && { echo "HADOOP_HOME 未设置"; exit 1; }

rm -rf "$BD" "$PD/jar"
mkdir -p "$BD/classes" "$PD/jar"

CP=$($HADOOP_HOME/bin/hadoop classpath)

echo "编译 Java 源文件..."
javac -encoding UTF-8 -source 1.8 -target 1.8 \
    -cp "$CP" \
    -d "$BD/classes" \
    "$CD"/DedupMap.java "$CD"/DedupRed.java \
    "$CD"/MergeMap.java "$CD"/MergeRed.java \
    "$CD"/Main.java

echo "打包 jar..."
cd "$BD/classes"
echo "Main-Class: Main" > "$BD/manifest.txt"
jar cfm "$PD/jar/retail.jar" "$BD/manifest.txt" *.class

echo "完成: jar/retail.jar ($(stat -c%s "$PD/jar/retail.jar" 2>/dev/null || stat -f%z "$PD/jar/retail.jar") bytes)"
