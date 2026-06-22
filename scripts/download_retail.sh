#!/bin/bash
# 下载 UCI Online Retail 数据集
set -e

DATA_DIR="../data"
URL="https://archive.ics.uci.edu/static/public/352/online+retail.zip"

echo "下载 UCI Online Retail 数据集"

mkdir -p "$DATA_DIR"
cd "$DATA_DIR"

if [ ! -f "online_retail.xlsx" ]; then
    echo "下载中..."
    wget "$URL" -O retail.zip
    unzip -o retail.zip
    echo "下载完成"
else
    echo "已存在，跳过"
fi

# 转 csv (如果需要)
if [ -f "online_retail.xlsx" ] && [ ! -f "online_retail.csv" ]; then
    echo "转换为 CSV..."
    python3 -c "
import pandas as pd
df = pd.read_excel('online_retail.xlsx')
df.to_csv('online_retail.csv', index=False)
print(f'online_retail.csv: {len(df)} 行')
"
fi

echo "完成"
ls -lh "$DATA_DIR"/online_retail.*  2>/dev/null
