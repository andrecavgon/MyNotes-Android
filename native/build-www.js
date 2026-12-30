// Copies the web app into www/ for the Android build, without the service worker
const fs=require('fs'),path=require('path');
const root=path.join(__dirname,'..'),out=path.join(root,'www');
fs.rmSync(out,{recursive:true,force:true});fs.mkdirSync(out);
let html=fs.readFileSync(path.join(root,'index.html'),'utf8');
html=html.replace(/<script>if\('serviceWorker'[^\n]*<\/script>\n?/,'').replace(/<link rel="manifest"[^>]*>\n?/,'');
fs.writeFileSync(path.join(out,'index.html'),html);
for(const f of ['icon.svg'])fs.copyFileSync(path.join(root,f),path.join(out,f));
console.log('www ready',html.length);
