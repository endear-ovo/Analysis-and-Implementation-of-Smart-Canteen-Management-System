<template>
  <div class="order-page">
    <h2>订单中心</h2>
    <el-tabs v-model="activeTab" @tab-change="loadOrders">
      <el-tab-pane name="all"><template #label>全部 <el-badge :value="counts.all" :hidden="!counts.all"/></template></el-tab-pane>
      <el-tab-pane name="active"><template #label>未完成 <el-badge :value="counts.active" :hidden="!counts.active"/></template></el-tab-pane>
      <el-tab-pane name="unreviewed"><template #label>待评价 <el-badge :value="counts.unreviewed" :hidden="!counts.unreviewed"/></template></el-tab-pane>
      <el-tab-pane name="cancelled"><template #label>已取消 <el-badge :value="counts.cancelled" :hidden="!counts.cancelled"/></template></el-tab-pane>
    </el-tabs>

    <div v-if="orderList.length===0" class="empty-state"><el-empty description="暂无订单"/></div>

    <div class="order-cards" v-else>
      <div class="order-card" v-for="order in orderList" :key="order.id">
        <div class="card-top">
          <span class="order-no">{{ order.orderNo }}</span>
          <el-tag :type="statusType(order.status)" size="small">{{ statusLabel(order.status) }}</el-tag>
        </div>
        <div class="card-dishes">
          <span v-for="(item, idx) in (order.items||[]) " :key="idx">{{ item.dishName }}×{{ item.quantity }}<template v-if="idx < (order.items||[]).length-1">、</template></span>
        </div>
        <div class="card-info">
          <span>¥<b>{{ order.totalPrice }}</b></span>
          <span v-if="order.windowNo">取餐窗口：<b>{{ order.windowNo }}</b></span>
          <span v-if="order.pickupCode">取餐码：<b class="pickup-code">{{ order.pickupCode }}</b></span>
        </div>
        <div class="card-actions">
          <span class="card-time">{{ order.createTime }}</span>
          <div>
            <el-button v-if="order.status==='pending_payment'" size="small" type="danger" @click="handleCancel(order)">取消</el-button>
            <el-button v-if="order.status==='pending_payment'" size="small" type="primary" @click="handlePay(order)">去支付</el-button>
            <el-button v-if="order.status==='completed' && order.unreviewedItems?.length" size="small" type="warning" @click="showReview(order)">评价</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="评价菜品" width="480px">
      <div v-for="item in reviewItems" :key="item.id" class="review-dialog-item">
        <p><strong>{{ item.dishName }}</strong></p>
        <div class="review-row"><span>评分：</span><el-rate v-model="reviewsData[item.id]" /></div>
        <el-input v-model="reviewTexts[item.id]" placeholder="说说这道菜..." type="textarea" :rows="2" />
      </div>
      <template #footer><el-button @click="reviewVisible=false">取消</el-button><el-button type="primary" @click="submitReviews">提交评价</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOrderList, cancelOrder, payOrder, getOrderDetail, submitReview } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'
import useUserStore from '@/store/modules/user'
import { connectCanteenSocket } from '@/utils/canteen-websocket'

const activeTab = ref('all'), orderList = ref([])
const reviewVisible = ref(false), reviewItems = ref([]), currentOrderId = ref(null)
const reviewsData = reactive({}), reviewTexts = reactive({})
const counts = reactive({ all:0, active:0, unreviewed:0, cancelled:0 })

const statusMap = { pending_payment:'未支付', accepted:'待出餐', prepared:'待取餐', completed:'已完成', cancelled:'已取消' }
const statusLabel = s => statusMap[s] || s
const statusType = s => ({ pending_payment:'warning', accepted:'info', prepared:'', completed:'success', cancelled:'danger' }[s]||'info')

onMounted(() => {
  const userStore = useUserStore()
  if (userStore.roles.includes('customer')) connectCanteenSocket(userStore.id)
  loadOrders()
})

const loadOrders = async () => {
  try {
    const res = await getOrderList({})
    const all = res.rows || []
    // 加载每个订单的明细和评价状态
    for (const o of all) {
      try { const d = await getOrderDetail(o.id); o.items = d.data?.order?.items||[]; o.unreviewedItems = d.data?.unreviewedItems||[] } catch(e){}
    }
    // 统计
    counts.all = all.length
    counts.active = all.filter(o => ['pending_payment','accepted','prepared'].includes(o.status)).length
    counts.unreviewed = all.filter(o => o.status==='completed' && (o.unreviewedItems||[]).length>0).length
    counts.cancelled = all.filter(o => o.status==='cancelled').length
    // 按Tab筛选
    if (activeTab.value === 'all') orderList.value = all
    else if (activeTab.value === 'active') orderList.value = all.filter(o => ['pending_payment','accepted','prepared'].includes(o.status))
    else if (activeTab.value === 'unreviewed') orderList.value = all.filter(o => o.status==='completed' && (o.unreviewedItems||[]).length>0)
    else orderList.value = all.filter(o => o.status==='cancelled')
  } catch(e) {}
}

const handlePay = async (order) => {
  try { await ElMessageBox.confirm(`确认支付 ¥${order.totalPrice}？`,'支付',{confirmButtonText:'支付',type:'info'}); await payOrder(order.id); ElMessage.success('支付成功！'); loadOrders() } catch(e) {}
}
const handleCancel = async (order) => {
  try { await ElMessageBox.confirm('确定取消订单？','提示',{type:'warning'}); await cancelOrder(order.id); ElMessage.success('已取消'); loadOrders() } catch(e) {}
}
const showReview = (order) => {
  currentOrderId.value = order.id; reviewItems.value = order.unreviewedItems || []
  reviewItems.value.forEach(i => { reviewsData[i.id]=5; reviewTexts[i.id]='' })
  reviewVisible.value = true
}
const submitReviews = async () => {
  try {
    const data = reviewItems.value.map(i => ({ orderId:currentOrderId.value, orderItemId:i.id, dishId:i.dishId, rating:reviewsData[i.id], content:reviewTexts[i.id]||'' }))
    await submitReview(data); ElMessage.success('评价成功'); reviewVisible.value = false; loadOrders()
  } catch(e) {}
}
</script>

<style scoped>
.order-page { max-width: 900px; margin: 0 auto; padding: 20px; }
.empty-state { padding: 60px 0; }
.order-cards { display: flex; flex-direction: column; gap: 14px; }
.order-card { background: #fff; border-radius: 12px; padding: 16px 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.order-no { font-size: 13px; color: #909399; font-family: monospace; }
.card-dishes { font-size: 14px; color: #303133; margin-bottom: 10px; line-height: 1.5; }
.card-info { display: flex; gap: 20px; font-size: 13px; color: #606266; margin-bottom: 10px; }
.card-info b { font-size: 15px; }
.pickup-code { font-family: monospace; font-size: 16px !important; color: #f56c6c; background: #fef0f0; padding: 2px 8px; border-radius: 4px; letter-spacing: 2px; }
.card-actions { display: flex; justify-content: space-between; align-items: center; }
.card-time { font-size: 12px; color: #c0c4cc; }
.review-dialog-item { margin-bottom: 16px; }
.review-row { display: flex; align-items: center; gap: 8px; margin: 8px 0; }
</style>
