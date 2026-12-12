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
 "README.md": "7a943e8e578a45041d74bd5d118f406a3fffd64ea10dbe6c59f8c94591a21d0f",
 "docs/REVISION_INDEX.md": "8cce247216473cfa23fa75ef097d13c159d42e5b0d10490fd5fefc3bbf99c8e8",
 "docs/읽기안내/레벨1.md": "7a43f37e89f7d7f3815a5224f8edc8bf361f5464bf878dc6fb4e76ab8e84ae02",
 "docs/읽기안내/레벨2.md": "403705c6dc515d36a76784589d85b9dbdd4e9260052627fc329f14fc2d29cab1",
 "docs/읽기안내/레벨3.md": "f24ef4758873162ff6992f0c2f9a9bec7fbfb3ec50caba6eca996e1b8f51bae8",
 "docs/읽기안내/레벨4.md": "a1be93878456edfd2ac7bdbdc0c70056bf6445388cc3197078fd0c16d37d6c2c",
 "docs/읽기안내/레벨5.md": "87e195f877cf3569ef70fcdd785896ae17a4edb327821b5085c1b065705aabfe",
 "en/README.md": "9a4955011f69da44085472f5db197fcae141cf2d7c37c28b443be100bf1d3cd6",
 "en/docs/levels/level1.md": "a683abb2acd22a4c05b5a111c75f1621db73bdf2c16c57cf484688c6edf2b421",
 "en/docs/levels/level2.md": "8695d6a11c0b9c3dcc7e658b33d6dde6c37aec6ce4560c4fa22c85d18296feac",
 "en/docs/levels/level3.md": "564468575496058dda863da72321aacc53d31b6f989fd9f900b06ca191405579",
 "en/docs/levels/level4.md": "6b3bd0a3260422685c1ba00b6ced2fd2e7aa8c670c3859496ca74c40ac2267a3",
 "en/docs/levels/level5.md": "33f0c95054cb526578c85f88f856bc8d5e489d5373fbfefd611cad0ea27c6c3d"
}
def document_parts(name, data):
 if data is None or name not in READER_HEADERS:
  return b'', data
 marker = b'<!-- ky-reader:end -->\n\n'
 head, found, body = data.partition(marker)
 if found and sha(head + marker) == READER_HEADERS[name]:
  return head + marker, body
 return b'', data
"""Format the prose around code blocks without editing the code or link targets."""
import posixpath
import re
from urllib.parse import quote

def _label(value):
    return re.sub(r'\s+', ' ',re.sub(r'<[^>]*>|[*_\x60]','',re.sub(r'!?\[([^]]*)\]\([^)]*\)',r'\1',value))).strip()

def _cells(line):
    if not line.startswith('|') or not line.rstrip().endswith('|'):
        return []
    return [c.strip() for c in re.split(r'(?<!\\)\|',line.rstrip()[1:-1])]

def _column(header, cells, first):
    vals=[_label(c) for c in cells if c.strip() not in ('','–','—','-')]
    if not vals:return ':---'
    if re.fullmatch(r'(?i)(차수|단계|구분|레벨|순서|번호|항목 번호|revision|version|round|step|level|index|no\.?|순번|단위|unit|상태|status)',_label(header)) and max(map(len,vals))<=32:
        return ':---:'
    if sum(bool(re.fullmatch(r'[+\-−~<>≈≥≤]?\s*[\d.,]+(?:\s*(?:±|~|–|/|×)\s*[\d.,]+)?\s*(?:%|개|건|회|장|행|s|ms|px|초|MB|KB|GB|GiB|°C)?',v)) for v in vals)>=len(vals)*.75:
        return '---:'
    if max(map(len,vals))<=12 and (first or any('](' in c for c in cells)):
        return ':---:'
    return ':---'

def _table(rows):
    columns=list(zip(*rows))
    aligns=[_column(col[0],col[2:],i==0) for i,col in enumerate(columns)]
    result=[]
    for i,row in enumerate(rows):
        if i==1:row=aligns
        if i>=2:
            row=list(row)
            x=row[0]
            if 0<len(_label(x))<=45 and not any(ch in x for ch in ('*','<','>','\x60','![')) and aligns[0]!='---:':
                row[0]='**'+x+'**'
            for j,c in enumerate(row):
                if len(c)>100 and not re.search(r'[\[\]<>\x60*]|https?://',c):
                    row[j]=re.sub(r'(?<=[.!?。]) +(?=[가-힣A-Z])','<br>',c,count=1)
        result.append('| '+' | '.join(row)+' |')
    return result

def _html_table(match):
    table=match.group()
    if '<table' in table[7:] or 'rowspan=' in table or 'colspan=' in table:return table
    def tr(m):
        count=0
        def cell(c):
            nonlocal count
            count+=1
            tag,attrs,text=c.groups()
            attrs=re.sub(r'\s+align=(["\x27])\w+\1','',attrs)
            if tag=='th':align='center'
            elif count==1 and len(_label(text))<48:
                align='center'
                if '<strong' not in text and '<img' not in text and text.strip():text='<strong>'+text+'</strong>'
            elif re.fullmatch(r'\d+([.,]\d+)?%?',_label(text)):align='right'
            else:
                align='left'
                if '<br>' in text and '<strong' not in text and '<a ' not in text and len(text.split('<br>')[0])<34:
                    a,b=text.split('<br>',1);text='<strong>'+a+'</strong><br>'+b
            return '<'+tag+attrs+' align="'+align+'">'+text+'</'+tag+'>'
        return re.sub(r'<(td|th)([^>]*)>(.*?)</\1>',cell,m.group(),flags=re.S)
    return re.sub(r'<tr\b[^>]*>.*?</tr>',tr,table,flags=re.S)

def _prose(line,lead):
    if not line or len(line)>4800 or not re.match(r'^[가-힣A-Za-z0-9“‘]',line) or re.search(r'[<>\[\]\x60\\]|https?://|  $',line):
        return line
    sentences=re.split(r'(?<=[.!?。]) +(?=[가-힣A-Z“‘])',line)
    if len(sentences)==1:return line
    if lead and 15<=len(sentences[0])<=145 and '*' not in sentences[0] and not re.search(r'\b(?:e\.g|i\.e|Fig|Mr|Dr)\.$',sentences[0]):
        sentences[0]='**'+sentences[0]+'**'
    if len(line)<105 and not lead:return line
    parts=[sentences[0]]
    for sent in sentences[1:]:
        if len(parts[-1])>88 or (lead and len(parts)==1) or len(parts[-1])+len(sent)>170:parts.append(sent)
        else:parts[-1]+=' '+sent
    return '\n\n'.join(parts)

