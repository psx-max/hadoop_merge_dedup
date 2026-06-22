# 基于 Hadoop 的数据合并与去重

## 数据集

UCI Online Retail 数据集，记录英国某在线零售商 2010-2011 年的真实交易数据。

- 总交易记录: 541,909 条
- 商品种类: 4,070 种
- 涉及国家: 38 个
- 天然存在因退货、换货、补单导致的重复记录

原始数据 `online_retail.xlsx` 拆分为两个文件用于 MapReduce 合并:

| 文件 | 字段 | 说明 |
|------|------|------|
| products.csv | StockCode, Description | 4,070 种商品信息 |
| transactions.csv | InvoiceNo, StockCode, Quantity, InvoiceDate, UnitPrice, CustomerID, Country | 全部交易记录 |

关联键: `StockCode`（一个商品对应多条交易，1:N 关系，适合 Reduce-Side Join）

## 项目结构

```
hadoop_merge_dedup/
├── code/                  # Java MapReduce 代码
│   ├── MergeMap.java      # 合并 Mapper, 读两个文件打标签 P|/T| 按 StockCode 送出
│   ├── MergeRed.java      # 合并 Reducer, 同 StockCode 的商品信息和交易记录拼接
│   ├── DedupMap.java      # 去重 Mapper, 整行作为 key 送出
│   ├── DedupRed.java      # 去重 Reducer, 相同 key 只输出一次
│   └── Main.java          # 主入口, 先跑合并 job 再跑去重 job
├── scripts/
│   ├── download_retail.sh # 下载 UCI Online Retail 数据集
│   ├── split_data.py      # 将 online_retail 拆分为 products.csv 和 transactions.csv
│   ├── build.sh           # 编译打包 -> jar/retail.jar
│   ├── upload_to_hdfs.sh  # 上传数据到 HDFS
│   ├── run_all.sh         # 一键运行合并+去重
│   └── plot.py            # 结果可视化
├── data/                  # 数据目录
└── pom.xml                # Maven 配置
```

## 快速开始

### 1. 下载数据集

```bash
cd scripts/
chmod +x download_retail.sh
./download_retail.sh
```

### 2. 拆分数据

```bash
python3 scripts/split_data.py
# -> products.csv (4,070 行)
# -> transactions.csv (541,909 行)
```

### 3. 编译打包

```bash
chmod +x scripts/build.sh
./scripts/build.sh
# -> jar/retail.jar
```

### 4. 上传并运行

```bash
chmod +x scripts/upload_to_hdfs.sh scripts/run_all.sh
./scripts/upload_to_hdfs.sh
./scripts/run_all.sh
```

## 技术要点

1. **Reduce-Side Join**: Shuffle 将相同 StockCode 的商品信息和交易记录送到同一 Reducer，完成合并
2. **去重**: 相同 key 自动归组，Reducer 只输出一次，去除重复行
3. **Job Chaining**: 合并 -> 去重 两阶段流水线，中间结果存 HDFS 临时目录，跑完自动清理
4. **压缩**: 开启 map 输出压缩减少 shuffle 数据传输量

## 运行结果

```
before dedup: 541909
after dedup:  536639
duplicates removed: 5270
```

去除的 5,270 条为真实业务重复（退货换货补单等场景）。
