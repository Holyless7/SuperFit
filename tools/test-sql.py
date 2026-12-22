"""Мини-проверка SQL из исходного Android-класса на обычном SQLite (Python 3)."""
import re
import sqlite3
from pathlib import Path

base = Path(__file__).resolve().parents[1] / 'app/src/main/java/com/example/superfit'
source = (base / 'data/SuperFitDatabase.kt').read_text(encoding='utf-8')
con = sqlite3.connect(':memory:')
for sql in re.findall(r'db.execSQL\("(CREATE [^"]+)"\)', source):
    con.execute(sql)
seed = (base / 'data/SeedProducts.kt').read_text(encoding='utf-8')
for category, rows in re.findall(r'group\("([^"]+)", """\n(.*?)\n"""\)', seed, re.S):
    for row in rows.splitlines():
        n, k, b, f, c = row.split('|')
        con.execute('INSERT INTO products(name,category,kcal,protein,fat,carbs,custom) VALUES(?,?,?,?,?,?,0)',
                    (n, category, float(k), float(b), float(f), float(c)))
assert con.execute('SELECT COUNT(*) FROM products').fetchone()[0] == 143
assert con.execute('SELECT COUNT(DISTINCT category) FROM products').fetchone()[0] == 8
con.execute("INSERT INTO day_targets VALUES ('2026-12-21',2500,1800,100,60,200)")
con.execute("INSERT INTO meals(day,type,name,grams,kcal,protein,fat,carbs) VALUES ('2026-12-21','LUNCH','Тест',100,200,10,5,20)")
con.execute("INSERT INTO meals(day,type,name,grams,kcal,protein,fat,carbs) VALUES ('2026-12-21','LUNCH','Тест',200,400,20,10,40)")
q = re.search(r'fun history\(\).*?query\("""(.*?)"""', source, re.S).group(1)
assert con.execute(q).fetchone() == ('2026-12-21', 600.0, 2500.0, 1800.0)
con.execute("DELETE FROM meals WHERE day='2026-12-21'")
q = re.search(r'db.execSQL\("(DELETE FROM day_targets[^"]+)"', source).group(1)
con.execute(q, ('2026-12-21', '2026-12-21'))
assert con.execute('SELECT COUNT(*) FROM day_targets').fetchone()[0] == 0
print('SQLite OK: 5 tables, 143 products, 8 categories, day summary and deletion')
