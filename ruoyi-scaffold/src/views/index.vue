<template>
  <div class="home-page">
    <!-- 闭店提示 -->
    <el-alert v-if="businessStatus === 'closed'" title="食堂已闭店，暂时无法下单" type="warning" show-icon :closable="false" class="closed-alert" />

    <!-- 智慧实况栏 -->
    <div class="status-bar" v-if="businessStatus === 'open'">
      <div class="status-item"><span class="dot green"></span> 营业中</div>
      <div class="status-item">🪟 窗口：<b>{{ windowLoad.available }}/{{ windowLoad.total }}</b> 可用</div>
      <div class="status-item">📋 排队：<b>{{ windowLoad.queue }}</b> 人</div>
    </div>

    <!-- 推荐轮播 -->
    <div class="recommend-section" v-if="hotDishes.length > 0">
      <div class="section-header"><h2>✨ 为您推荐</h2><span class="subtitle">基于口味偏好智能推荐 &nbsp;← 滑动查看更多 →</span></div>
      <el-carousel :interval="4000" type="card" height="220px" indicator-position="none">
        <el-carousel-item v-for="dish in hotDishes.slice(0,8)" :key="dish.id">
          <div class="carousel-dish" @click="$router.push(`/dish/${dish.id}`)">
            <div class="carousel-img" :style="{background: colorList[dish.id % colorList.length]}">
              <span class="img-char">{{ dish.name?.charAt(0) }}</span>
              <span class="img-badge hot" v-if="dish.dishLabel==='hot'">🔥热销</span>
              <span class="img-badge new" v-if="dish.dishLabel==='new'">✨新品</span>
            </div>
            <div class="carousel-body">
              <h4>{{ dish.name }}</h4>
              <el-rate v-model="dish.avgRating" disabled text-color="#f56c6c" style="height:16px" size="small"/>
              <span class="carousel-price">¥{{ dish.price }}</span>
              <span class="carousel-sales">已售{{ dish.sales }}</span>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 分类 + 搜索 -->
    <div class="filter-section">
      <div class="category-pills">
        <span class="pill" :class="{active: selectedCategory === null}" @click="selectedCategory=null;loadDishes()">全部</span>
        <span class="pill" v-for="c in categories" :key="c.id"
              :class="{active: selectedCategory === c.id}" @click="selectedCategory=c.id;loadDishes()">{{ c.name }}</span>
      </div>
      <el-input v-model="searchName" placeholder="搜索菜品..." clearable class="search-box" @change="loadDishes" />
    </div>

    <!-- 菜品网格 -->
    <div class="dish-grid">
      <div class="dish-cell" v-for="dish in dishList" :key="dish.id"
           @click="$router.push(`/dish/${dish.id}`)">
        <div class="cell-img">
          <div class="placeholder-img" :style="{background: colorList[dish.id % colorList.length]}">
            <span>{{ dish.name.charAt(0) }}</span>
          </div>
          <span class="label-tag hot" v-if="dish.dishLabel==='hot'">🔥 热销</span>
          <span class="label-tag new" v-if="dish.dishLabel==='new'">✨ 新品</span>
          <div class="img-flavor" v-if="dish.flavor">
            <span v-for="t in dish.flavor.split(',').slice(0,2)" :key="t">{{ flavorIcon(t) }} {{ t }}</span>
          </div>
        </div>
        <div class="cell-info">
          <div class="cell-title-row">
            <h4>{{ dish.name }}</h4>
            <span class="cell-category" v-if="getCategoryName(dish.categoryId)">{{ getCategoryName(dish.categoryId) }}</span>
          </div>
          <div class="dietary-row" v-if="dish.dietaryTags">
            <span class="dietary-tag" v-for="t in dish.dietaryTags.split(',')" :key="t">{{ t }}</span>
          </div>
          <div class="cell-meta">
            <el-rate v-model="dish.avgRating" disabled text-color="#f56c6c" style="height:16px"/>
            <span class="meta-score">{{ dish.avgRating?.toFixed(1) || '-' }}</span>
            <span class="meta-divider">|</span>
            <span class="meta-sales">月售{{ dish.sales }}</span>
          </div>
          <div class="cell-bottom">
            <span class="cell-price"><b>¥</b>{{ dish.price }}</span>
            <div class="cell-actions">
              <el-button size="small" text @click.stop="quickAdd(dish)">+</el-button>
              <el-button size="small" text @click.stop="quickFav(dish)">{{ favSet.has(dish.id) ? '❤' : '♡' }}</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="dishList.length===0" description="暂无菜品"/>
    <pagination v-if="total>0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="loadDishes"/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDishList, getHotDishes, getCategoryList, getBusinessStatus, getWindowEfficiency, addFavorite, removeFavorite } from '@/api/canteen'
