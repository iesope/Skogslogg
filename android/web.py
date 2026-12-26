import re,shutil,os
s=open('../index.html').read().split('<body>',1)[1].rsplit('</body>',1)[0]
def rep(a,b,count=1):
    global s
    assert s.count(a)==count,(a,s.count(a));s=s.replace(a,b)
# fonts packaged in the app
s,n=re.subn(r'<link[^>]*fonts\.g(?:oogleapis|static)\.com[^>]*>\s*','',s); assert n>=1
s,_=re.subn(r'@import[^;]*fonts\.googleapis[^;]*;(?:[^;\n]*;)*?','',s) if '@import' in s else (s,0)
faces=''
os.makedirs('assets/fonts',exist_ok=True)
for fam,pk,ws in [('Alegreya','alegreya',(700,800)),('Nunito Sans','nunito-sans',(400,600,700))]:
    for w in ws:
        f=f'{pk}-latin-{w}-normal.woff2';shutil.copy(f'fonts/fontsource-{pk}-5.0.8/package/files/{f}','assets/fonts/'+f)
        faces+=f"@font-face{{font-family:'{fam}';font-weight:{w};font-display:swap;src:url(fonts/{f}) format('woff2')}}"
# nothing that needs the internet
rep(',el("p",{},el("a",{href:"https://en.wikipedia.org/w/index.php?search="+encodeURIComponent(a.la),target:"_blank",rel:"noopener",textContent:L("More information")}))','')
rep('el("a",{href:page,target:"_blank",rel:"noopener",textContent:"Original"})','el("span",{textContent:"Original: "+page})')
def swap(a,b):
    global s
    assert a in s,a; s=s.replace(a,b)
swap('Sightings are saved to your account.','Sightings are saved on this phone.')
swap('Funnene lagres på kontoen din.','Funnene lagres på denne telefonen.')
swap("Couldn't save that change. Check your signal and try again.","Couldn't save that change. Please try again.")
swap("Kunne ikke lagre endringen. Sjekk dekningen og prøv igjen.","Kunne ikke lagre endringen. Prøv igjen.")
swap(", and check your signal.",".")
swap(", og sjekk dekningen.",".")
swap("Åpne siden igjen når du har dekning.","Åpne appen på nytt.")
swap("Reopen the page when you have signal.","Reopen the app.")
shim=r'''<script>
if(window.Native){
 const blob64=b=>new Promise((ok,no)=>{const r=new FileReader();r.onload=()=>ok(r.result.split(",")[1]);r.onerror=no;r.readAsDataURL(b)});
 const col={doc:k=>({set:async v=>Native.put(k,JSON.stringify(v)),delete:async()=>Native.remove(k)}),
  onSnapshot:ok=>setTimeout(()=>ok({docs:Object.entries(JSON.parse(Native.load())).map(([id,v])=>({id,data:()=>v}))}))};
 const api={db:{collection:()=>col},user:{id:async()=>"me"},assets:{upload:async b=>{const id="ph-"+Date.now();Native.addPhoto(id,await blob64(b));return{id}},delete:async id=>Native.removePhoto(id)}};
 window.claude={use:async n=>api[n]||null};
 addEventListener("DOMContentLoaded",()=>{const d=document.createElement("div");d.className="backup";
  for(const[t,f]of[["Back up",()=>Native.backup()],["Restore",()=>Native.restore()]]){const b=document.createElement("button");b.type="button";b.textContent=t;b.onclick=f;d.append(b)}
  document.body.append(d)});
}
</script>'''
css=faces+'.backup{display:flex;gap:10px;justify-content:center;padding:8px 16px 24px}.backup button{font:inherit;padding:10px 18px;border-radius:999px;border:1px solid currentColor;background:transparent;color:inherit}'
html=f'<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>:root{{color-scheme:light dark}}body{{margin:0;font:14px system-ui,sans-serif}}img{{max-width:100%}}[hidden]{{display:none!important}}</style>{shim}</head><body>{s}<style>{css}</style></body></html>'
open('assets/index.html','w').write(html)
shutil.copytree('../p','assets/p',dirs_exist_ok=True)
