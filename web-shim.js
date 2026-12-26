// Saves sightings and photos on the phone when the app runs as a web page. The Android build leaves this out.
if(!window.claude){
 const KEY="skogslogg",PHOTOS="skogslogg-photos";
 const toKey=id=>id.replace(/[^A-Za-z0-9_.-]/g,c=>"~"+c.codePointAt(0).toString(16)+"~");
 const fromKey=k=>k.replace(/~([0-9a-f]+)~/g,(_,h)=>String.fromCodePoint(parseInt(h,16)));
 const load=()=>{try{return JSON.parse(localStorage.getItem(KEY))||{}}catch(e){return{}}};
 const store=o=>localStorage.setItem(KEY,JSON.stringify(o));
 const col={doc:k=>({set:async v=>{const o=load();o[fromKey(k)]=v;store(o)},delete:async()=>{const o=load();delete o[fromKey(k)];store(o)}}),
  onSnapshot:ok=>setTimeout(()=>ok({docs:Object.entries(load()).map(([id,v])=>({id:toKey(id),data:()=>v}))}))};
 const putPhoto=async(id,blob)=>(await caches.open(PHOTOS)).put("/_blob/"+id,new Response(blob,{headers:{"Content-Type":blob.type||"image/jpeg"}}));
 const api={db:{collection:()=>col},user:{id:async()=>"me"},assets:{
  upload:async b=>{const id="ph-"+Date.now();await putPhoto(id,b);return{id}},
  delete:async id=>{await(await caches.open(PHOTOS)).delete("/_blob/"+id)}}};
 window.claude={use:async n=>api[n]||null};
 const no=()=>{try{return localStorage.getItem("skogslogg-lang")==="no"}catch(e){return false}};
 const b64=b=>new Promise((ok,err)=>{const r=new FileReader();r.onload=()=>ok(r.result.split(",")[1]);r.onerror=err;r.readAsDataURL(b)});
 // Same file format as the Android app, so a backup moves between the two.
 async function backup(){
  const c=await caches.open(PHOTOS),photos={};
  for(const q of await c.keys())photos[q.url.split("/_blob/")[1]]=await b64(await(await c.match(q)).blob());
  const records=Object.fromEntries(Object.entries(load()).map(([k,v])=>[toKey(k),v]));
  const file=new File([JSON.stringify({app:"skogslogg",records,photos})],"skogslogg-backup.json",{type:"application/json"});
  if(navigator.canShare?.({files:[file]})){try{await navigator.share({files:[file]});return}catch(e){if(e.name==="AbortError")return}}
  const a=document.createElement("a");a.href=URL.createObjectURL(file);a.download=file.name;a.click();
 }
 function restore(){
  const i=document.createElement("input");i.type="file";i.accept=".json,application/json";
  i.onchange=async()=>{try{
   const all=JSON.parse(await i.files[0].text());if(all.app!=="skogslogg")throw 0;
   for(const[id,d]of Object.entries(all.photos)){if(!/^[A-Za-z0-9-]+$/.test(id))continue;
    await putPhoto(id,new Blob([Uint8Array.from(atob(d),c=>c.charCodeAt(0))],{type:"image/jpeg"}))}
   const o=load();for(const[k,v]of Object.entries(all.records))o[fromKey(k)]=v;store(o);
   alert(no()?"Sikkerhetskopien er gjenopprettet.":"Backup restored.");location.reload();
  }catch(e){alert(no()?"Filen er ikke en Skogslogg-sikkerhetskopi.":"That file isn't a Skogslogg backup.")}};
  i.click();
 }
 addEventListener("DOMContentLoaded",()=>{
  const d=document.createElement("div");d.className="backup";
  for(const[t,f]of[[no()?"Sikkerhetskopier":"Back up",backup],[no()?"Gjenopprett":"Restore",restore]]){const b=document.createElement("button");b.type="button";b.textContent=t;b.onclick=f;d.append(b)}
  const p=document.createElement("p");p.id="offline";document.body.append(d,p);
  if(!("serviceWorker" in navigator))return;
  let ready=false,failed=false;
  const say=()=>p.textContent=ready?(no()?"Klar til bruk uten internett.":"Ready to use without internet."):
   failed?(no()?"Kunne ikke lagre for bruk uten internett. Åpne igjen med nett.":"Couldn't save for offline use. Open again with internet."):
   (no()?"Laster ned for bruk uten internett. Hold appen åpen …":"Downloading for offline use. Keep the app open…");
  say();document.addEventListener("click",()=>setTimeout(say));
  navigator.serviceWorker.register("sw.js").then(r=>{const w=r.installing;w?.addEventListener("statechange",()=>{if(w.state==="redundant"){failed=true;say()}})}).catch(()=>{failed=true;say()});
  navigator.serviceWorker.ready.then(()=>{ready=true;say()});
  navigator.storage?.persist?.();
 });
}
