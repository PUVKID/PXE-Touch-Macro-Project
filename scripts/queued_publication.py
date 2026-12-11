"""Publish reviewed changes in allocated daily slots; no AI calls or empty commits."""
from __future__ import annotations
import argparse,base64,datetime as dt,hashlib,json,os,re,subprocess,urllib.request
from pathlib import Path,PurePosixPath

KST=dt.timezone(dt.timedelta(hours=9))
def sha(d):return hashlib.sha256(d).hexdigest()
def git(*args,input=None):return subprocess.check_output(['git',*args],input=input)
def safe_path(value):
 p=PurePosixPath(value)
 if not value or p.is_absolute() or '..'in p.parts or '\\'in value or ':'in value or value!=p.as_posix() or any(x.lower()=='.git'for x in p.parts):raise ValueError('Unsafe publication path')
 if value.startswith('.github/') or value.startswith('scripts/queued_publication') or value.startswith('tests/test_queued_publication'):raise ValueError('Payload cannot replace publication controls')
 return p
# A verified presentation prefix sits outside the reviewed source bytes.
READER_HEADERS = {
 "README.md": "14a6fb584bca4895b04554a3bacc8e3d1c401f1b3d3903fc3b04d785080f593a",
 "docs/REVISION_INDEX.md": "02442607d3ee0a04dbcac67a7b3932b4f751c5f48c09223cb490bb6871b2af56",
 "docs/읽기안내/레벨1.md": "814b960df56f5636d805dee716a08d4be5a8de86e4e21dfafce186f15f20f4d2",
 "docs/읽기안내/레벨2.md": "88cb7add376f11b73703c66a28eea795bb858e931c14ea71599e59a278268599",
 "docs/읽기안내/레벨3.md": "08f4f52939d29a2fc2accc86981185f12c8822e8bcb32c75a72b0212546db20b",
 "docs/읽기안내/레벨4.md": "8a6b161025b5e16bb7d52e428d9c2325204298a4279b06a1d2f9429501ca7c44",
 "docs/읽기안내/레벨5.md": "e4e1dc96e383b45574586d888a618c948b51aafc81d103636493cdf599afdc9d",
 "en/README.md": "8b13fefb15a83210fd3e8cff3540d28aaac74979409458e347b21570b8a45bdd",
 "en/docs/levels/level1.md": "109349c4a40174caee5634d10013425868085099e7ca9402696bf0367b04587b",
 "en/docs/levels/level2.md": "368ff94cd0a2bb4fe2f25214d8e0ba1074287874d43cb20b3f88e7f222656d4a",
 "en/docs/levels/level3.md": "65a69acb9d7c6b4012f36b2881ef004eef11ec5de2353918daf4dac987a44e8d",
 "en/docs/levels/level4.md": "d6db0e4e8e427d2137745d36bdbdb99bd58efc8c3f989c2f87c78acf57f0f9fb",
 "en/docs/levels/level5.md": "4e5d6d76596b9488c49a8bb4451f03f0d2a5a3732b50dbfee6f8d8890125367d"
}
def document_parts(name, data):
 if data is None or name not in READER_HEADERS:
  return b'', data
 marker = b'<!-- ky-reader:end -->\n\n'
 head, found, body = data.partition(marker)
 if found and sha(head + marker) == READER_HEADERS[name]:
  return head + marker, body
 return b'', data
def plan_files(root,payload):
 result=[];seen=set();total=0
 if not 0<len(payload['files'])<=1000:raise ValueError('Invalid payload file count')
 for row in payload['files']:
  name=row['path'];p=safe_path(name)
  if name in seen:raise ValueError('Duplicate payload path')
  seen.add(name);target=root.joinpath(*p.parts)
  if target.is_symlink() or any(x.is_symlink()for x in target.parents if x!=root.parent):raise ValueError('Symlink publication target')
  if not target.resolve().is_relative_to(root.resolve()):raise ValueError('Publication escaped repository')
  d=base64.b64decode(row['content_base64'],validate=True);total+=len(d)
  if len(d)>5*1024**2 or total>50*1024**2 or sha(d)!=row['sha256']:raise ValueError('Payload bytes mismatch or too large')
  header,body=document_parts(name,target.read_bytes() if target.is_file() else None)
  current=sha(body) if body is not None else None
  if current==row['sha256']:continue
  if current!=row['before_sha256']:raise ValueError('Concurrent change: '+name)
  result.append((target,header+d))
 return result
