// Downloads everything once, then works with no internet.
self.addEventListener("install",e=>e.waitUntil((async()=>{
 const c=await caches.open(V);
 for(let i=0;i<FILES.length;i+=12)await c.addAll(FILES.slice(i,i+12).map(f=>new Request(f,{cache:"no-cache"})));
 await self.skipWaiting();
})()));
self.addEventListener("activate",e=>e.waitUntil((async()=>{
 for(const k of await caches.keys())if(k.startsWith("skogslogg-")&&k!==V&&k!=="skogslogg-photos")await caches.delete(k);
 await self.clients.claim();
})()));
self.addEventListener("fetch",e=>{
 const u=new URL(e.request.url);
 if(e.request.method!=="GET"||u.origin!==location.origin)return;
 e.respondWith((async()=>{
  if(u.pathname.startsWith("/_blob/"))return await caches.match(u.pathname,{cacheName:"skogslogg-photos"})||new Response("",{status:404});
  const c=await caches.open(V);
  if(e.request.mode==="navigate"){try{const r=await fetch(e.request,{signal:AbortSignal.timeout(3000)});if(r.ok)return r}catch(x){}return await c.match("./")}
  return await c.match(e.request,{ignoreSearch:true})||fetch(e.request);
 })());
});