import { ElMessage } from 'element-plus'
import useUserStore from '@/store/modules/user'
import { connectCanteenSocket } from '@/utils/canteen-websocket'

const colorList = ['#FF6B6B','#4ECDC4','#45B7D1','#96CEB4','#FFEAA7','#DDA0DD','#98D8C8','#F7DC6F','#BB8FCE','#85C1E9']
const categoryMap = ref({})
const favSet = ref(new Set())

const getCategoryName = (id) => categoryMap.value[id] || ''

const queryParams = ref({ pageNum: 1, pageSize: 12 })
const dishList = ref([]), hotDishes = ref([]), categories = ref([])
const selectedCategory = ref(null), searchName = ref(''), total = ref(0), businessStatus = ref('open')
const windowLoad = ref({ available: 5, total: 5, queue: 0 })

onMounted(async () => {
  // WebSocket实时通知
  const userStore = useUserStore()
  if (userStore.roles.includes('customer')) {
    connectCanteenSocket(userStore.id)
    // 测试通知（确认后可删除）
    import('@/store/modules/canteenNotice').then(m => {
      m.addCanteenNotice({ title: '系统通知', content: '欢迎使用智慧食堂！实时通知已连接。', type: 'system' })
    })
  }
  try { businessStatus.value = (await getBusinessStatus()).data } catch (e) {}
  try { const res = await getCategoryList(); categories.value = res.data || res.rows || []; categories.value.forEach(c => { categoryMap.value[c.id] = c.name }) } catch (e) {}
  try { hotDishes.value = (await getHotDishes(8)).data } catch (e) {}
  try { const res = await getWindowEfficiency(); windowLoad.value = { available: res.data.filter(w=>w.status==='1').length, total: res.data.length, queue: res.data.reduce((s,w)=>s+w.currentLoad,0) } } catch(e) {}
  loadDishes()
})

const loadDishes = async () => {
  try {
    const res = await getDishList({ ...queryParams.value, categoryId: selectedCategory.value, name: searchName.value, status: '1' })
    dishList.value = res.rows; total.value = res.total
  } catch (e) {}
}

const flavorIcon = (t) => ({'辣':'🌶️','甜':'🍬','酸':'🍋','咸':'🧂','清淡':'🌿'}[t] || t)

const quickAdd = (dish) => {
  let cart = JSON.parse(localStorage.getItem('canteenCart') || '[]')
  const exist = cart.find(i => i.dishId === dish.id)
  if (exist) exist.quantity++; else cart.push({ dishId: dish.id, dishName: dish.name, dishPrice: dish.price, quantity: 1, image: '' })
  localStorage.setItem('canteenCart', JSON.stringify(cart))
  ElMessage.success(`已加入：${dish.name}`)
}

const quickFav = async (dish) => {
  try {
    if (favSet.value.has(dish.id)) { await removeFavorite(dish.id); favSet.value.delete(dish.id); ElMessage.success('已取消收藏') }
    else { await addFavorite(dish.id); favSet.value.add(dish.id); ElMessage.success('已收藏') }
  } catch (e) {}
}
</script>

