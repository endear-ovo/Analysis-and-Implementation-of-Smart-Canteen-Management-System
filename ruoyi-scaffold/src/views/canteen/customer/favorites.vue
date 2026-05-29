<template>
  <div class="favorites-page"><h2>我的收藏</h2>
    <div class="dish-grid">
      <div class="fav-card" v-for="f in favorites" :key="f.id">
        <div class="fav-img" :style="{background: colorList[f.dishId % colorList.length]}" @click="$router.push(`/dish/${f.dishId}`)">
          <span class="img-letter">{{ (f.dishName||'?').charAt(0) }}</span>
        </div>
        <div class="fav-info">
          <h4 @click="$router.push(`/dish/${f.dishId}`)">{{ f.dishName }}</h4>
          <div class="fav-row">
            <span class="price">¥{{ f.dishPrice }}</span>
            <el-rate v-model="f.dishRating" disabled style="height:20px"/>
          </div>
          <el-button type="danger" size="small" @click="handleRemove(f)" style="margin-top:8px;width:100%">取消收藏</el-button>
        </div>
      </div>
    </div>
    <el-empty v-if="favorites.length===0" description="暂无收藏"/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getFavoriteList, removeFavorite } from '@/api/canteen'
import { ElMessage } from 'element-plus'

const colorList = ['#FF6B6B','#4ECDC4','#45B7D1','#96CEB4','#FFEAA7','#DDA0DD','#98D8C8','#F7DC6F','#BB8FCE','#85C1E9']
const favorites = ref([])

onMounted(async () => {
  try { favorites.value = (await getFavoriteList()).rows } catch (e) {}
})

const handleRemove = async (f) => {
  if (!f.dishId) { ElMessage.error('数据异常'); return }
  await removeFavorite(f.dishId)
  favorites.value = favorites.value.filter(i => i.id !== f.id)
  ElMessage.success('已取消收藏')
}
</script>

<style scoped>
.favorites-page { padding: 20px; max-width: 1200px; margin: 0 auto; }
.dish-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.fav-card { background: #fff; border-radius: 12px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.fav-img { height: 140px; display: flex; align-items: center; justify-content: center; cursor: pointer; }
.fav-img .img-letter { color: #fff; font-size: 48px; font-weight: bold; text-shadow: 0 2px 4px rgba(0,0,0,0.2); }
.fav-info { padding: 12px; }
.fav-info h4 { margin: 0 0 6px; cursor: pointer; }
.fav-info h4:hover { color: #409EFF; }
.fav-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.price { color: #f56c6c; font-size: 16px; font-weight: bold; }
</style>
