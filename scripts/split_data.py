import csv
f = open('online_retail.csv', encoding='utf-8')
reader = csv.DictReader(f)
products = {}
transactions = []

for r in reader:
    code = r['StockCode'].strip()
    desc = r['Description'].strip()
    if not code:
        continue
    if code not in products:
        products[code] = desc
    transactions.append(r)
f.close()
with open('products.csv', 'w', newline='', encoding='utf-8') as f:
    w = csv.writer(f)
    w.writerow(['StockCode', 'Description'])
    for c, d in products.items():
        w.writerow([c, d])
with open('transactions.csv', 'w', newline='', encoding='utf-8') as f:
    w = csv.writer(f)
    w.writerow(['InvoiceNo', 'StockCode', 'Quantity', 'InvoiceDate', 'UnitPrice', 'CustomerID', 'Country'])
    for r in transactions:
        w.writerow([r['InvoiceNo'], r['StockCode'], r['Quantity'],
                    r['InvoiceDate'], r['UnitPrice'], r['CustomerID'], r['Country']])

print(f'products: {len(products)}')
print(f'transactions: {len(transactions)}')
