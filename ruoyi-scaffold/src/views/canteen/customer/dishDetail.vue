<template>
  <div class="dish-detail" v-if="dish">
    <el-page-header @back="$router.back()" title="返回" class="page-back" />

    <div class="detail-container">
      <!-- 左侧图片 -->
      <div class="detail-img">
        <div class="placeholder-big" :style="{background: colorList[(dish.id||0) % colorList.length]}">
          <span>{{ dish.name?.charAt(0) }}</span>
        </div>
      </div>

      <!-- 右侧信息 -->
      <div class="detail-body">
        <h1>{{ dish.name }}</h1>
        <div class="rating-row">
          <el-rate v-model="dish.avgRating" disabled text-color="#f56c6c" />
          <span class="score">{{ dish.avgRating?.toFixed(1) || '-' }}</span>
          <span class="divider">|</span>
          <span>已售 <b>{{ dish.sales }}</b> 份</span>
          <span class="divider">|</span>
          <span><b>{{ dish.reviewCount }}</b> 条评价</span>
        </div>

        <div class="price-row">
          <span class="price-box"><span class="symbol">¥</span>{{ dish.price }}</span>
          <el-button :type="isFavorite ? 'danger' : 'default'" @click="toggleFavorite" round>
            {{ isFavorite ? '❤ 已收藏' : '♡ 收藏' }}
          </el-button>
        </div>

        <div class="info-rows">
          <div class="info-row" v-if="dish.flavor">
            <span class="label">口味</span>
            <span class="value"><el-tag v-for="t in dish.flavor.split(',')" :key="t" size="small" effect="plain">{{ t }}</el-tag></span>
          </div>
          <div class="info-row" v-if="dish.dietaryTags">
            <span class="label">饮食</span>
            <span class="value">
              <span class="dietary-badge" v-for="t in dish.dietaryTags.split(',')" :key="t" :style="{background:dietColor(t)}">{{ dietIcon(t) }} {{ t }}</span>
            </span>
          </div>
          <div class="info-row" v-if="dish.dishLabel==='hot' || dish.dishLabel==='new'">
            <span class="label">标签</span>
            <span class="value"><el-tag :type="dish.dishLabel==='hot'?'danger':'success'" size="small">{{ dish.dishLabel==='hot'?'🔥 热销':'✨ 新品' }}</el-tag></span>
          </div>
          <div class="info-row" v-if="dish.ingredients">
            <span class="label">材料</span>
            <span class="value">{{ dish.ingredients }}</span>
          </div>
          <div class="info-row" v-if="dish.description">
            <span class="label">描述</span>
            <span class="value desc-text">{{ dish.description }}</span>
          </div>
          <div class="info-row" v-if="materials.length > 0">
            <span class="label">食材用料</span>
            <span class="value">
              <span v-for="m in materials" :key="m.id" class="material-tag">{{ m.materialName }} {{ m.quantity }}{{ m.materialUnit }}</span>
            </span>
          </div>
        </div>

        <!-- 下单区 -->
        <div class="order-area" v-if="businessStatus!=='closed'">
          <el-input-number v-model="quantity" :min="1" :max="99" size="large" />
          <el-button type="primary" size="large" @click="addToCart" style="margin-left:12px;width:160px">加入购物车</el-button>
          <el-button :type="isFavorite?'danger':''" size="large" @click="toggleFavorite">
            {{ isFavorite ? '❤ 已收藏' : '♡ 收藏' }}
          </el-button>
        </div>
        <el-alert v-else title="食堂已闭店" type="warning" show-icon :closable="false" />
      </div>
    </div>

    <!-- 评价区 -->
    <div class="reviews-section">
      <h3>用户评价 <span class="rev-count">({{ reviews.length }})</span></h3>
      <div class="review-list" v-if="reviews.length>0">
        <div class="review-item" v-for="r in reviews" :key="r.id">
          <div class="rev-header">
            <span class="rev-user">{{ r.userName || '匿名用户' }}</span>
            <el-rate v-model="r.rating" disabled style="height:16px" />
            <span class="rev-time">{{ r.createTime }}</span>
          </div>
          <p class="rev-content" v-if="r.content">{{ r.content }}</p>
        </div>
      </div>
      <el-empty v-else description="暂无评价，来当第一个评价的人吧~" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getDishDetail, addFavorite, removeFavorite, getBusinessStatus } from '@/api/canteen'
