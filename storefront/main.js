import {createApp,h,ref,onMounted} from 'vue'
import './library.css'
createApp({setup(){
 const books=ref([]),query=ref(''),total=ref(0),version=ref(''),notice=ref('')
 async function refresh(){
   try {
     const r=await fetch('/api/library',{cache:'no-store'})
     if(!r.ok)throw Error()
     const j=await r.json()
     books.value=j.items;total.value=j.count;version.value=j.revision.slice(0,9);notice.value=''
   }catch{notice.value='请稍后刷新'}
 }
 onMounted(refresh)
 return ()=>h('main',[
   h('header',[h('b','阅览室 / 借阅馆'),h('small',version.value)]),
   h('section',[h('h1','本周书架'),h('span',books.value.length+' 种馆藏'),h('p','可借 '+total.value+' 册')]),
   h('input',{type:'search',placeholder:'搜索书名或分类',onInput:e=>query.value=e.target.value}),
   ...books.value.filter(x=>(x.title+x.shelf).includes(query.value)).map((x,i)=>h('article',[
      h('i',{},'0'+x.id),h('div',[h('b',x.title),h('small',x.shelf)]),h('strong',x.available+' 册')])),
   h('footer',[h('span',notice.value||'馆藏 · 只读查询'),h('button',{onClick:refresh},'刷新')])
 ])
}}).mount('#app')
