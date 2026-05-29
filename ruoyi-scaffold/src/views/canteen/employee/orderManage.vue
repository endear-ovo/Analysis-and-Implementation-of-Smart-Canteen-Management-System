<template>
  <div class="employee-page">
    <h2>订单管理</h2>
    <!-- 效率统计 -->
    <div class="stats-row">
      <div class="stat-card pending"><div class="num">{{ stats.pendingCount }}</div><div class="label">待出餐</div></div>
      <div class="stat-card prepared"><div class="num">{{ stats.preparedCount }}</div><div class="label">待取餐</div></div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="待出餐" name="pending" />
      <el-tab-pane label="待取餐" name="prepared" />
      <el-tab-pane label="全部订单" name="all" />
      <el-tab-pane label="手机号查询" name="search" />
    </el-tabs>

    <div v-if="activeTab==='search'" class="search-bar">
      <el-input v-model="searchPhone" placeholder="输入顾客手机号" style="width:220px" @keyup.enter="searchByPhone"/>
      <el-button type="primary" @click="searchByPhone">查询</el-button>
    </div>

    <div class="order-cards" v-if="orderList.length > 0">
      <div class="order-card" v-for="order in orderList" :key="order.id">
        <div class="card-header">
          <span class="order-no"># {{ order.orderNo }}</span>
          <el-tag :type="statusType(order.status)" size="small">{{ statusLabel(order.status) }}</el-tag>
        </div>
        <div class="card-body">
          <div class="dish-list">
            <div class="dish-item" v-for="(it, idx) in (order.items||[])" :key="idx">
              <span class="dish-name">{{ it.dishName }}</span>
              <span class="dish-qty">×{{ it.quantity }}</span>
              <span class="dish-price">¥{{ (it.dishPrice * it.quantity).toFixed(2) }}</span>
            </div>
          </div>
          <div class="card-info">
            <div class="info-item"><span class="lbl">💰</span>总价：¥{{ order.totalPrice }}</div>
            <div class="info-item"><span class="lbl">🕐</span>{{ order.createTime }}</div>
          </div>
          <!-- 待取餐显示窗口 -->
          <div class="card-window" v-if="order.status==='prepared' && order.windowNo">
            <span class="window-tag">🏷️ 取餐窗口：<b>{{ order.windowNo }}</b></span>
          </div>
        </div>
        <div class="card-footer">
          <div></div>
          <div class="card-actions">
            <el-button v-if="order.status==='accepted'" type="primary" @click="handlePrepare(order)">出餐</el-button>
            <el-button v-if="order.status==='prepared'" type="success" @click="openVerify(order)">取餐验证</el-button>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="orderList.length===0 && !loading" :description="activeTab==='search' && !searched ? '输入手机号查询' : '暂无订单'" />

    <!-- 取餐验证弹窗 -->
    <el-dialog v-model="verifyVisible" title="取餐验证" width="340px" center>
      <div style="text-align:center;padding:10px">
        <p style="color:#606266;margin-bottom:12px">请输入顾客出示的取餐码</p>
        <el-input v-model="verifyCode" placeholder="6位取餐码" maxlength="6" size="large" style="width:180px" />
      </div>
      <template #footer><el-button @click="verifyVisible=false">取消</el-button><el-button type="primary" @click="doVerify">确认验证</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getPendingOrders, getPreparedOrders, getAllOrders, searchOrdersByPhone, prepareOrder, verifyPickup, getEmployeeOrderDetail } from '@/api/canteen'
import { ElMessage } from 'element-plus'

const activeTab = ref('pending'), orderList = ref([]), searchPhone = ref('')
const verifyVisible = ref(false), verifyCode = ref(''), currentOrder = ref(null), loading = ref(false), searched = ref(false)
const stats = ref({ pendingCount: 0, preparedCount: 0, completedToday: 0 })

const statusMap = { pending_payment:'未支付', accepted:'待出餐', prepared:'待取餐', completed:'已完成', cancelled:'已取消' }
const statusLabel = s => statusMap[s] || s
const statusType = s => ({ pending_payment:'warning', accepted:'info', prepared:'', completed:'success', cancelled:'danger' }[s]||'info')

