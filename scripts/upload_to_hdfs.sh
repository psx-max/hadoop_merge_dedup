#!/bin/bash
# 上传数据到 HDFS
set -e

SD="$(cd "$(dirname "$0")" && pwd)"
PD="$(cd "$SD/.." && pwd)"
DD="$PD/data"

HDFS_BASE="/user/hadoop/retail"
HDFS_IN="$HDFS_BASE/input"

echo "上传数据到 HDFS"

hdfs dfs -mkdir -p "$HDFS_IN"

# 上传 products.csv
if [ -f "$DD/products.csv" ]; then
    hdfs dfs -put -f "$DD/products.csv" "$HDFS_IN/"
    echo "products.csv -> $HDFS_IN/"
fi

# 上传 transactions.csv
if [ -f "$DD/transactions.csv" ]; then
    hdfs dfs -put -f "$DD/transactions.csv" "$HDFS_IN/"
    echo "transactions.csv -> $HDFS_IN/"
fi

echo "HDFS 文件列表:"
hdfs dfs -ls -h "$HDFS_IN/"
echo "完成"
