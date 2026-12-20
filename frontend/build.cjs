const fs=require("node:fs");
const {compile}=require("@vue/compiler-dom");
fs.mkdirSync("dist",{recursive:true});
const template=fs.readFileSync("Board.vue","utf8").trim();
const render=compile(template,{mode:"function",prefixIdentifiers:true,onError:e=>{throw e}}).code;
const logic=fs.readFileSync("main.js","utf8");
fs.writeFileSync("dist/app.js",fs.readFileSync("node_modules/vue/dist/vue.runtime.global.prod.js","utf8")+"\n;(()=>{const render=(()=>{"+render+"})();\n"+logic+"\n})();");
for(const file of ["index.html","board.css"])fs.copyFileSync(file,"dist/"+file);
