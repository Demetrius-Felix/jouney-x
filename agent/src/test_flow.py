import json

from graph.graph import travel_graph

USER_QUERY = (
    "我想去深圳旅行，从佛山出发。玩2天。独自出行，"
    "关注城市景观，自然风光，最好住舒适型酒店，节奏宽松一些，偏早出。"
    "请帮我设计出行的详细行程。"
)

result = travel_graph.invoke({"user_query": USER_QUERY, "iteration": 0})

with open("result.json", "w", encoding="utf-8") as f:
    f.write(json.dumps(result, ensure_ascii=False, indent=2, default=str))

review = result.get("review")
print("iteration:", result.get("iteration"))
print("review passed:", review.passed if review else None, "score:", review.score if review else None)
print("optimization changes:", (result.get("optimization") or {}).changes if result.get("optimization") else None)
resp = result.get("response")
if resp:
    print("title:", resp.title)
    print("summary:", resp.summary)
    print("tips:", resp.tips)
    print("days:", len(resp.itinerary.days), "cost:", resp.itinerary.estimated_cost)
    for d in resp.itinerary.days:
        print(f"  day{d.day}: {[(i.time, i.poi.name) for i in d.items]}")
print("saved to result.json")
