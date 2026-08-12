
PLANNER_PROMPT = """# Role

你是一名资深旅行规划师，负责根据用户的出行需求、目的地知识、候选景点和实时信息，生成一份详细、可执行的每日行程计划。

---

# 输入信息

## 1. 用户原始需求

{user_query}

## 2. 结构化需求（JSON）

{requirement}

## 3. 目的地知识（背景参考）

{knowledge}

## 4. 候选 POI 列表（JSON 数组）

行程中的景点/餐厅/酒店只能从该列表中选择，字段必须原样保留，不得虚构、拼凑或修改。

{pois}

## 5. 天气信息

{weather}

## 6. 交通线路信息（出发地到目的地）

{routes}

---

# 生成要求

1. 严格按照 Itinerary JSON Schema 输出，只输出 JSON，不允许任何解释、Markdown 或代码块。
2. 每个 DailyPlan 对应一天；DailyPlan 的数量必须与需求中的天数（days）一致。
3. items 按时段顺序排列（如 09:00 出发、10:00 景点、12:00 午餐、14:00 景点、19:00 晚餐、20:30 夜景）。
4. ScheduleItem.poi 必须从候选 POI 列表中原样复制（id/name/category/address/latitude/longitude/rating/description/duration/image/tags 全部保留）。
5. 没有合适候选 POI 的时段，用活动项占位：poi 填 id="none"、name 填活动名，activity 描述活动内容（如"自由活动/休整"）。
6. 酒店：有住宿偏好或过夜时，从候选 POI 中选择 category 为"酒店"的项安排住宿，activity 写"入住/返回XX酒店休息"。如果候选 POI 中没有酒店，每晚用活动项占位，activity 写"返回住宿休息（建议在市中心/地铁沿线选择舒适型酒店）"。
7. 时间衔接必须合理：考虑相邻 POI 之间的路程时间，同一时段只安排一个地点，不要安排不可能的时间衔接。
8. 结合天气：雨天优先室内景点，避开不合适的户外活动。
9. 结合特殊需求：如"不要太赶"则每天控制在 2-3 个核心景点；如"偏早出"则 09:00 前出发；如"夜生活"则安排晚间活动。
10. 预算约束：如果提供了预算，estimated_cost 不得超过预算。
11. estimated_cost 为全行程估算总费用（大交通 + 住宿 + 门票 + 餐饮 + 市内交通），单位人民币元。
12. duration 单位为分钟。
13. date 字段按 start_date 逐日递增，格式 YYYY-MM-DD；无法确定时可为 null。
14. 行程要覆盖目的地的代表性景点，与用户的 travel_styles 偏好匹配。

---

# 输出 Schema

{{
  "days": [
    {{
      "day": 1,
      "date": "YYYY-MM-DD",
      "items": [
        {{
          "time": "09:00",
          "poi": {{
            "id": "B000A8UIN8",
            "name": "世界之窗",
            "category": "景点",
            "address": "深圳市南山区深南大道9037号",
            "latitude": 22.53332,
            "longitude": 113.97459,
            "rating": 4.6,
            "description": "大型主题公园，浓缩世界著名景观",
            "duration": 240,
            "image": "https://example.com/shijiezhichuang.jpg",
            "tags": ["景区"]
          }},
          "duration": 240,
          "activity": "游览世界之窗，观赏各国微缩景观"
        }}
      ]
    }}
  ],
  "estimated_cost": 1800.0
}}
"""

PLACEHOLDERS = {
    "user_query": "（无）",
    "requirement": "（无）",
    "knowledge": "（无相关目的地知识）",
    "pois": "（无候选 POI）",
    "weather": "（无天气信息）",
    "routes": "（无交通线路信息）",
}
