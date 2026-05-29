<template>
  <div class="cart-page">
    <h2>购物车</h2>
    <div v-if="cartItems.length===0" class="empty-state">
      <el-empty description="购物车空空如也">
        <el-button type="primary" @click="$router.push('/index')">去逛逛</el-button>
      </el-empty>
    </div>

    <div v-else>
      <div class="cart-list">
        <div class="cart-item" v-for="(item, idx) in cartItems" :key="idx">
          <div class="item-name">{{ item.dishName }}</div>
          <div class="item-price">¥{{ item.dishPrice }}</div>
          <div class="item-qty">
            <el-button circle size="small" @click="changeQty(idx,-1)" :disabled="item.quantity<=1">-</el-button>
            <span class="qty-num">{{ item.quantity }}</span>
            <el-button circle size="small" @click="changeQty(idx,1)">+</el-button>
          </div>
          <div class="item-sub">¥{{ (item.dishPrice*item.quantity).toFixed(2) }}</div>
          <el-button type="danger" text @click="removeItem(idx)">删除</el-button>
        </div>
      </div>

      <!-- 智能提示 -->
      <div class="smart-hints">
        <div class="hint"><span class="hint-icon">⏱️</span> 预计取餐等待：<b>{{ estWait }} 分钟</b></div>
        <div class="hint"><span class="hint-icon">👥</span> 当前排队：<b>{{ queueCount }} 人</b></div>
        <div class="hint"><span class="hint-icon">🪟</span> 可用窗口：<b>{{ availableWindows }} 个</b></div>
      </div>

      <div class="cart-footer">
        <span>共 <b>{{ totalCount }}</b> 件</span>
        <span class="total-price">合计：<b>¥{{ totalPrice.toFixed(2) }}</b></span>
        <el-button type="primary" size="large" @click="checkout" :loading="submitting" style="width:160px">去结算</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { createOrder, payOrder, getWindowEfficiency } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cartItems = ref(JSON.parse(localStorage.getItem('canteenCart') || '[]'))
const submitting = ref(false)
const queueCount = ref(0), availableWindows = ref(5), estWait = ref(0)

const totalCount = computed(() => cartItems.value.reduce((s,i) => s+i.quantity,0))
const totalPrice = computed(() => cartItems.value.reduce((s,i) => s+i.dishPrice*i.quantity,0))

onMounted(async () => {
  try {
    const res = await getWindowEfficiency()
    const windows = res.data || []
    availableWindows.value = windows.filter(w => w.status==='1').length
    queueCount.value = windows.reduce((s,w) => s + (w.currentLoad||0), 0)
    estWait.value = Math.max(0, queueCount.value * 2 + totalCount.value * 1)
  } catch(e) {}
})

const save = () => localStorage.setItem('canteenCart', JSON.stringify(cartItems.value))
const changeQty = (idx, delta) => { cartItems.value[idx].quantity += delta; save() }
const removeItem = (idx) => { cartItems.value.splice(idx,1); save() }

const checkout = async () => {
  try {
    await ElMessageBox.confirm(
      `订单金额：¥${totalPrice.value.toFixed(2)}，共${totalCount.value}件商品`,
      '确认下单',
      { confirmButtonText:'立即支付', cancelButtonText:'稍后支付', distinguishCancelAndClose: true, type:'info' }
    )
    // 立即支付
    submitting.value = true
    const res = await createOrder({ items: cartItems.value.map(i=>({dishId:i.dishId,quantity:i.quantity})) })
    await payOrder(res.data.id)
    localStorage.removeItem('canteenCart')
    ElMessage.success('支付成功！请在订单中心查看取餐码')
    router.push('/orders')
  } catch(e) {
    if (e === 'cancel') {
      // 稍后支付
      try {
        submitting.value = true
        const res = await createOrder({ items: cartItems.value.map(i=>({dishId:i.dishId,quantity:i.quantity})) })
        localStorage.removeItem('canteenCart')
        ElMessage.success('下单成功！请前往订单中心支付')
        router.push('/orders')
      } catch(err) { ElMessage.error(err.message||'下单失败') }
    }
  } finally { submitting.value = false }
}
</script>

<style scoped>
.cart-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.empty-state { padding: 80px 0; }
.cart-list { display: flex; flex-direction: column; gap: 10px; margin-bottom: 24px; }
.cart-item { display: flex; align-items: center; gap: 16px; padding: 14px 20px; background: #fff; border-radius: 10px; box-shadow: 0 1px 6px rgba(0,0,0,0.05); }
.item-name { flex: 1; font-size: 15px; font-weight: 500; }
.item-price { color: #909399; width: 70px; }
.item-qty { display: flex; align-items: center; gap: 8px; }
.qty-num { font-size: 16px; font-weight: 600; min-width: 24px; text-align: center; }
.item-sub { color: #f56c6c; font-weight: 600; width: 80px; text-align: right; }
.cart-footer { display: flex; align-items: center; justify-content: flex-end; gap: 20px; padding: 20px; background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.total-price { font-size: 18px; color: #303133; }
.total-price b { font-size: 24px; color: #f56c6c; margin-left: 4px; }
.smart-hints { display: flex; gap: 24px; padding: 14px 20px; margin-bottom: 16px; background: #f0f9ff; border-radius: 10px; border: 1px solid #d0e8ff; }
.hint { font-size: 14px; color: #606266; display: flex; align-items: center; gap: 6px; }
.hint b { color: #409EFF; }
.hint-icon { font-size: 16px; }
</style>