def due_entries(config,calendar,state,now):
 if not re.fullmatch(r'PUVKID/[A-Za-z0-9_.-]+',config['repository']):raise ValueError('Unapproved repository')
 if not isinstance(calendar['daily_limit'],int) or not 1<=calendar['daily_limit']<=10000:raise ValueError('Invalid observed daily target')
 ids=set();slots=set();lookup={}
 for x in calendar['entries']:
  key=(x['date'],x['slot'])
  if x['id']in ids or key in slots or not 1<=x['slot']<=calendar['daily_limit']:raise ValueError('Duplicate allocation or invalid slot')
  ids.add(x['id']);slots.add(key);lookup[x['id']]=x
 due=[]
 for x in config['entries']:
  if x['id']in state.get('published',{}):continue
  alloc=lookup.get(x['id'])
  if not alloc or alloc['repository']!=config['repository']or alloc['date']!=x['date']:raise ValueError('Allocation missing or changed')
  when=dt.datetime.fromisoformat(x['not_before'])
  if when.tzinfo is None or when.astimezone(KST).date().isoformat()!=x['date']:raise ValueError('Invalid date/time')
  today=now.astimezone(KST).date().isoformat()
  if x['date']<today:raise ValueError('Expired queue item needs a new daily slot: '+x['id'])
  if now>=when:due.append(x)
 return sorted(due,key=lambda x:lookup[x['id']]['slot'])[:calendar['daily_limit']]
def main():
 parser=argparse.ArgumentParser();parser.add_argument('--apply',action='store_true');args=parser.parse_args()
 root=Path.cwd().resolve();config=json.loads((root/'.github/publication-queue.json').read_bytes());statepath=root/'.github/publication-state.json';state=json.loads(statepath.read_bytes())if statepath.exists()else {'published':{}}
 req=urllib.request.Request('https://raw.githubusercontent.com/PUVKID/PUVKID/main/.github/publication-calendar.json',headers={'User-Agent':'PUVKID-reviewed-publication'})
 with urllib.request.urlopen(req,timeout=30)as r:calendar=json.load(r)
 now=dt.datetime.now(dt.timezone.utc);entries=due_entries(config,calendar,state,now)
 if not entries:print('No due reviewed changes; no commit.');return
 if os.environ.get('GITHUB_REPOSITORY')!=config['repository']:raise ValueError('Repository mismatch')
 if git('status','--porcelain=v1','-z'):raise ValueError('Checkout must be clean')
 for entry in entries:
  if not re.fullmatch('[0-9a-f]{40}',entry['payload_commit']):raise ValueError('Invalid immutable payload commit')
  git('fetch','--no-tags','origin',entry['payload_commit']);raw=git('show',entry['payload_commit']+':bundle.json')
  if sha(raw)!=entry['payload_sha256']:raise ValueError('Pinned payload mismatch')
  payload=json.loads(raw)
  if payload['id']!=entry['id']or payload['repository']!=config['repository']or not re.fullmatch('[0-9a-f]{64}',payload['independent_review_sha256']):raise ValueError('Reviewed payload mismatch')
  plan=plan_files(root,payload)
  if not plan:print('Changes already present; no empty or state-only commit:',entry['id']);continue
  if not args.apply:print('Validated due item without publishing:',entry['id'],len(plan));continue
  head=git('rev-parse','HEAD').decode().strip();remote=git('ls-remote','origin','refs/heads/main').decode().split()[0]
  if head!=remote:raise ValueError('Default branch changed before publication')
  for path,data in plan:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
  state['published'][entry['id']]={'published_at':now.isoformat(),'allocated_date':entry['date'],'payload_commit':entry['payload_commit'],'files':len(plan),'source_parent':head}
  statepath.write_text(json.dumps(state,ensure_ascii=False,indent=2)+'\n',encoding='utf-8');paths=[str(p.relative_to(root))for p,d in plan]+['.github/publication-state.json'];git('add','--',*paths)
  if subprocess.run(['git','diff','--cached','--quiet']).returncode==0:raise ValueError('Refusing empty commit')
  git('-c','user.name=Kwak Yunsuk','-c','user.email=lukeyun@kyonggi.ac.kr','commit','-m',payload['message']);git('push','origin','HEAD:refs/heads/main')
  print('Published real reviewed changes:',entry['id'],len(plan))
if __name__=='__main__':main()
