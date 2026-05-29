<template>
  <div class="page">
    <h2>报表导出</h2>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6" v-for="card in cards" :key="card.key">
        <el-card shadow="hover" class="export-card" @click="exportReport(card.key)">
          <div class="card-icon">{{ card.icon }}</div>
          <div class="card-title">{{ card.title }}</div>
          <div class="card-desc">{{ card.desc }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-dialog v-model="dialogVisible" :title="'导出 ' + currentTitle" width="440px">
      <el-form label-width="80px">
        <el-form-item label="日期范围" v-if="currentKey==='sales'||currentKey==='orders'">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="doExport" :loading="exporting">导出 Excel</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as XLSX from 'xlsx'

const cards = [
  { key: 'purchase', icon: '📋', title: '采购物料清单', desc: '原料采购明细，含供应商、数量、金额等完整信息' },
  { key: 'orders', icon: '📦', title: '订单明细', desc: '指定时间段内的全部订单记录及菜品详情' },
  { key: 'sales', icon: '💰', title: '销售统计', desc: '销售额趋势、热门菜品排行、综合评价数据' },
  { key: 'inventory', icon: '🏗️', title: '库存快照', desc: '当前库存状态、预警原料及缺口分析' },
]

const dialogVisible = ref(false), exporting = ref(false)
const currentKey = ref(''), currentTitle = ref('')
const dateRange = ref([])

function exportReport(key) {
  currentKey.value = key
  currentTitle.value = cards.find(c => c.key === key).title
  if (key === 'purchase') doExportPurchase()
  else if (key === 'inventory') doExportInventory()
  else dialogVisible.value = true
}

async function doExport() {
  exporting.value = true
  try {
    if (currentKey.value === 'sales') await doExportSales()
    else if (currentKey.value === 'orders') await doExportOrders()
    dialogVisible.value = false
  } finally { exporting.value = false }
}

async function doExportPurchase() {
  const { getPurchaseList } = await import('@/api/canteen')
  const res = await getPurchaseList({})
  const rows = (res.rows || []).map(p => ({
    '采购单号': p.purchaseNo || p.id,
    '供应商': p.supplierName || '',
    '采购日期': p.purchaseDate || '',
    '总金额': parseFloat(p.totalAmount || 0),
    '状态': {pending:'待审核',approved:'通过',rejected:'拒绝',stocked:'已入库'}[p.status]||p.status,
    '创建时间': p.createTime || ''
  }))
  downloadXLSX(rows, '采购物料清单')
}

async function doExportInventory() {
  const { getInventoryList } = await import('@/api/canteen')
  const res = await getInventoryList({})
  const rows = (res.rows || []).map(inv => ({
    '原料名称': inv.materialName,
    '当前库存': parseFloat(inv.stock || 0),
    '单位': inv.materialUnit || inv.unit || '',
    '预警阈值': parseFloat(inv.alertThreshold || 0),
    '缺口': Math.max(0, parseFloat(inv.alertThreshold||0) - parseFloat(inv.stock||0)),
    '状态': parseFloat(inv.stock||0) <= parseFloat(inv.alertThreshold||0) ? '⚠ 库存不足' : '正常'
  }))
  downloadXLSX(rows, '库存快照')
}

async function doExportSales() {
  const { getSalesTrend, getTopDishes } = await import('@/api/canteen')
  const [trendRes, topRes] = await Promise.all([getSalesTrend('month'), getTopDishes(20)])
  const trend = trendRes.data || {}
  const top = topRes.data || []

  const wb = XLSX.utils.book_new()
  // Sheet 1: 销售趋势
  const trendRows = (trend.details || trend.dates || []).map((d, i) => ({
    '日期': typeof d === 'string' ? d : d.date,
    '销售额(元)': typeof d === 'object' ? d.total : (trend.sales||[])[i]||0,
    '订单数': typeof d === 'object' ? d.count : (trend.counts||[])[i]||0
  }))
  XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(trendRows), '销售趋势')

  // Sheet 2: 热门菜品
  const topRows = top.map(d => ({
    '排名': top.indexOf(d) + 1,
    '菜品名称': d.name,
    '销量': d.sales,
    '评分': d.rating || '-'
  }))
  XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(topRows), '热门菜品')

  downloadWorkbook(wb, '销售统计')
}

async function doExportOrders() {
  const { getAllOrders, getEmployeeOrderDetail } = await import('@/api/canteen')
  const res = await getAllOrders({})
  const orders = res.rows || []

  const wb = XLSX.utils.book_new()
  // Sheet 1: 订单汇总
  const summaryRows = orders.map(o => ({
    '订单号': o.orderNo,
    '手机号': o.userPhone || '',
    '总价(元)': parseFloat(o.totalPrice || 0),
    '状态': {pending_payment:'未支付',accepted:'待出餐',prepared:'待取餐',completed:'已完成',cancelled:'已取消'}[o.status]||o.status,
    '取餐窗口': o.windowNo || '',
    '取餐码': o.pickupCode || '',
    '下单时间': o.createTime || ''
  }))
  XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(summaryRows), '订单汇总')

  // Sheet 2: 菜品明细
  const detailRows = []
  for (const o of orders) {
    try {
      const d = await getEmployeeOrderDetail(o.id)
      const items = d.data?.order?.items || []
      items.forEach(it => detailRows.push({
        '订单号': o.orderNo,
        '菜品名称': it.dishName,
        '单价(元)': parseFloat(it.dishPrice || 0),
        '数量': it.quantity,
        '小计(元)': parseFloat((it.dishPrice || 0) * (it.quantity || 1)).toFixed(2)
      }))
    } catch(e) {}
  }
  XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(detailRows), '菜品明细')

  downloadWorkbook(wb, '订单明细')
}

function downloadXLSX(rows, filename) {
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(rows), 'Sheet1')
  downloadWorkbook(wb, filename)
}

function downloadWorkbook(wb, filename) {
  XLSX.writeFile(wb, filename + '.xlsx')
  ElMessage.success('导出成功')
}
</script>

<style scoped>
.page { max-width: 1100px; margin: 0 auto; padding: 20px; }
.export-card { cursor: pointer; text-align: center; padding: 10px; transition: transform .2s; }
.export-card:hover { transform: translateY(-3px); }
.card-icon { font-size: 40px; margin-bottom: 10px; }
.card-title { font-size: 16px; font-weight: 600; margin-bottom: 6px; }
.card-desc { font-size: 13px; color: #909399; line-height: 1.5; }
</style>