def layout_document(name, data):
    src=data.decode('utf-8-sig')
    if '<!-- ky-reader:end -->' in src:
        front,body=src.split('<!-- ky-reader:end -->',1)
        return (front+'<!-- ky-reader:end -->\n\n').encode()+layout_document(name,body.lstrip('\r\n').encode())
    src=re.sub(r'<!-- language-choice:start -->([\s\S]*?)<!-- language-choice:end -->',lambda m:m[1] if '|' in m[1] else m[0],src)
    lines=src.split('\n');out=[];i=0;lead=True;section=0
    art=quote(posixpath.relpath('assets/ky/section.svg',posixpath.dirname(name) or '.'),safe='/.-_')
    while i<len(lines):
        line=lines[i];s=line.strip()
        fence=re.match(r'^\s*(\x60{3,}|~{3,})',line)
        if fence:
            mark=fence[1];end=i+1
            while end<len(lines) and not re.fullmatch(re.escape(mark[0])+'{'+str(len(mark))+r',}\s*',lines[end].lstrip()):end+=1
            out.extend(lines[i:end+1]);i=end+1;continue
        if s.startswith(('<!--','<pre','<code','<script','<style','<svg')):
            stop='-->' if s.startswith('<!--') else '</'+re.match(r'<(\w+)',s)[1]+'>'
            while i<len(lines):
                out.append(lines[i]);i+=1
                if stop in lines[i-1]:break
            continue
        if s.startswith('<table'):
            end=i
            while end<len(lines) and '</table>' not in lines[end]:end+=1
            block='\n'.join(lines[i:end+1])
            out.append(re.sub(r'<table\b.*?</table>',_html_table,block,flags=re.S));i=end+1;continue
        if line.startswith('|') and i+1<len(lines):
            head=_cells(line);sep=_cells(lines[i+1])
            if head and len(head)==len(sep) and all(re.fullmatch(r':?-+:?',x) for x in sep):
                rows=[head,sep];end=i+2
                while end<len(lines) and lines[end].startswith('|'):
                    r=_cells(lines[end])
                    if len(r)!=len(head):break
                    rows.append(r);end+=1
                if len(rows)>2 and (end==len(lines) or not lines[end].startswith('|')):
                    if out and out[-1].strip():out.append('')
                    out.extend(_table(rows));i=end
                    if end<len(lines) and lines[end].strip():out.append('')
                    lead=False;continue
        if line.startswith('## '):
            section+=1;lead=True
            if out and out[-1].strip():out.append('')
            out.extend(['<img src="'+art+'" width="46" height="5" alt=""/>','',line])
            if i+1<len(lines) and lines[i+1].strip():out.append('')
        elif line.startswith(('# ','### ','#### ')):
            lead=True
            if out and out[-1].strip():out.append('')
            out.append(line)
            if i+1<len(lines) and lines[i+1].strip():out.append('')
        elif re.fullmatch(r'<summary>[^<>]+</summary>',s):
            out.append(line.replace('<summary>','<summary><strong>').replace('</summary>','</strong></summary>'))
        elif re.fullmatch(r'!\[[^\]]*\]\([^)]+\)',line):
            out.extend(['<div align="center">','',line,'','</div>',''])
        elif re.match(r'^(?:[-*] |\d+\. )[^:\[\]\x60*<>]{2,26}: ',line):
            out.append(re.sub(r'^([-*] |\d+\. )([^:]+): ',r'\1**\2**: ',line))
        elif i==0 or not lines[i-1].strip():
            out.append(_prose(line,lead))
            if re.match(r'^[가-힣A-Za-z0-9*]',s):lead=False
        else:out.append(line)
        i+=1
    if not section:
        for j,x in enumerate(out):
            if x.startswith('# '):
                out[j+1:j+1]=['','<img src="'+art+'" width="46" height="5" alt=""/>',''];break
    if len(out)>4 and re.fullmatch(r'# (?:전체 비교|전체 변경 비교|Full comparison) · [\d /]+',out[0].strip()) and re.search(r'(?m)^\x60{3,}diff\s*$',src):
        added=sum(l.startswith('+') and not l.startswith('+++ ') for l in lines)
        removed=sum(l.startswith('-') and not l.startswith('--- ') for l in lines)
        chunks=sum(l.startswith('@@ ') for l in lines)
        english=name.startswith('en/')
        labels='| Added lines | Removed lines | Diff hunks |' if english else '| 추가된 줄 | 삭제된 줄 | 변경 구간 |'
        out[4:4]=[labels,'| ---: | ---: | ---: |',f'| **+{added:,}** | **−{removed:,}** | {chunks:,} |','']
    return '\n'.join(out).encode('utf8')