<style scoped>
.home-page { padding: 20px; }
.closed-alert { margin-bottom: 16px; }
.status-bar { display: flex; gap: 24px; padding: 12px 20px; background: linear-gradient(135deg,#e6f7ff,#f0f5ff); border-radius: 10px; margin-bottom: 20px; font-size: 14px; color: #303133; }
.status-item { display: flex; align-items: center; gap: 6px; }
.dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
.dot.green { background: #67c23a; }
.recommend-section { margin: 20px 0 28px; }
.section-header { display: flex; align-items: baseline; gap: 12px; margin-bottom: 16px; }
.section-header h2 { margin: 0; font-size: 22px; color: #303133; }
.section-header .subtitle { color: #909399; font-size: 13px; }
.carousel-dish { cursor: pointer; border-radius: 12px; overflow: hidden; background: #fff; box-shadow: 0 2px 12px rgba(0,0,0,0.08); height: 100%; }
.carousel-img { height: 140px; position: relative; display: flex; align-items: center; justify-content: center; }
.carousel-img .img-char { color: #fff; font-size: 48px; font-weight: bold; text-shadow: 0 2px 6px rgba(0,0,0,0.2); }
.img-badge { position: absolute; top: 8px; right: 8px; font-size: 11px; padding: 2px 8px; border-radius: 4px; color: #fff; }
.img-badge.hot { background: #f56c6c; }
.img-badge.new { background: #67c23a; }
.carousel-body { padding: 10px 14px; text-align: center; }
.carousel-body h4 { margin: 0 0 4px; font-size: 14px; }
.carousel-price { color: #f56c6c; font-size: 16px; font-weight: 700; margin: 0 6px; }
.carousel-sales { color: #999; font-size: 11px; }
.filter-section { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; flex-wrap: wrap; }
.category-pills { display: flex; gap: 8px; flex-wrap: wrap; }
.pill { padding: 6px 16px; border-radius: 20px; background: #f0f2f5; color: #606266; cursor: pointer; font-size: 13px; transition: all .2s; user-select: none; }
.pill:hover { background: #e6e8eb; }
.pill.active { background: #409EFF; color: #fff; }
.search-box { width: 220px; }
.placeholder-img { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; }
.placeholder-img span { color: #fff; font-size: 36px; font-weight: bold; text-shadow: 0 2px 4px rgba(0,0,0,0.2); }
.dish-grid { display: grid; grid-template-columns: repeat(4,1fr); gap: 16px; }
.dish-cell { background: #fff; border-radius: 12px; overflow: hidden; cursor: pointer; box-shadow: 0 2px 8px rgba(0,0,0,0.05); transition: all .2s; }
.dish-cell:hover { transform: translateY(-3px); box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
.cell-img { position: relative; height: 150px; }
.cell-img .img-flavor { position: absolute; bottom: 0; left: 0; right: 0; padding: 6px 10px; background: linear-gradient(transparent, rgba(0,0,0,0.5)); color: #fff; font-size: 11px; display: flex; gap: 6px; }
.label-tag { position: absolute; top: 8px; right: 8px; font-size: 11px; padding: 2px 8px; border-radius: 4px; color: #fff; z-index: 2; }
.label-tag.hot { background: #f56c6c; }
.label-tag.new { background: #67c23a; }
.cell-info { padding: 12px; }
.cell-title-row { display: flex; align-items: center; gap: 6px; margin-bottom: 4px; }
.cell-title-row h4 { margin: 0; font-size: 14px; color: #303133; }
.cell-category { font-size: 10px; color: #909399; background: #f0f2f5; padding: 1px 6px; border-radius: 3px; white-space: nowrap; }
.cell-actions { display: flex; gap: 2px; }
.cell-actions .el-button { font-size: 18px; padding: 2px 6px; }
.dietary-row { display: flex; gap: 4px; flex-wrap: wrap; margin-bottom: 6px; }
.dietary-tag { font-size: 10px; padding: 1px 6px; border-radius: 3px; background: #e8f5e9; color: #2e7d32; line-height: 16px; }
.cell-meta { display: flex; align-items: center; gap: 4px; font-size: 12px; color: #999; margin-bottom: 10px; }
.cell-meta .meta-score { color: #f56c6c; }
.cell-bottom { display: flex; justify-content: space-between; align-items: center; }
.cell-price { font-size: 18px; font-weight: 700; color: #f56c6c; }
.cell-price b { font-size: 12px; margin-right: 1px; }
@media (max-width: 900px) { .recommend-carousel, .dish-grid { grid-template-columns: repeat(2,1fr); } }
</style>
