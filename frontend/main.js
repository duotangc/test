Vue.createApp({
 render,
 data(){return {rev:"",items:[],filter:"全部",notice:"",token:sessionStorage.getItem("board-operator")||""}},
 computed:{
  done(){return this.items.filter(c=>c.done).length},
  filtered(){return this.items.filter(c=>this.filter==="全部"||Boolean(c.done)===(this.filter==="已完成"))}
 },
 methods:{
  async reload(){try{const r=await fetch("/api/cards",{cache:"no-store"});if(!r.ok)throw Error();const data=await r.json();this.items=data.items;this.rev=data.revision;this.notice=""}catch{this.notice="暂时无法获取任务，请稍后刷新。"}},
  async toggle(id){const r=await fetch("/api/cards/"+id+"/toggle",{method:"POST",headers:{"X-Operator":this.token}});if(r.ok)await this.reload();else this.notice="操作未通过，请确认权限。"}
 },
 mounted(){this.reload()}
}).mount("#app");