# Only exact reviewed pairs are valid for the transition between editions.
READER_EDITIONS = {
 "README.md": {
  "181d13d66cd70c74eddc5cc5d11b6c3babc03b951615c14c45a03834ba231de5": "bcc924d3afd75fdd2553008c1afe5f938a4fa7c5b2792f294748267db86adde0",
  "2e1098c9f452da4fe3fc894e9b151f1a0a27cd76692ca2be6435d94eae97ccc4": "a8498684d4e49c8e7856ee1517027f3b2b14198027062f70e28fe40ccad15ffa",
  "5df47a525ba03d3e23f76c0805c6caf688d343a414676f2152fe8093a9bee129": "e4bb99c85de0240d195aba93d5b76b21a35298159ec7af938081c02690d0a4d1",
  "65973d8dfe2e267352b2fde8f9abcdcd54e37a45beae893e48a738d465fbd3b3": "fd95bfee7933425950d6163c152f7baa652ac546496d954aef76519ea951557d",
  "7f51ce57e2e868347af0e6646e1bb9ac2ec163c1f55623c1f6799dc81a1a2f81": "def82121f1dd92d521301fefde106062634678c7413a3a07328870dddfe12de5",
  "83b402dd914b44afc2f7bc649b4e0a0d840b4f5cc865c35f5fa5437983b17839": "7508f8477f6a50c8b0f4e6d1305f353250d8fb0e28bc1ae7e28609893cbc76d7",
  "83f3731055baf5182968cbbf2511afc140a974471f3278430b34a3bcba782d3b": "bcc924d3afd75fdd2553008c1afe5f938a4fa7c5b2792f294748267db86adde0",
  "99c609adfdb43fe2a0d6191a47ce0607c3598a138323a4fcad909ea5ddc13ea3": "ceae0f9e2af2d36da100fe4a0e4c5dd1078ed76b832adc7df15a7f9c850af9e0",
  "9bfb6d6a277c1d986f754b296b61001e7c9e0a28507d79acadf2072722661da7": "9b6908c9d6ab086b684689031dbed7745425b5e85be2b7e8b21b3f9a94fcfced",
  "9d00659386f69c4a560eb35c1de03294bf8bea458708727a2b73aafec5e911f1": "0747a3cb43363b546b97c96d8b683a4db984dbdd1473f231f84a6278fe3ff505",
  "9f858b74bc7e58fb9f0c2fc8977857e71322ec98f9a4ef8eb64ca840ebd9797e": "92929fd8fda178060e899200c5fb5fbb9a5a6784fc17bfd2677b59187ec3bd1e",
  "9fb264ca5251d49b8f8aa33a2237551661ce63a01bcc5e6042bcf2a060c1bc3e": "beb67f2373cb8c12830ec4df19426a26002ad2fbc145360c29947b130e2a120a",
  "a467d615bf4382e790cb2a869a49338bda6aa656ba90f4439d2814db6a88b1d6": "0b19d4a4546a8fabb04a52f34dea3b219458449045fec01f093f14cafb811177",
  "a66a915cc74054c95a4fae99e081660ca435a03be3d02ff7dd8a8f87d75c09ae": "96f59f3f3cb83a46889ac624ba8a6d4a390eb9f8dc26d35eceb6cd4930cff4a8",
  "b4e23404c5f7cf8d17f8792bf00a8bbd15e5d96d6abff69ee533ef52182cbcba": "ba150767c4ca6673414be0e78f125a0c3417173a760b95ace289f5bde66acf9b",
  "d238055058f7facfe98ba1c5a160b48717048242321f907a55a9fe3869a81d31": "5bcac5e96ce5771b52b5897d3933439eb3c5015ca1a5a8e56cf039c4417b9f5a",
  "e90fa8a3c4902f9a4246fb38dfea60e3e75beca475ead8e6eff13f86ecaf85aa": "b42f6a81a9cc186c0d7e3ce0d1c5c5eca5e5d72f9599938eaa9291c8161df662"
 },
 "docs/REVISION_INDEX.md": {
  "07e2f4738b31cd321250808cc3c5453a7dac261faf9383c3877d8dbd9646c6e5": "4610df50e8e5865a2d1356ec174e62f6671bed4f2a8ffb67f40576ce9cb18fa4",
  "0afc57b6697bf23e9e2128197f93e1a748deda9ee52b6a7c64b024b0fc0ace26": "3736549e02b812b6e5875da1e407e71d814fbd1f97d4b5de35caaa85bf1531f3",
  "1d18667a3fb1fc947408197a758e1c884544ffa98eba4d5db06b665e6f8f8177": "3412fafc0fe8842feed3358e28096c332cc836ac6a55f0fa1c46dfe52bfb02f1",
  "1ed2c711879e7fdd73a66af4710f45643882291da2546cc48baed06d326954a2": "f604ef3a009473d3a660b87a5abcad389ed344ae5e9fef4087c1fbde31779e3f",
  "1fdc3714df179aa918ac77db82f5bbf4059dca90d4a6fe04fb3ccb8934302eb5": "31872ddf418adc2f25e495dd6488a8c71fbc03714414fc1728fa1c75c637d9bf",
  "2dd7ad617ef63dcdc85869e8cb6677195061823fae6ef0ca77d5f0bb086db1f7": "d205be4a1c2953501e523ee118aaa19e921ecd59a750b232070d35fc088d0c8d",
  "2f569f9e24571fd985c1247dea218d632c9845973b9cfd395be7a9c332f166d9": "c0f1b0778adae843c173a4652c0352c7d765105d33d10ead261bc91837495ae5",
  "4bcf185f8020897822edf60913bf2e0d8a1d33b545aac15f3c3f2f4a0e4e81c2": "7cdde055ba8a9c06202ef6d5c12e57f82d0722ec374441968d8916d77eeba50a",
  "4d0f886434bbe618a18c796488953a316ca79fabbdfd953d497e19be43f85a71": "85cba2a6525e817c46f916d833c321b48ceb6ab713f8d10ee87ab24cf7206993",
  "5cfdbc4c07f8d303afccdbbd0ac6f5b368a268e14c8b98ff2e963ab3e552a187": "ceb5967140a5eb12c53119a38345a1b86db30a60643525b1c53c51fb8294825c",
  "6305ff16525a57e8c69d4bfbf50a30eebc0ba8cd4f043f078cc36b150e3f83fb": "76c760bad8826917513fce41986712f8fc2cd10bf6484a7689abcb8f13f4913e",
  "6ac603785bcc89607fc31a79934d8490fe8257df74c37a868223e6aee508eb42": "94cd8cce6f9344fdeb817d932df4f9e7e04b20bbaf7106bdcdeac45b08b499c3",
  "735b6dd6a4d0e5de465bbc9dea38d41e216594584d75e96ca0beed0e03bb8afc": "1c16851d3de30a7c79181533dfd3fec960c8c27f6c0f5d47189279329507c05b",
  "84c12abde985852f09c1d1b7d05940c65e5d772c9d094296ef5f573f5d081a98": "04ed3bc5c05eb47614649c37960657e51e3132bed7fd9dc8449e4efd3b5df66a",
  "872696bee6a28cd41ee1c22a8ffca8fd1ed651b1133d75c4836b6761fe6e7ac8": "69f8b684a409541e98dc63626796ec8c521e8a6465e1803a29aa3689165ecb97",
  "ea22a94b14a9a949c768621bb26fe531f042bc14bf46de8353db3f483790b20c": "c8f45ed057a67b06243c7138a5df740de576802fbcea7bd72f8cadcba75e4536",
  "ffdaa2bce99b3252859e5dd11f47a5d000656f299a33e4c365afe46725f5fe28": "94cd8cce6f9344fdeb817d932df4f9e7e04b20bbaf7106bdcdeac45b08b499c3"
 },
 "docs/읽기안내/레벨1.md": {
  "14bf88208152f514f7ad6cb899b5f4e33463097daf3d784ccc307156e86facf4": "abdb7a781feb04e841c2fc660d776d43ac3116a5f3629240c04839caae847cfa",
  "18b71107ab7bdeaaba82822f80aff438dd342f2c682e852d1919566b23b59c42": "544df11fa18b9cccd409f4fb461ad56fb35b25e4fbcc30d031a7ea2d7f1fa7ed",
  "1a25b5627d46fb7fadc7904439f8273a79695347b6e7e66fe765bf2ca9d5f6c9": "0caeb57d80fbea83916e5e912534aaa1d4dd8749c592cbe3aa8ecd84add92d16",
  "21307a868e9ca5814b66f67f1375747dede2575d3bde08d9bfb98ea58a908220": "52fac117cd3a145d082d3cae1b8189d83b93be29ce37a13c4dfa73ca222b2d06",
  "3df71e343446f8f4b0d14162fe3c7e05ac26dec8deab95973a1b8917a24e4e68": "abdb7a781feb04e841c2fc660d776d43ac3116a5f3629240c04839caae847cfa",
  "3f5c1a84ffb0bf9e24a41ab2197b849e4d4601db0abd7284831e323b977bdb39": "25e893e1c081cb72e7b7420f5f9631c4737f01d5cf508f767d8847a2fd734c40",
  "491ac183fabe2f3ba0f85a798f6ee848bca6303c1f61798ba216ca618c0412ae": "f9c8f21e8aa4ba12a9c7beb0d8364e971fc1fa0118406fd418cd843e07c35ada",
  "4acff42c6986c26749874f644810e79cf487cb0e0de83aea4369f8684b259dd8": "c923e75485da48cc311443187c39d7c127ea22ce72848c72297e094881d85d53",
  "6c09cd9c4754996e5ca3531c8587b805afa212c1eca65e5c92861c05b574d058": "3b9d7d1ca9e41101292c6d014c1433d4e278399aa59f06f0faa55465d21588cf",
  "76f2e95009ae27f9d0acbdbf0e0a6c3d936896513cbc91dcca2acfa2b9797135": "7657da124f83f158afe9919b7981edb60a57d441f458ef642093903c29c8d427",
  "78f8a84da0783ea1dfc1e086836e044105d79ea0d7f018a99c51adeac8c5983c": "e584d76403ec0c6bc60495219564786425d186cb57580f5382794480e31dd2c9",
  "94dc31d4d7006a013356a9fc798362de630f7318610f56755a75f135a91672ac": "c83ac5ea28ef6d26d6808866135cea5dabee1c244978e06fb5087d9a025c44ad",
  "a37afa0d13d8e4b23e94d3a3dcd76508387fc849053b130c16412c4d1b57f29e": "d8f046f2cc741627c0d2e1e30513488f817c72180cb2f8e10d45bfff0b40bc3b",
  "a4d0f5a943c6277a3c89b6f3a54115c9768095c1c19a39475e55f55cd32795fc": "fb0f05b5d7c7957c4099e0f4c55f184fd55eb4f9731c8ef7664c8e38ce67442e",
  "b778b4399b5ec3479e4ac670577d0a7df04e99e9be0b878b7c0e2a1e35105a5a": "c991a52942b12b8c9c582439f5a191ecbd76dac2b18091680ea4a17136f590e3",
  "f6704aac1263c05691028ed88388a9e79279257bdba137af89ad314838b5e37e": "44a47acecc72cae3b5d1d4a0dbcbd1c31c70db09d4063aba38e5647123a99997",
  "faac58e7209c95ddc540f547c5fbb5b0f2a3899d6a7ee2a397b5a758faaf8e19": "e1fd8d355075a64a54e107b161e0fa25e32370c2a912ea0270dc41e767b6e375"
 },
 "docs/읽기안내/레벨2.md": {
  "05ba1fb689cae20711ec91254bbc5e6c92a6f483fdc17f2641c05422e66cbb29": "ee78b9eb5c47783353b3e7ee0921a2e231c1375bce8c3047ba00ca74ec8f1a0d",
  "0b862164d97a5a5358ac6db8e967ab61620e2e23512868d9c433f8be26a0af32": "00f6e664882bf3e6174f52d16caf545b4f875ad5ec982775d60f7f43e6d01975",
  "4f76457c71c70b80925d9546c8c2f2a65554e3d4644932f7c33dd54ea989f9fd": "5ba041910c4f1077a0283fdf53c6f5df27e9800ac54f3378f2ba9bc7cd552bd6",
  "53f845f0fe3b6774f618ce39833447e57a105430c062356893d5f68cdd6aaf0e": "0a083acea20f1eae590e1cf155ad04adc8d1d5083a1861f356fe39d87e5c94f8",
  "5b63a76259f7dec5c6c2da6a7607c5eeb66ab18bdcfe299262d5e001d4223ee7": "fc42e7d87372aeca3dcce4c069d87fa276bf7aa422f3772bc267bee38b169ea7",
  "68e8cc0c7ca965c38b456d33039f1978fe45a246dc4c238dd715fc58e254f832": "8ccd8338585c320ecac1f984e6ddf9a35c81d63164f8095fb30d917ca6faf1ec",
  "733ff920684d83db56602db8229872b78e79901c5032b1c802fd1f20ca347b0d": "8a5f935355fc9922ac8348e3986927fb5aac0ffd424d7c02e55a1e5f72183f5b",
  "921cdbe119f6011a1931a6f5b39dda1a295150ac231e115b5453dcede06e7e90": "c2abd73e6e924db01058cbdc999ece71e508aca5eea7f7ffb22961e80d0204de",
  "9d4ae862d2f03d02859e20700550c710a1375fc40e1aba6e01c3f6432c2eb4bf": "e0363b39546fa7f2358f40a824f74ccef028aa74ddccc9758bc0adfc14ffdcc2",
  "a00a273277d139b57acefdd87fe2c717ca0579f581a20a7a508097d81e56e9b1": "9e0dec9c744f7f8db289165ef341ecd0b6c9a8553fac698e55e55d67e7e99506",
  "acc6a54dd2be28f2a0df5207c809413501b6f7b26e2146aa337d5b8c45617f27": "95660898d10cda3f30ef7d8415fb1341b539980cdc29456edfc3cc340f6a71af",
  "aff550568168a4ec6773267d06c0590e33a8752d6669526f80a961044969eaec": "c2abd73e6e924db01058cbdc999ece71e508aca5eea7f7ffb22961e80d0204de",
  "b3c61fe9f8c7229f1ca9bde6204b3d4bd014c7b1bf0ffd628b435d3758953146": "cb2ce30bc4a0443262cb7bb49b9baf77a4be6fc9e1e4a23ab96abcc12c768a9b",
  "bf43c0db26d6986c4092190d56023810a2ad1d0c7a15eac1ccda20112edcf184": "42e57f40c9b43f0a0f47ebfd8045970528fc387eddb91df9d5befc731787baa4",
  "d8e38266c4dd3d66e9a57200df6ab953a0ef5b9659947c9bbdd51b3d8b12a0e1": "e1eaf0b1ef6fa6de44024c3ce9e4c0cb80bb3be924fafa77d11097ff9b4089a2",
  "e40fcf636b71aa28b87375a104aea01bedf4e7c3d12af9e707f4a95ca8d9ae8d": "14bbb40e3129e657080a52cdb3fd22f795ec7d87d04289f3447543ac8d7f8b92",
  "e6b1582b1acdd4abef228663eecdcd8130361b990719069f627ebb1de8d2c8b4": "49a6028f3066eecda4d76d2a48b4d07227303cf38932248bcc103c5645e5dd27"
 },
 "docs/읽기안내/레벨3.md": {
  "009b8dcfac9ecd3d0705f798e4b00c7c4aea29f9a4daa782b4b296742fcc6414": "1c0932fc9b4371829b3db0d2d31e55eea4c8bca7f3da025c70cc2b79579d44d9",
  "1159f1343bb1c866040b7cf59243f7c0135131cc74ecf57b80b6f9a2bfaeb461": "6d262be0fa7493e8afda6d71461d3f6e6a207484c2b88a8d369252445c8490a7",
  "17cedce9279f5db5a7f3b7f65027fd19e54f3e1924efdaab8f5bd560adfe331e": "ad7de0e62f2573d8d4a6f2050a33204939f560df71708c59253eee5879735b72",
  "3c716e4ffd442cd802a237906a2572e365c4965b372ddcadcbd76fd15c77887d": "a6edc4c6c7e4df2353311b5fcecfa1346db0d42ca4ccab4eb4ef5379cc938790",
  "54bb3d7d07d048d6c5f9041fd4776b97bb05095313a88c139165aaee431d5cc6": "c0013b782970370fec621d495612ab95f5e26fe1da3ecbd36c7f96fcfb199c90",
  "5d71d63c2bfa3aecd42c165c857ac3154eb0a88104fcf46434ab7126223505ae": "5475574ad4b4d956cba67142db8248bbc89f93edb762116f21490d62fbd63d4b",
  "6ce38c692da690a357f56c2b30756ac28a1a9859c233365a7ab1acdf70ef64f5": "ae4c254fcb1a5d7291a70d071aa3ac3f59437ee20a33a07ee5fb0aba40a548a8",
  "6e9327df2a539d3bc37e68d53c6acc2f9872dde1723691083cc0e61f496b80bd": "ae4c254fcb1a5d7291a70d071aa3ac3f59437ee20a33a07ee5fb0aba40a548a8",
  "7cf32f63a20574d4374b1b986fd83fe6697908e23afec02eb7bb169d435715f7": "963c1362814feb9fa7f8641c49be92437f118b645202e9a92e1d350a4df1005e",
  "8077d504beeb8d1fdc6276c61c27415c32ce917eb41a5c1a74f4a67af471bfb1": "a6dc453518bd3266c7b666c4affc98e62f4eca8770dab080e461049a0e7cf0a9",
  "87012c1dc53ade37f60b4bf1fa3318b8eac09ee2bb50b1f066e203082dc9c427": "8c2bf9c29d1872ce99d83e39d6d46a6581d98fc87a6ead5ea1d0dd4042a597f7",
  "a5bc5c27641acd1a47fadf467d01dbcee7abbc1fb3a7e054bc19c6f5e2347e56": "27b7a166195da265e9d618e1d1d4cb63f0abbac3fadd34c99c2e66bbb8fcc8c6",
  "a9e193952ad5934dc244ea56edb902d1607c8ff03283ba3aa399375944ace6ba": "d346cc044c87e9dff9f73615be6dc54bd5a3133d33a4d04f54871c90484492e1",
  "bf6766ff46bbe87fde4cf820bd90e9d9d230054c33fdacc5bddfba11bb4001d1": "610e1debfa550dcd187aeb653d075b14081ea116db6884f9b71d09e378d74678",
  "da3abc436a8884c1060ca902d3abb94d607d558ad7ffa0f7cc7b4348e2fc75ff": "468112120bea4ae8fc4a9f71ac74acc9b385ab12e86d2cb1499b0a2780df6d9b",
  "f2e2f7f97cb5a700273f59cbf27669e76e01e6cbeb741b7a4f88d6b100896e7f": "9b3a12eae308b88ca17723bbc76731b85ebcdf53095bf812f1a8313e019418b6",
  "fc36f2ee0893debb2d873b7856aaca07f6af4d1f5ee9365d64c7dfab84ebb767": "30463120c139c5bf11d438978c8e5f5f1a77219c442687a58f167a0d1f2ac65a"
 },
 "docs/읽기안내/레벨4.md": {
  "08ea2d7e91cd04555106d9ac73ebedc02394abb4bb583754c6720cd2461fb5fd": "044413db360de26cb76050265361a404a66f4ed23c33a8c32da43a9020fffdf7",
  "0953fa381fe3135063707af12b899749bf3f88c873ec8d56e103f6b6829f7baa": "66976a6e72acee57af2fa328a6d81b8a20bce7aac30ecb118c60c5279d71cc43",
  "187191ebb5c329a1b2d5d5c433e67969a2cd31678dd6cbbf5a46e0904bd9676d": "4fe027fa69fca056433e0267ca755d580cabbe38821a3e792d2b734f9f6085b6",
  "32f1b8b5dfe37abc14837f279e233b636996dbca169b6cc5be1bf1601c9a520f": "2a4d76662dbf936f0aadc18102714712dbb78b7ea39c976b71db4a16caaeaf29",
  "4af8fbb7a85f6ed52e993e1152ba18689c0c789871312762f2c92545dbe0a7e0": "fcf949abe1e568d7c58ec1c833d4d5fc3be94377e228a5a47d543bad009edf1f",
  "4c94ab10627d6d88cdd1fbb58a416085c3dfc25ecb41e0c30da329688f68605e": "8b711c1430b4482766d4d16e092754f915a1d100e183d7428f0865f21d0c5e1c",
  "529695fda184c192d5b90797b5ecde7d55370b2c706dfe692632d95ed67c5b96": "342317d589af6548a6d25a038c989973bb365afa46c29998eabe0fca9c67c802",
  "670d0e2c879ad8ecd9b2667edad311f2328ef082bcbb91dd69adc65aa46f5746": "0db7f7a1b930552f0e909ebf2add92f6aa6acc4e3f2476c4756fc83cbdc22dec",
  "b04d044b23b8adcf656d31d7fce56af8d4b538cafc240ef1e67df36d58e9bab1": "65ce7927a6eaf056522277be5bdab3ba09f6438d161a634d627b71ceda57dfa2",
  "bb1ddafe81c4f5392ae601bad3f2ae07461491acddee9ae32c7bd5d9cd2936f4": "342317d589af6548a6d25a038c989973bb365afa46c29998eabe0fca9c67c802",
  "c6fee67995e768eb4e5f1f1cbf9adb5e6991203dc85b50bc9a95c2e5291f89a4": "0c6159359f2bb1275b2cd4ad9c042811c7611c42d54ae7bc34eb516188ab49b5",
  "dd5585aeaca61c6fa578c28ed01a8f05fd75b45f55d5c2781d46bc03ade0ca8a": "97fb7dccc0ecae5f9220a972af0cfacef46c7f3953a0b70669b69feeb7ffba7a",
  "ddbcb4d47939fb3b6123ce0db15b47b022897c43dec2793a8c95dbad0f818dad": "6a03a1e269531f09e0873fb9ffbef621574ebe953db5d8cf58b3ed415d672d00",
  "e44b5ed07b9d6064a86254e133ed4f3afb35965612e68b39a3118622d1e4c1bd": "14a49c4108e5beee133ef3cffb0de730d94536acce84704ddf3cea1d777834d9",
  "e6df68c2c11ee30acd85a33188c38a626d797f0f26b2cefac8a7869258bb42dc": "e64146d2d87478868e650798c766658b5199ef49f384b1945727e4b130851b83",
  "e837707b3878df163e21b579931543069260ef7b2a3e31fa1cf720c2680320f6": "38191dfcdab8bf9c7b4864de3ee6cced5bbe1c572f1000f5c0cb7c5b99db54ba",
  "ef1ac7b7fb17127845c8561e92bd7dc2e14037e79a300618c139ba475c6a3be8": "dbe59982faba679f99f4d8aa217fe4d4c85a89b6ce947fb653be47935d1823f0"
 },
 "docs/읽기안내/레벨5.md": {
  "08a99c1109533dce3bc8556e50c7906964cc59efbc71c4f6ff3864d20623eed3": "3513789ff97b0a8fd4466e932e66323d9c61ce5792ab33c7c54adc22a853df1c",
  "1bf6ee3ab747b4d1977fcf9b065299b84284999cd1914665cfb467bba4c61398": "f507e74f8895881bd1bab8d84568d7135cbd265d04809df22c52ed3812231eaf",
  "1c813aa29fb2517a6a03efd0f681c6879858217f135ef31e204c56b207c0af5b": "55da32bbb8195eda2edb163efc0f699652c814a1b3422fb40eb1723ca5921d40",
  "254e0069f2e40c8b8685663597f2f253263c0bc6a420f2a3bfc43aa879cf6b63": "e7487b141a26d3c10a20e33d14acfc3d2451702f6713009af1357d95af203c30",
  "33ace9939481bc7abcd3cf8ae5d08be7750131f495a1e6434256accc93231a88": "db8bca9438aa22725c5bac7dfeefac18b95b822126acab1f9e80de8f37e4e8eb",
  "3a8c0c62dc610632043d1ade4bfc8a21e3173d1b47d0d9afe23c04f2d278867f": "1959f059d6cc27543c5ace10bdea5cc875038475d821a2979fab48616c12ee93",
  "4279585bff239fe747e124df510bd4883a7b1a4690c91053f3d8ca21ee98993e": "835fffe76bd5d4b3fc33436b7a6e685d60e1a37e6d4845f8a78ec0d1f9a14760",
  "44faf0ce6dd35284ae1be70c86303f59be90c25d7f0d976d9c0014bde825b702": "5670391a78723638adff524f4c935a6bc6afecb60357d11c2716bb47495b2250",
  "4d5dc1bdeab5358bef9aa286c36a10b51b17e3bec073fa71901760937aeb06a8": "476f893139a46333fb98d9535a3c760125595f8a6f91fec281ff4e371ce97b19",
  "59dc4e3320fd3c5823a498184cf15a3b277103ee4b1e12db2c18b7b55bf8c57d": "000b0bcff04ec6396ad2316d2284868e12527de62aaee60ae1cc26f303ed9047",
  "5a86d09df6ecf864dac8bc4a0848a36031af2ef0b2943ad070d7900f077c1522": "3027c35905dedc35d974530971e520728b24610adada488f3b4cf237d5cf7cf4",
  "5f3e763c9be13e19165a8b917520e2b8092052202b26c3d36c4a6ab743fe27c8": "1a0fbfc4207761e3daf04479d811b9b19d1f18c7cab626ca016da541250370d3",
  "75794203dc75591bd00f9ed3c497656c82969afccd931318bd62df6997433182": "0023d62916a9c03ee1b63e3b2edd69f1bca414b59bcff219b5a268af780b420f",
  "b4c3807e89247f3f786e95974c806386cafd642fb317035f60851d60c0c8a792": "a68f3914d9e3a6643935fb9bb09c5ff736f47baedab62cbd5a1cb12e24bf7801",
  "b7d01552067c66645ae8ad4acc74f5b322606954bc06aad89431e4531d1f3660": "3027c35905dedc35d974530971e520728b24610adada488f3b4cf237d5cf7cf4",
  "dbf828996d8515e9abb67c922fb582457d44e3582e5c01a9202ca96237d73e8e": "7be3d813d510fabe7f4d8fbe49905ef42a9e65e575c47ac15a381a7695e05bb6",
  "e96328abfb9e34b3f378bee850d924736303cf064923f8fb5a4364f6c6e26847": "0914e6734f7ec562c2228cd93e820f07dfd0750aac1a9d87ea7336d1473230c1"
 },
 "en/README.md": {
  "0047b52979cb79ae8108347d4b613dee3e657b632bdf9550763bba88bbd241ac": "bb90c8200fe66f3329fac8e5136bc0e9ee1d44cc26553aa24c69ed68d308c7f5",
  "15110ee573a5a9984d6a569cc8deda842e0481f111b8cf70e05ac342b7f908e1": "6deaf8e12a68d38e1a68188351e1ca95f67375f16799d3293bce5da140f2345f",
  "17add1eb31f041165c6c7a3c2d5483321fa008e57ced680af2a35e4a5f985c26": "bba4b31ab71121ceb77b049c8363b29b19ac4a1d00bff444da5afbdf25873f7f",
  "2a9f408aff33a85c4e18a04881d915d5a2bff25ed6856919f02ada6ee630c318": "c5cf63d00155f19766785a33a4c767239e2f07ba45fff262ff0314efc32e1de5",
  "2ec24b77086ddd5c93a042352f33d8c40e1c8b576d12781f6717ee79f7b552cd": "03c1436ac62696a00633a85687c56e25b244baaea0a1ceaceaf15d32140427e8",
  "40644046067da263b3511845a927bc58dd0d0c3665d4b5c23725f535c1772b02": "8e961aa4ff36e04ab7b172bd3f2d9b153d6dc558a0c37b2aee9867fa3f9bed1b",
  "4627bba3953c3d0a4f19d6c7807d926b5a3c3eedf7528b0d729da9e89b19c2b7": "ddc90cdf842b0879467d10c8666fec50f8e48d19049fafa380402d735f5f2119",
  "4b37083f2b9b531f5cf87618c9a8d9b1d04b63bc7583fc2352e20efb195e050e": "237f9a09e2c5f9acdc3645ea70516d02dc283b0a82d0c55248985458a5503272",
  "6885d41e906848e95f74e785e72f6d15c296171b31483112ba2df17f37a07feb": "151303597fc4378cb394bd291cdbfedc947fadbae6433cb74e3e4725499bb140",
  "68c556eba3a6ac013ebe548f066dcf4ac53b1220ed0f9d648e72850a69b5fd96": "c57403eca89cc95c02e7e5cdc34c8a38a3055351eca0efee90e3bd859f1624c2",
  "7fa08bbd21f29613449252ef65e145ea443dd2caeecb05dd9043a1dc372e7947": "dbc2b05084cc24425544e751f9b96c815bf61ecdfe87c4381949e65eb494c146",
  "ba63ab6777eccbb8962501d1a03c3e5cf192a494be69c86789a334f2ce0e8fa1": "9f84279b9c1fdbcc49f7249fb419847c04ac4df2f327e44b5533a6967efd3399",
  "c8d912680542036c026f391a9f7ee4781d095811761af3082a58acfca470bbe5": "1c932902b331e9e6a6e788c91b14acff1bf58ce75ed8896190e1f13dabd8d2f6",
  "c9c5166b42881ba60590450d35c3136181aed9bea6bda440392845f9f101f15c": "b0b2de0f529b23ba423de255f8b060cb134f97af2ea4e16012eaaa77430c5222",
  "d630e5f29be2e11bf36b546c7eac3724e1743ea042f73869c13e733b19e48c6f": "6848f83c22be82007655612f87b4dbaddda1085aad827daa08b623c4d09c5353",
  "f2ce0437c901f47b181a1020e4131aace6081d707615ff2b17d628320f02e881": "151303597fc4378cb394bd291cdbfedc947fadbae6433cb74e3e4725499bb140",
  "fc92f95204e24e605d0de73b8fe0554a85e7a13b375c4a27e06d04aa25fad382": "d431f7fc1610b8ceeae9246c3c1cb3ec64b051c530a73051d33effd73d49bb8a"
 },
 "en/docs/levels/level1.md": {
  "1b52e4a5e5fba17ab36488a15d4c80cd194b828932a21a0de99b66d56e384924": "714a55be606c50fe8a8b0ab9ec96f5a4f8e8b5f0185ee13d4e96772f66a03042",
  "1b550487c39a6f1050a4096c8045e4ebe40a58739fc6f959e0a4688ac96512f4": "7252db722ee4b94201916e8537ad0758e12c59bd568c36e2961e0fcc6b3fc0fc",
  "1c390d812e5570f1ccd2abf05a980e20eb39d817398be9f30d618c15944ff958": "c15ceea884327e5a95ea2e8043f6c746959c887cc3c0ec1125df22b8a155179f",
  "22feca2b7153bd28b1c42bc476f8bcf4b69ac68959186ad8633c6477a9a3d822": "15cf956575f3ddde3a94d2f0991e807eb7ffb6da96f344fe13369eeba66a8ac2",
  "23013f681d370e54e0aee7b21fea49e44eab388ee8852f93bef7cfe0cc77044e": "58c18596e4e9c6c437770fe066036661b8a1d4c58e9d033861322ba7a01ad6c5",
  "4344127006943152d7aeca0e556ad30e0f31c72593ef01b27f33e78fd7944e58": "e2d915a124dfd7db174906aaedd8d19b1c43b2067b7add3136d65fbaab0ca074",
  "4f268de101400e2359234670252ebf21a48b9074c7dcfde7616ca84daebbeba2": "1dd6457643a74e36ed3efd6bb7c911a34c1e59a5dcc0b889695b80c28c25af54",
  "7012b463ad92319c498692ff8800c80656000a9e362d481a896d79ca9bf29b48": "19d10f6442605ce493ed9d995877f77a264b551fe3fd3e39a14f3d00ff7db59d",
  "7a1ad5f8fbf16c6287febf65964be1188fc2caae7730adbfd12e131d23ff177a": "818080277db16c30a6a841f16cb8033d0863324cbf26607cffacfee93279d50d",
  "7b961dde1a0df1d8ded174fd960f9504b293e5cfd825802693acaa922250483d": "12e68c67fde3c9606deb28d2c738b8b06a288ae89c41a96e4e567f255d8cd428",
  "81924cdc1a981efb83ae6f328051aad40257411063ce16c3efd8ae50cc55fade": "e2d915a124dfd7db174906aaedd8d19b1c43b2067b7add3136d65fbaab0ca074",
  "99cbd4add2a99ad8a7c431e5b4783d280c8e996b76a2a80fbfc037f121a4c4f9": "b1b3e065b9899cd4af3f6bc17c06e8b8984677733fd8eabc8c40d37cc919be49",
  "9a38663ebf38dccb5c76773eff08f87d1317a796dae3f7308664ec2dcc056539": "e6e4f7d9b83335a3cafe40647570b7ccb08bed796fb2e082c9017e6579dab3a5",
  "a6db620c676ca0a6f36d38952574c5a3ac91706ca28bb9461f2b1cc6d645f6b4": "3a6d23559fdec904625455d73e27b0a0d4f3f4fae4b219d92394a8dec4c70a29",
  "acb6bf647dc763600ac0d2e4d47035f47344b37567b9a6fef47ee0019619901f": "3464288d05a2f7a56f7d3f12094573e26783999ae6ad1bb03dd6151fb1b2ec8c",
  "d7a7df5a4ca7a733ea9b96f0f3f658db6c49d0dab32a6e71f52b9e52bb531115": "385eda09d62ecf5bfd30dc38bb4addad0700f06bef93f516179eb20e100e8d46",
  "fde1a55a49ef1795d614b0309f3dad4d2481d9722d665ee959c18201e25a0288": "68e282c703b48a3369f01bd1ecebab532f8d47b17dac12f8c0ddf650de77e55a"
 },
 "en/docs/levels/level2.md": {
  "0d1fa0724fd078514dec7f97213cd3d108144d2601742ec4e46971bd40b4fe2c": "c2d4e41b603549a121c73b01b2472281512ed8c95714961ed738662aea90f50a",
  "0d780772e82dcf97d0b23d95e9a425297ba05dc7661da020112838207dd0a60a": "0003008695c60c54dbe990608b5fd9a5f4015ca6d72aa06305daaa5d558254cd",
  "21f1cefa44b2e7c9e0b95f4460525b07f2c878510626d73724317e6b81bc57ed": "654cc539ff5a6c53762501d5ee373f26da4687e4bc90f33e529b47942ee3d4a2",
  "2343e29aea100a442c09511a3a72f1c325540bfd360547420aa74ada853dfa34": "0d11d82089509b133934b580e504f4670eeeb18946f29e039e23ead764f196d0",
  "2c4cc01f74e92bdee1970c3091aaa55c82486be7cb03e68bf7dc13d52975230f": "684f4b22f12848023e2a046a10493158ab4e0b29ba1df932ddfc9fe28075eb21",
  "2c9337e2c47d5b008c4161445982d6de7fe304e0e1d616ce09e35cffb736e8c2": "478c3368e3ba27e6404ffbfdd4749d7db10926247ae11a8bb54238a0426b32f8",
  "2d5166cea87ed02e3ec35297620a9972388740aac61004edd8383c893f200644": "82c32445ab9c2d4f2090a473e8dc07008e0f80f24e91805855e9ba90a80d5a2f",
  "34a8081842aaf9ee51e1c7e8e0fd8cd6414aeacb6c310eb4bfad68b0e3ef73ac": "44bc8727b015a45f16aaa24ae0abdabc34a10d77925bd40043fefbebb952cc62",
  "3c2a60d0a9dcef9594f6c994b1e5c2adb44f8b8ea12852aaf68b9db8a997d031": "8b629266fbbbb92db8be9b25967ad6e7cd3ebc023d726f4891b2a1bea40e2f88",
  "42d19476027ce53d779ba99c531fad50fcfd60ae25d1cc5f5afe9d43f7270f9b": "cacda971e563e2da2a6f54ea283aa5c53a9d05a06792cd36bcb7bb41ae25e4c9",
  "5198f5267790fda1df4daf8b7e8a853151848d98a5cdb163c21aa6134a6baff6": "8af119713f877887ab06b7ecb941a8e55ca9afc9046928251f64860f86392a5a",
  "62bbb1097076e76ba6defe529907b6b1957913e5b5b3836fe7acc1f14733f9c8": "017ea1fa7404b80ae728ecab5a293da200198c6fb046e9ddfd800ff3b365877c",
  "85d07adcca8153d881ae93180b3a31eac899f0902cb5b10ce9dd88b532dff9df": "081761805c155129d60cd5a88a7436147319346a2022e6e797d71a87fc0369ce",
  "866eb72d17a667d638760bec0cb0a5040b558fde3807ddff0e4cbd8e830f8583": "42aa905b54751f61ec505e80b5162924b13b36887db33ed79fe26f65cdfe587e",
  "9b465c96c77014115f1fbddf4ed9726bc9e74086805e65844c3602e5a5e67f8e": "c484e5fbea6857e8a7fa8f1596643d54e5fd7b29521bdcf1ca53186c52a14a4c",
  "aa5f98028f3e01b7a41ee1bb92fd2d4b2caadc75af2dd3421346b3c9cb20f0b4": "654cc539ff5a6c53762501d5ee373f26da4687e4bc90f33e529b47942ee3d4a2",
  "d14763a385ae434eb6b60274dd7de87ebf6bff870d231d9b2614ee51084da832": "214a5c6eaa8dd6d7858bae00cc5862c34ad5a8339c5e6be2bd7495369529b589"
 },
 "en/docs/levels/level3.md": {
  "0bb248146f928fa3569fdc658c19612c6a7a3750241068632e1a2217f9f57f57": "e1fe58af8f885fd76c5bfb95601fbd9922cc3626edb3bd0471ddcce5f513f68f",
  "0ffb39984d97d3026761ce52a0881153645bae72bf84c705cf2fe28fd3c5b5f9": "1cb61ab28a11ddf572272a283d736aa6583ded0b0570fd628df932624d0f859b",
  "237fed7e56a35b0fc0eb3fab6c969b82a46af20c77dfaf0351bd17072ebb061e": "146b9dcc199b4077e9b2fec9a4ff65676ab7799d54505adf613cdeb080bb9eb1",
  "26ef2631c99ff3718e3a825ed1c093d81921f0cc27287e6ea46389547efcfb7e": "0df7b7360139fea61ba169e8e59116254c4cf9865441e914efb0bea89652a6fa",
  "2c6c8a465aac1c5412b4da81f279b1683e20887129c75f503f2c95416dedc967": "3705ab039dc933e9dcb180b5806864cf629160942f5e79f6be39f324b1425343",
  "2e00fdb5945178cff33ba6051f7d20485e5266d8638d1e98e8c51d4bbfa10fcb": "d0c2e495b3be291ec643efc8ac1326c0e0ff023880da07dd7b74fc5ee0f429ae",
  "3511e84752f8dfbf47da4b2f1c933630684376a1692d1752c0a920f34acda018": "2e46286bbc69ed3b3b4037d1890c746c1d7f7fa4cbec28b5463e08f16714d49d",
  "4ec4ce1d1a050bcaad4a0cd1d7295f7c125d179ff64255703de2727a364ff100": "1cb61ab28a11ddf572272a283d736aa6583ded0b0570fd628df932624d0f859b",
  "541b03a1c6e7de7dc344fb0a37042d8b0b16427b849ad819081197f4fae18741": "4b7c7dc56121ffe5cca6c4ced0e57169d8e2006d209ae3afd17065488fdc495f",
  "54bd8e4c9a3c9b60285fa17cdc919b2fb8df27136fabaa34555be9debbb4ba35": "0b184b7e46becc15a881c5200245a27e96c00147e75595edb72e44fc2281c360",
  "577b2dadc79c28e843c9eda463ee8e087e6a7bacc40c1051be198dfa5fb40838": "f52b76580a3f266537c90c931339252821109c726f59362644eae46f432d1e7e",
  "6a4f04be87ef5748b68bf6a030fb1fb6ad13253d2f0caccbeb408c55ec2b23e5": "717316b6a12c3d8e396cc5619262fd79d9c13c300a4bef72e3b5d6ef5b477d79",
  "73b405a3e008fa8eed46e9cec841561ae592e985102a689ca55ce001ea0fb41a": "ded574d331e87f4288ea7975a8a1147390b5ae61356dee21870935b2945fb8db",
  "8281682628fec908a933f1e66171641b43327980a326f73a54baaa1fafaff94d": "478508c1750c8f1521d5e1c99904a0d1e493a0cd27fd9c07fd394b801dbd6650",
  "a5c0c363c58b36b11794b1a743c44b8d95ed3d056941877b2e4b820d50e1970f": "b7d14de833e19d84613e00641b541e0453f2c864cd353f155df75226867c4ad4",
  "d1873ea59210f9616322f375663e7d916c34e2790605157965eb277a7d09576a": "a3424b58b29b9a9196726edb0e86369d40306ed856506063d2a1144aeeee08ef",
  "e3bb3e67da5cf6d49a03f13b4b1913a78386763e7cf64d2055aac5930be81af4": "cc7a679af2b8da4abfb0c59e3a08090ae1d7886ae7d120fbbaaf1e1a7724d9b1"
 },
 "en/docs/levels/level4.md": {
  "114c99511bc2d13cd70455377ff1f9751bf20d10972920e93b26cec83f18a618": "db293a3b8004f8b82db0e5c062b8137912828c298b8eca49156d70a8050babfa",
  "1d16ce5a71ceda8d23eac181d460d00c80a32e6e22b30a041ccc89c8cb335832": "f83d4dcfd8e17013e84795bba469b5d3b6a34b3abbf89df991eca5778de46f90",
  "38d34100fe0db3f77f186006150d65c3cfcab68ff1fbb7eb5d0131681ec2f4a6": "7b4582e5a5c959cccca396f622e345b0920d831f60d62f2dfe3a9c73f7017e59",
  "4c54d3aad5a0722a7e4fa4d8c8cf8bd3418d99877a2728669a68deac67ff8a5a": "c3412808c789da3a4bf06f5c0ff2c84fe350ca0a26485da021dfde4d2fda3b40",
  "4e22e25965de397e5406235da52c6e9ee63af0dd61ca2c485616577c4e67d2ad": "3e86ce2a7a71e84a1fe854f508ee0aba5a4bc7aee25fbb1a2ec57168234cbc63",
  "54896d08296e654876227193d1db9c44e3148e81e44dfb04681b4bf1f89f5f8e": "07e25334113eae217e70104b67f95dbcf979a135ddd85388fac8c443c3fa67ad",
  "60169a6b7c307beb44b3ae5faca41d0363ff491aa3203fb05435e9b51fd8e02e": "07e25334113eae217e70104b67f95dbcf979a135ddd85388fac8c443c3fa67ad",
  "6939ac12b3f643e58e7c9722fa7a52ccc69fea56b2e8b9e6eeb55a2da62e867f": "72262078993a0f0f47f9f67386dc1fe0edf15d23f6eec2fe69966c07169ae91b",
  "7036dc27b0223c626e9c4b768d259f0f7431941b0b3347247f3ec3584c92270d": "aa08fac1ef70f0ede0dab3b55042677ae2a2b34969a171d201912d3b8565dfa4",
  "7d94114de42847c0f923adbb2836b30d5656aeaf97de5b3cd69dfda893580c09": "ab40c65a7095b36d9856650b6f69845da49efd0af954741db0aede416dc97146",
  "9a7c399d72d3a4f230b5b03d6aeddc652aee7553b160313ee79320c54c56f8fd": "7a99d787d9054399f3d94c06f91674db6f7ff1da2c72b990a9f05b559cc7999d",
  "9c0d6dc715455801fbb9887441c028ab4827833c1369b17e71f911ac300401f5": "d0430badf1303ba6fabf46cbc54bbc6f489812ad5185b65be09dd7c75050c0b0",
  "c213beaa91b20943508632b5e706c92c0b3c589c5d47606613b6fb041d0abf35": "424e3a8923a53c7cdc424bde931bc9056d085db51f05637859ac58aec52b8460",
  "cfc97291de1acbcc060bd1b8c35d78d7614948afa0635fd9916d7994d67954ec": "d6c4ca57c669b5f81335048b2c6b42f09e27e20d48818f945034848ee83840e8",
  "ead3d84fab1c1358073ec94313cf5bcfa3533d520d551caf1ff56a5e195cf091": "72f8650c40ce6f047426c2203935581dc7532085f1c24a33a5e867a6d9444173",
  "ef48b9b4cc2b2d8c557168dcef79a5379e7fb36250102e47dd9966e4a85752f6": "6ae462cdbab5c3ddc262607af57e9712c431374b80fd1985bc55e31b478931f1",
  "fc46ae3016277ba343710dc0353b2a1fa19c5c99a40c5a37382916689b40f14b": "3be1ac133fc92fc7d7e19ca299c04d01ec1c55a0a18a3d2d9c63f08e9ca7172d"
 },
 "en/docs/levels/level5.md": {
  "1908362b1cab5dae31c128e69104e0f3ece834fc2852e2a9ed99e001b87bd82a": "9da2b05c1eda1377e94239b0c17a260c0de96bbd29dcc9b20367fd1561a97e48",
  "1dfce1dff4de3507e393c33babfbc96749b41f57dd953e3e576c7f7c691b470e": "b753aa277bd62202c33d1b3ee2aead16bb30cc2d58b65eff32dc7d5e7a2e0fc9",
  "1f09792567f82f906e0f900a9891c28b9344a11e7dd12445fa8fe84a73c795fc": "1d88ec6b9fa76af52daa6a2e4e35a9bd85f292f7c8db2e8c9b649446915d2add",
  "32d377d161f8c9145780d9982778e7a7ca7044ed97686b012bbd1695b99d2d6a": "b96e2b69d4c0146308ef4bfc797e35196f2c596c1d54a1e5b16a7dba747e69fa",
  "438db4cd9203521bf6620c3663c4cc17b1421db95391c50694b3c42c64d1f54a": "161a0b00043edef3889a6a2c07f2ce7d9b69b9c345a1bbc1e5a5141b2a72f3e0",
  "4c52491b0881a0faa1cb1fbb14632c1c52d74005dd5a4f686c29dc28b5eed89c": "70705e7bd3504227258f7406d1c69cf44b71ffe3adafd9428196f85ca8d76877",
  "50006c3c9566d5eef118dc75b955001af1cfd158f35f64d6763036890ee9ebac": "76a6305c2ba62a8a4064f75d6c50b3dcde2e4228532891dbbceafcd526efc2f0",
  "6ea9d2359a89b66fab9d10b6f779541a35fe627d5aef1a3fa72d77f5f832a526": "3477346a297affe4ee496c424cefead5cf360561f9b57b2bfc9a46c6b8b608a5",
  "7edfcb2c62b08b8a141d09e9e4eedd3f29477ca059da697333d24ca53265cdfa": "21a719e2abd6beaa1325820898e09328360230cdf5db6b0d81a0f5e521dfcb50",
  "82993d79d5faa11e180fd7fcc0ffd836e5fd000b725c565ed4e2da27aab88967": "0ccb7917268cc14d174a7b3dc6164c361ea61cdeaa5e20204d4e07d1db916685",
  "8cc71892e7513586b25b5674109eead717643774c65eb6cba5855a0e33217e78": "942b4ea48ade105cf61939ddfe7effe5c296be1155eb5523e620702f499a88ce",
  "a2ff650e6e81b24e9bde08edb4326dc29b99668941ee2069d3a97f9b5115a07c": "11b21edef529e31a25fd9b3768207548582d515309368c6f4299b6096548b71e",
  "afda0653820fab7292a91de845235aa15517b4aa086a09f89d55f766ab84e99e": "f62ba5f4e09df303943aae38cb6f325e8cb6edcc62e654e734b5f6dc72c9cdc1",
  "bf9d14818dead4776d713403a57554e4fe93a8afed16bff54c026de058e2db19": "e1d130eef28ab5cf41e69c02437ef6a4e2539e66f9237c64a39bdd910885bb45",
  "db0061210c4205e3714c83bf98503f1bc4521d302069030b9e0d5b13a0c5b646": "4d1e0d117c738e7e0ba6a3826c99d9b12615e1af995fc3fdf89aae273b052946",
  "e1032ac9a500fd71ce08eb3c57c0a95cf8088b84758e224113b294ce45bf1858": "2dc77a7fb149eb0cdcc7b1329c8bf8bac6bf53e307dadfe6821f1147e5cdb570",
  "f8d1cba28698ed42937c457ecff2cba7cd645f5fac9c82cc6e28f8ecd1f79dc4": "942b4ea48ade105cf61939ddfe7effe5c296be1155eb5523e620702f499a88ce"
 }
}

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
  if header:
   current=READER_EDITIONS.get(name,{}).get(current,current)
  if current==row['sha256']:continue
  if current!=row['before_sha256']:raise ValueError('Concurrent change: '+name)
  if header and name in READER_EDITIONS:
   formatted=layout_document(name,d)
   if READER_EDITIONS[name].get(sha(formatted))==row['sha256']:
    d=formatted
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
