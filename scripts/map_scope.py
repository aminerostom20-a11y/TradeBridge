from docx import Document
from pathlib import Path
import re
Path('.runtime').mkdir(exist_ok=True)
d=Document(next(Path('../../00_PROJECT_DOCUMENTS').glob('*.docx')))
def rows(i):
 return [[c.text for c in r.cells] for r in d.tables[i].rows[1:]]
def table(cols,rr):
 return '\n'.join('| '+' | '.join(r)+' |' for r in [cols,['---']*len(cols),*rr])
loc='order order product order gateway ui ui ui ui pom.xml pom.xml Design.md infra order user gateway order product order user pom.xml db order scripts README.md API.md scripts video video video video video slides slides slides slides Changes.md tests gateway README.md'.split()
out=[]
def add(src,req,code,test):
 code=dict(ui='front-end/src',gateway='api-gateway',video='07_DEMONSTRATION',slides='06_PRESENTATION',tests='04_TESTING_AND_VERIFICATION').get(code,code)
 out.append([src,req,'service-'+code if code in ['order','product','user','assistant'] else code,test,'Pending','NOT TESTED'])
for (n,req,method),module in zip(rows(7),loc):
 add(n,req,module,method.replace('P — ',''))
for (n,req,method),module in zip(rows(4),'infra order product order order gateway user order product order ui assistant assistant scripts'.split()):
 add(n+' §8',req,module,method)
start=False
for p in d.paragraphs:
 if p.text.startswith('The core endpoint'): start=True
 if p.text.startswith('State controls'): start=False
 if start and re.match(r'^[1-6]\. ',p.text):add('§5.'+p.text[0],p.text[3:],'order','T02–T06')
for view,req in rows(1):add('§3 '+view,req,'ui','T11 at 375 and 1440')
for state in ['loading','success','empty','validation error','unauthorized','network failure']:add('§3 UI',state,'ui','T11 browser state')
for (paths,access),mod in zip(rows(3),'user product user order order order product order assistant order'.split()):
 for path in paths.split('; '):
  if path.startswith('/'):path='POST /api/orders/{id}'+path
  verbs,route=path.split(' ')
  for verb in verbs.split('/'):add('§6',verb+' '+route+' • '+access,mod,'Gateway integration T02–T13')
for rule in 'Product comparison|Shopping policies|Own order status|Sales from queries|Low stock|Bilingual draft for review|Versioned public and admin FAQ|Indexed keywords|Allowlisted reads|Minimal model input|Sources and observation time|Selected language and translation actions|Stable IDs, amounts and status|Reviewed catalogue and labelled drafts|Server role and ownership|Untrusted knowledge and questions|Sensitive data excluded|Read only|Input, tool, token and time budgets|Rate limiting|Redacted logs|Missing evidence|FAQ fallback independent of checkout|Mock tests and live provider'.split('|'):
 add('§7',rule,'assistant','T12–T13 and review')
Path('.runtime/Requirements-plan.md').write_text('# Requirements and verification\n\n'+table(['Source','Requirement','Implementation','Verification','Evidence','Status'],out),encoding='utf8')
Path('.runtime/API-plan.md').write_text('# Public API\n\nGateway http://localhost:7000. JSON responses contain code, message, data and traceId. Protected requests use Authorization Bearer JWT. Checkout requires Idempotency-Key.\n\n'+table(['Route','Access'],rows(3))+'\n\n## Responsibilities\n\n'+table(['Module','Data and function','Port'],rows(2)),encoding='utf8')
print(len(out),'items')
