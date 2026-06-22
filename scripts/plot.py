import matplotlib.pyplot as plt
from collections import Counter
# 读结果文件
with open('../data/result.txt', 'r', encoding='utf-8') as f:
    lines = f.readlines()
# 图1: 去重效果
plt.rcParams['font.sans-serif'] = ['SimHei']
plt.figure(figsize=(10, 5))
bars = plt.bar(['Before Dedup', 'After Dedup'], [541909, 536639],
               color=['#FF6B6B', '#4ECDC4'], width=0.5)
plt.text(0, 543000, '541,909', ha='center', fontsize=16, fontweight='bold')
plt.text(1, 543000, '536,639', ha='center', fontsize=16, fontweight='bold')
plt.ylabel('Number of Records', fontsize=12)
plt.title('Data Deduplication Result (MapReduce)', fontsize=14)
plt.annotate('Removed 5,270 duplicates\n(real business duplicates)',
             xy=(0.5, 540000), fontsize=11, color='red', ha='center',
             bbox=dict(boxstyle='round', facecolor='lightyellow', alpha=0.8))
plt.ylim(0, 580000)
plt.tight_layout()
plt.savefig('../paper/fig1_dedup.png', dpi=150)
plt.show()
print('fig1 saved')
# 图2: 国家分布 Top15
ct = Counter()
for line in lines:
    p = line.strip().split('\t')
    if len(p) >= 3:
        t = p[2].split(',')
        if len(t) >= 6:
            ct[t[5]] += 1
top = ct.most_common(15)
lb = [c[0] for c in top]
vl = [c[1] for c in top]
plt.figure(figsize=(12, 6))
colors = plt.cm.tab20(range(len(lb)))
plt.barh(range(len(lb)), vl, color=colors)
plt.yticks(range(len(lb)), lb, fontsize=10)
plt.xlabel('Number of Transactions', fontsize=12)
plt.title('Top 15 Countries by Transaction Count (MapReduce Output)', fontsize=14)
for i, (l, v) in enumerate(zip(lb, vl)):
    plt.text(v + 500, i, f'{v:,}', va='center', fontsize=9)
plt.gca().invert_yaxis()
plt.tight_layout()
plt.savefig('../paper/fig2_country.png', dpi=150)
plt.show()
print('fig2 saved')
