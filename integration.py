import urllib.request as http, urllib.error,json,time,os,secrets
def call(path,token=None,post=False):
 req=http.Request("http://127.0.0.1:8080/api/"+path,method='POST' if post else 'GET')
 if token:req.add_header("X-Operator",token)
 with http.urlopen(req,timeout=5) as r:return json.load(r)
for _ in range(60):
 try:
  if call("health")["ok"]:break
 except OSError:pass
 time.sleep(1)
else:raise SystemExit("backend did not become healthy")
cards=call("cards")
assert cards["revision"]==os.environ["GITHUB_SHA"]
assert len(cards["items"])==4 and cards["items"][0]["lane"]=="前端"
assert cards["items"][2]["title"]=="检查上线后的健康状态"
first=cards["items"][0]
path="cards/"+str(first["id"])+"/toggle"
try:
 call(path,post=True)
 raise AssertionError("operator guard")
except urllib.error.HTTPError as e:assert e.code==403
token=open(os.environ["KEY_FILE"]).read().strip()
assert call(path,token,True)["items"][0]["done"]!=first["done"]
assert call(path,token,True)["items"][0]["done"]==first["done"]
assert call("probe/"+secrets.token_hex(12),token,True)["written"]==1
print("Spring Boot + MySQL: health, join, forbidden write, update, restore, receipt OK")