loadStats()
loadOrders()
setInterval(loadStats, 15000)

async function loadStats() {
  try { stats.value.pendingCount = ((await getPendingOrders()).rows||[]).length } catch(e) {}
  try { stats.value.preparedCount = ((await getPreparedOrders()).rows||[]).length } catch(e) {}
}

async function loadOrders() {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'pending') res = await getPendingOrders()
    else if (activeTab.value === 'prepared') res = await getPreparedOrders()
    else res = await getAllOrders()
    orderList.value = res.rows || []
    for (const o of orderList.value) {
      try { o.items = (await getEmployeeOrderDetail(o.id)).data?.order?.items || [] } catch(e) {}
    }
  } catch(e) {} finally { loading.value = false }
}

function onTabChange(tab) {
  searched.value = false
  if (tab === 'search') { orderList.value = [] }
  else loadOrders()
}

async function searchByPhone() {
  if (!searchPhone.value.trim()) return
  loading.value = true; searched.value = true
  try {
    orderList.value = (await searchOrdersByPhone(searchPhone.value.trim())).rows || []
    for (const o of orderList.value) {
      try { o.items = (await getEmployeeOrderDetail(o.id)).data?.order?.items || [] } catch(e) {}
    }
  } catch(e) {} finally { loading.value = false }
}

async function handlePrepare(order) {
  try {
    const res = await prepareOrder(order.id)
    ElMessage.success(`出餐成功！窗口 ${res.data.windowNo} | 取餐码 ${res.data.pickupCode}`)
    loadOrders(); loadStats()
  } catch(e) { ElMessage.error(e.message||'出餐失败') }
}

function openVerify(order) { currentOrder.value = order; verifyCode.value = ''; verifyVisible.value = true }
async function doVerify() {
  if (!verifyCode.value) return
  try { await verifyPickup(currentOrder.value.id, verifyCode.value); ElMessage.success('验证通过！'); verifyVisible.value = false; loadOrders(); loadStats() }
  catch(e) { ElMessage.error(e.message||'取餐码错误') }
}
</script>

<style scoped>
.employee-page { max-width: 1000px; margin: 0 auto; padding: 20px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 20px; }
.stats-row { display: grid; grid-template-columns: repeat(2,1fr); gap: 14px; margin-bottom: 20px; }
.stat-card { background: #fff; border-radius: 12px; padding: 20px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.stat-card .num { font-size: 32px; font-weight: 700; }
.stat-card .label { font-size: 13px; color: #909399; margin-top: 4px; }
.stat-card.pending .num { color: #e6a23c; }
.stat-card.prepared .num { color: #409EFF; }
.stat-card.done .num { color: #67c23a; }

.order-cards { display: flex; flex-direction: column; gap: 14px; }
.order-card { background: #fff; border-radius: 12px; padding: 18px 22px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.order-no { font-size: 14px; color: #303133; font-family: monospace; font-weight: 600; }
.card-body { margin-bottom: 8px; }
.dish-list { margin-bottom: 10px; }
.dish-item { display: flex; align-items: center; padding: 4px 0; font-size: 14px; }
.dish-name { flex: 1; color: #303133; }
.dish-qty { color: #909399; margin: 0 12px; }
.dish-price { color: #f56c6c; font-weight: 500; min-width: 60px; text-align: right; }
.card-info { display: flex; gap: 24px; font-size: 13px; color: #606266; flex-wrap: wrap; }
.info-item { display: flex; align-items: center; gap: 4px; }
.card-window { margin-top: 10px; padding: 10px 14px; background: #f0f9ff; border-radius: 8px; display: flex; gap: 20px; align-items: center; font-size: 14px; }
.window-tag b { color: #409EFF; font-size: 18px; }
.pickup-code b { font-family: monospace; font-size: 18px; color: #f56c6c; background: #fef0f0; padding: 2px 8px; border-radius: 4px; letter-spacing: 2px; }
.card-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 4px; }
</style>
