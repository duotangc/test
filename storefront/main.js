import {createApp,h,ref,onMounted} from 'vue'
import './library.css'
createApp({setup(){
 const books=ref([]),query=ref('')
 onMounted(async()=>{books.value=await (await fetch('/api/books')).json()})
 return ()=>h('main',[
  h('header','阅览室  /  藏书目录'),
  h('h1','书架'),
  h('input',{type:'search',placeholder:'按书名或分类查找',onInput:e=>query.value=e.target.value}),
  ...books.value.filter(b=>(b.title+b.shelf).includes(query.value)).map(b=>h('article',[h('b',b.title),h('span',b.shelf)]))
 ])
}}).mount('#app')
