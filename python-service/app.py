"""
智慧食堂 - 算法微服务
协同过滤推荐 + 销售预测
"""
from flask import Flask, request, jsonify
from flask_cors import CORS
from collections import defaultdict
import math
import json
import os

app = Flask(__name__)
CORS(app)

DATA_FILE = os.path.join(os.path.dirname(__file__), "data.json")

# ===================== 协同过滤推荐 =====================

def load_data():
    """加载训练数据：订单、用户口味、菜品信息"""
    if os.path.exists(DATA_FILE):
        with open(DATA_FILE, "r", encoding="utf-8") as f:
            return json.load(f)
    return {"orders": [], "tastes": {}, "dishes": []}


def build_user_dish_matrix(orders):
    """构建用户-菜品评分矩阵"""
    matrix = defaultdict(dict)
    for order in orders:
        uid = order.get("user_id")
        for item in order.get("items", []):
            did = item.get("dish_id")
            matrix[uid][did] = matrix[uid].get(did, 0) + 1
    return matrix


def cosine_similarity(u1, u2, matrix):
    """计算两个用户的余弦相似度"""
    dishes1, dishes2 = matrix[u1], matrix[u2]
    common = set(dishes1.keys()) & set(dishes2.keys())
    if not common:
        return 0.0
    dot = sum(dishes1[d] * dishes2[d] for d in common)
    norm1 = math.sqrt(sum(v ** 2 for v in dishes1.values()))
    norm2 = math.sqrt(sum(v ** 2 for v in dishes2.values()))
    if norm1 == 0 or norm2 == 0:
        return 0.0
    return dot / (norm1 * norm2)


def collaborative_filter(user_id, matrix, top_n=8):
    """协同过滤推荐"""
    if user_id not in matrix or len(matrix) < 2:
        return None  # 冷启动

    # 计算与所有其他用户的相似度
    similarities = []
    for other_id in matrix:
        if other_id != user_id:
            sim = cosine_similarity(user_id, other_id, matrix)
            if sim > 0:
                similarities.append((other_id, sim))

    similarities.sort(key=lambda x: x[1], reverse=True)
    if not similarities:
        return None

    # 取最相似的 top_k 个用户
    top_k = similarities[:5]
    user_dishes = set(matrix[user_id].keys())

    # 推荐相似用户喜欢但当前用户没点过的菜品
    scores = defaultdict(float)
    sim_sum = defaultdict(float)
    for other_id, sim in top_k:
        for dish_id, count in matrix[other_id].items():
            if dish_id not in user_dishes:
                scores[dish_id] += sim * count
                sim_sum[dish_id] += sim

    # 加权平均
    for dish_id in scores:
        scores[dish_id] = scores[dish_id] / sim_sum[dish_id] if sim_sum[dish_id] > 0 else 0

    ranked = sorted(scores.items(), key=lambda x: x[1], reverse=True)
    return [{"dish_id": d, "score": round(s, 3)} for d, s in ranked[:top_n]]


@app.route("/api/recommend", methods=["POST"])
def recommend():
    """推荐接口"""
    data = request.get_json() or {}
    user_id = data.get("user_id")
    dishes = data.get("dishes", [])  # 菜品列表 [{id, name, sales}]
    recent_orders = data.get("orders", [])

    if not user_id:
        return jsonify({"code": 400, "msg": "缺少user_id"}), 400

    # 冷启动：返回热门菜品
    dishes_sorted = sorted(dishes, key=lambda d: d.get("sales", 0), reverse=True)
    hot_ids = [d["id"] for d in dishes_sorted[:8]]

    if not recent_orders:
        return jsonify({"code": 200, "data": hot_ids, "type": "hot"})

    # 协同过滤
    matrix = build_user_dish_matrix(recent_orders)
    result = collaborative_filter(user_id, matrix)

    if result is None:
        return jsonify({"code": 200, "data": hot_ids, "type": "hot"})

    cf_ids = [r["dish_id"] for r in result]
    return jsonify({"code": 200, "data": cf_ids, "type": "collaborative", "scores": result})


# ===================== 销售预测（移动平均法）=====================

@app.route("/api/predict", methods=["POST"])
def predict_sales():
    """销售预测接口"""
    data = request.get_json() or {}
    history = data.get("history", [])  # [{date, sales}] 历史销售数据
    days = data.get("days", 3)

    if not history:
        return jsonify({"code": 400, "msg": "缺少历史数据"}), 400

    # 取最近 N 天的平均值
    window = min(7, len(history))
    recent = history[-window:]
    avg = sum(d["sales"] for d in recent) / len(recent)

    predictions = []
    for i in range(1, days + 1):
        predictions.append({
            "day": i,
            "predicted_sales": round(avg, 2)
        })

    return jsonify({
        "code": 200,
        "data": {
            "window_size": window,
            "average": round(avg, 2),
            "predictions": predictions
        }
    })


# ===================== 健康检查 =====================

@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok"})


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
