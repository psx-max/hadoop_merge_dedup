#!/bin/bash
# 运行合并+去重
set -e

PD="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$PD/jar/retail.jar"

HDFS_IN="/user/hadoop/retail/input"
HDFS_OUT="/user/hadoop/retail/output"

[ ! -f "$JAR" ] && { echo "retail.jar 不存在，先运行 build.sh"; exit 1; }

# 清理旧输出
hdfs dfs -rm -r -f "$HDFS_OUT" 2>/dev/null || true

echo "运行合并+去重..."
hadoop jar "$JAR" Main "$HDFS_IN" "$HDFS_OUT"

echo ""
echo "结果:"
hdfs dfs -ls "$HDFS_OUT"

echo ""
echo "前20行:"
hdfs dfs -cat "$HDFS_OUT/part-r-00000" 2>/dev/null | head -20