import { ElMessage } from 'element-plus'

const route = useRoute()
const colorList = ['#FF6B6B','#4ECDC4','#45B7D1','#96CEB4','#FFEAA7','#DDA0DD','#98D8C8','#F7DC6F','#BB8FCE','#85C1E9']
const dish = ref(null), reviews = ref([]), materials = ref([])
const quantity = ref(1), isFavorite = ref(false), businessStatus = ref('open')

onMounted(async () => {
  const id = route.params.id
  try {
    const res = await getDishDetail(id)
    dish.value = res.data.dish
    reviews.value = res.data.reviews || []
    materials.value = res.data.materials || []
    isFavorite.value = res.data.isFavorite
  } catch (e) {}
  try { businessStatus.value = (await getBusinessStatus()).data } catch(e) {}
})

const addToCart = () => {
  let cart = JSON.parse(localStorage.getItem('canteenCart') || '[]')
  const exist = cart.find(i => i.dishId === dish.value.id)
  exist ? exist.quantity += quantity.value : cart.push({ dishId: dish.value.id, dishName: dish.value.name, dishPrice: dish.value.price, quantity: quantity.value, image: '' })
  localStorage.setItem('canteenCart', JSON.stringify(cart))
  ElMessage.success(`已加入购物车 ×${quantity.value}`)
}

const dietIcon = (t) => ({'素食':'🥬','低卡':'💚','高蛋白':'💪','无糖':'🚫'}[t] || '🏷️')
const dietColor = (t) => ({'素食':'#e8f5e9','低卡':'#e0f2f1','高蛋白':'#e3f2fd','无糖':'#fce4ec'}[t] || '#f0f0f0')

const toggleFavorite = async () => {
  try {
    isFavorite.value ? await removeFavorite(dish.value.id) : await addFavorite(dish.value.id)
    isFavorite.value = !isFavorite.value
    ElMessage.success(isFavorite.value ? '已收藏' : '已取消收藏')
  } catch (e) {}
}
</script>

<style scoped>
.dish-detail { max-width: 1000px; margin: 0 auto; padding: 20px; }
.page-back { margin-bottom: 20px; }
.detail-container { display: flex; gap: 40px; margin-bottom: 40px; }
.placeholder-big { width: 380px; height: 300px; border-radius: 16px; display: flex; align-items: center; justify-content: center; }
.placeholder-big span { color: #fff; font-size: 72px; font-weight: bold; text-shadow: 0 3px 6px rgba(0,0,0,0.2); }
.detail-body { flex: 1; }
.detail-body h1 { margin: 0 0 12px; font-size: 26px; }
.rating-row { display: flex; align-items: center; gap: 6px; color: #666; font-size: 14px; margin-bottom: 16px; }
.rating-row .score { color: #f56c6c; font-weight: 600; }
.rating-row .divider { color: #ddd; margin: 0 4px; }
.price-row { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.price-box { font-size: 32px; font-weight: 700; color: #f56c6c; }
.price-box .symbol { font-size: 18px; margin-right: 2px; }
.info-rows { margin-bottom: 24px; }
.info-row { display: flex; margin-bottom: 10px; font-size: 14px; }
.info-row .label { width: 65px; color: #909399; flex-shrink: 0; }
.info-row .value { color: #303133; display: flex; gap: 6px; flex-wrap: wrap; }
.desc-text { color: #606266; line-height: 1.6; }
.material-tag { display: inline-block; padding: 2px 10px; background: #f0f2f5; border-radius: 4px; font-size: 12px; color: #606266; margin-right: 6px; margin-bottom: 4px; }
.order-area { display: flex; align-items: center; padding: 20px; background: #fafafa; border-radius: 12px; margin-top: 20px; }
.reviews-section { padding-top: 30px; border-top: 1px solid #eee; }
.reviews-section h3 { margin-bottom: 16px; }
.rev-count { color: #909399; font-size: 14px; font-weight: normal; }
.review-item { padding: 14px 0; border-bottom: 1px solid #f0f0f0; }
.rev-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.rev-user { font-weight: 600; color: #303133; }
.rev-time { color: #c0c4cc; font-size: 12px; margin-left: auto; }
.rev-content { color: #606266; font-size: 14px; line-height: 1.6; margin: 0; }
.dietary-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 12px; margin-right: 6px; color: #333; }
</style>
