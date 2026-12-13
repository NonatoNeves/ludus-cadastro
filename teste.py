from pathlib import Path
import sqlite3
db=sqlite3.connect(':memory:')
db.executescript((Path(__file__).parent/'app/src/main/assets/base.sql').read_text())
assert db.execute('select count(distinct cpf) from pessoas').fetchone()==(20,)
upgrade=(Path(__file__).parent/'app/src/main/assets/v2.sql').read_text()
old=sqlite3.connect(':memory:')
db.backup(old)
old.execute("update pessoas set nome='Alterado' where id=1")
old.execute("delete from pessoas where id=2")
old.execute("insert into pessoas(nome) values('Novo')")
old.executescript(upgrade)
assert old.execute('select nome,cpf,email from pessoas where id=1').fetchone()==('Alterado','00000000100',None)
assert old.execute('select count(*) from pessoas where id=2').fetchone()==(0,)
assert old.execute("select count(*) from pessoas where nome='Novo'").fetchone()==(1,)
db.executescript(upgrade)
assert db.execute('select count(distinct email) from pessoas').fetchone()==(20,)
for cpf, in db.execute('select cpf from pessoas'):
 def digit(s):
  return (sum(int(x)*(len(s)+1-i) for i,x in enumerate(s))*10%11)%10
 assert digit(cpf[:9])==int(cpf[9]) and digit(cpf[:10])==int(cpf[10]),cpf
db.execute("insert into pessoas(nome,cpf) values('Teste','99999999999')")
try:
 db.execute("insert into pessoas(nome,cpf) values('Outro','99999999999')")
except sqlite3.IntegrityError: pass
else: raise AssertionError
db.execute("update pessoas set cidade='Fortaleza' where nome='Teste'")
assert db.execute("select cidade from pessoas where nome='Teste'").fetchone()==('Fortaleza',)
db.execute("delete from pessoas where nome='Teste'")
assert db.execute('select count(*) from pessoas').fetchone()==(20,)
print('OK')
