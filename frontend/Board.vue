<main>
<header><span>协作工作台</span><small>版本　{{ rev.slice(0,9) }}</small></header>
<section><p>交付清单</p><h1>上线准备 · 协作验收</h1><div class="meter"><i :style="{width:(items.length?done/items.length*100:0)+'%'}"></i></div>
<strong>{{ done }} / {{ items.length }} 项已完成</strong></section>
<nav><button v-for="tab in ['全部','待完成','已完成']" :key="tab" @click="filter=tab" :class="{active:filter===tab}">{{tab}}</button></nav><p id="remaining">剩余 {{ items.length - done }} 项 · 共 {{ items.length }} 项</p>
<p role="alert" v-if="notice">{{notice}}</p>
<article v-for="it in filtered" :key="it.id"><span class="tag">{{it.lane}}</span><span>{{it.title}}</span>
<button v-if="token" @click="toggle(it.id)">{{it.done?'重开':'完成'}}</button>
<b v-else :class="{ok:it.done}">{{it.done?'已完成':'待完成'}}</b></article>
<footer><button @click="reload">刷新任务</button><small>{{token?'管理模式':'只读访问'}}</small></footer>
</main>
