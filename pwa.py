"""Adds the home screen (offline web app) parts to index.html and writes sw.js. Safe to run again."""
import re,glob,hashlib,json
from PIL import Image
s=open('index.html').read()
head,body=s.split('<body>',1)
body=body.rsplit('</body>',1)[0]
body=re.sub(r'<link[^>]*fonts\.g(?:oogleapis|static)\.com[^>]*>\s*','',body)
for a,b in [("Sightings are saved to your account.","Sightings are saved on this phone."),
 ("Funnene lagres på kontoen din.","Funnene lagres på denne telefonen."),
 ("Couldn't save that change. Check your signal and try again.","Couldn't save that change. Please try again."),
 ("Kunne ikke lagre endringen. Sjekk dekningen og prøv igjen.","Kunne ikke lagre endringen. Prøv igjen."),
 (", and check your signal.","."),(", og sjekk dekningen.","."),
 ("Reopen the page when you have signal.","Reopen the app."),("Åpne siden igjen når du har dekning.","Åpne appen på nytt.")]:
    body=body.replace(a,b)
faces=''.join(f"@font-face{{font-family:'{fam}';font-weight:{w};font-display:swap;src:url(fonts/{pk}-latin-{w}-normal.woff2) format('woff2')}}"
    for fam,pk,ws in [('Alegreya','alegreya',(700,800)),('Nunito Sans','nunito-sans',(400,600,700))] for w in ws)
icon=Image.open('docs/app-icon.png').convert('RGBA')
for size in (180,192):
    bg=Image.new('RGBA',icon.size,(31,61,47,255));bg.alpha_composite(icon);bg.convert('RGB').resize((size,size),Image.LANCZOS).save(f'icon-{size}.png')
json.dump({"name":"Skogslogg","short_name":"Skogslogg","start_url":"./","scope":"./","display":"standalone","background_color":"#1f3d2f","theme_color":"#1f3d2f",
 "icons":[{"src":f"icon-{n}.png","sizes":f"{n}x{n}","type":"image/png"} for n in (180,192)]},open('manifest.webmanifest','w'),indent=1)
shim=open('web-shim.js').read()
head=('<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'
 '<title>Skogslogg</title><link rel="manifest" href="manifest.webmanifest"><link rel="apple-touch-icon" href="icon-180.png">'
 '<meta name="apple-mobile-web-app-capable" content="yes"><meta name="apple-mobile-web-app-title" content="Skogslogg"><meta name="theme-color" content="#1f3d2f">'
 '<style>:root{color-scheme:light dark}body{margin:0;font:14px system-ui,sans-serif}img{max-width:100%}[hidden]{display:none!important}'
 '.backup{display:flex;gap:10px;justify-content:center;padding:8px 16px}.backup button{font:inherit;padding:10px 18px;border-radius:999px;border:1px solid currentColor;background:transparent;color:inherit}'
 '#offline{text-align:center;padding:0 16px 24px;margin:0;opacity:.75}'+faces+'</style><script>'+shim+'</script></head>')
open('index.html','w').write(head+'<body>'+body+'</body></html>')
files=['./','manifest.webmanifest','icon-180.png','icon-192.png']+sorted(glob.glob('fonts/*.woff2'))+sorted(glob.glob('p/*.jpg'))
h=hashlib.sha1()
for f in ['index.html']+files[1:]: h.update(open(f,'rb').read())
open('sw.js','w').write('const V="skogslogg-'+h.hexdigest()[:10]+'",FILES='+json.dumps(files)+';\n'+open('web-sw.js').read())
