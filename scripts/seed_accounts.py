from pathlib import Path
import bcrypt,secrets
d=Path('../../00_PROJECT_DOCUMENTS/Demo-credentials.txt')
assert not d.exists()
users=['amira','leo','admin']
creds=['TradeBridge local demo only. Never reuse these passwords.']
sql=[]
for i,user in enumerate(users,1):
 p=secrets.token_urlsafe(12)
 mail=user+'@tradebridge.test'
 creds.append(mail+' '+p)
 digest=bcrypt.hashpw(p.encode(),bcrypt.gensalt()).decode()
 role='ADMIN' if i==3 else 'CUSTOMER'
 sql.append(f"INSERT INTO account(name,email,pass,role) SELECT '{user.title()}','{mail}','{digest}','{role}' WHERE NOT EXISTS (SELECT 1 FROM account WHERE email='{mail}');")
 if i<3: sql.append(f"INSERT INTO address(owner,detail) SELECT id,'Room {i}08, Study Hall, Campus Road' FROM account WHERE email='{mail}' AND id NOT IN (SELECT owner FROM address);")
d.write_text('\n'.join(creds))
Path('service-user/src/main/resources/data.sql').write_text('\n'.join(sql))
