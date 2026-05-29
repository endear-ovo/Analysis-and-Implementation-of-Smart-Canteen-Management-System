<template>
  <div class="analytics-page"><h2>运营分析</h2>
    <!-- KPI 仪表盘 -->
    <div class="kpi-row">
      <div class="kpi-card revenue"><div class="kpi-icon">💰</div><div class="kpi-num">¥{{ kpi.todayRevenue || 0 }}</div><div class="kpi-label">今日收入</div></div>
      <div class="kpi-card orders"><div class="kpi-icon">📋</div><div class="kpi-num">{{ kpi.todayOrders || 0 }}</div><div class="kpi-label">今日订单</div></div>
      <div class="kpi-card pending"><div class="kpi-icon">⏳</div><div class="kpi-num">{{ kpi.pendingOrders || 0 }}</div><div class="kpi-label">待处理订单</div></div>
      <div class="kpi-card stock"><div class="kpi-icon">⚠️</div><div class="kpi-num">{{ kpi.lowStockCount || 0 }}</div><div class="kpi-label">库存预警</div></div>
      <div class="kpi-card satisfaction"><div class="kpi-icon">⭐</div><div class="kpi-num">{{ satisfactionScore }}</div><div class="kpi-label">综合满意度</div></div>
    </div>

    <!-- 库存预警详情 -->
    <el-card v-if="lowStockList.length > 0" class="section-card" shadow="never">
      <template #header><span style="font-weight:600">⚠️ 库存预警详情</span><el-tag type="danger" size="small" style="margin-left:8px">{{ lowStockList.length }} 项</el-tag></template>
      <el-table :data="lowStockList" size="small" stripe>
        <el-table-column prop="materialName" label="原料名称" />
        <el-table-column prop="stock" label="当前库存" width="100">
          <template #default="{row}"><span style="color:#f56c6c;font-weight:600">{{ row.stock }}</span></template>
        </el-table-column>
        <el-table-column prop="materialUnit" label="单位" width="70" />
        <el-table-column prop="alertThreshold" label="预警阈值" width="100" />
        <el-table-column label="缺口" width="100">
          <template #default="{row}">
            <el-tag type="danger">{{ (parseFloat(row.alertThreshold||0) - parseFloat(row.stock||0)).toFixed(1) }} {{ row.materialUnit }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{row}">
            <el-progress :percentage="Math.min(100, (parseFloat(row.stock||0) / parseFloat(row.alertThreshold||1) * 100))" :color="'#f56c6c'" :stroke-width="6" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-row :gutter="20">
      <!-- 销售趋势 -->
      <el-col :span="14">
        <el-card shadow="never"><template #header>销售趋势
          <el-radio-group v-model="period" size="small" style="margin-left:12px" @change="loadSalesTrend">
            <el-radio-button value="week">周</el-radio-button>
            <el-radio-button value="month">月</el-radio-button>
          </el-radio-group>
        </template>
        <div ref="salesChart" style="height:320px"/>
        </el-card>
      </el-col>

      <!-- 窗口效率分析 -->
      <el-col :span="10">
        <el-card shadow="never"><template #header>窗口效率分析</template>
        <div ref="windowChart" style="height:320px"/>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <!-- 热门菜品排行 -->
      <el-col :span="8">
        <el-card shadow="never"><template #header>热门菜品 Top10</template>
        <div ref="topChart" style="height:300px"/>
        </el-card>
      </el-col>

      <!-- 评价分析 -->
      <el-col :span="8">
        <el-card shadow="never"><template #header>评价分析</template>
        <div ref="reviewChart" style="height:300px"/>
        </el-card>
      </el-col>

      <!-- 销售预测 -->
      <el-col :span="8">
        <el-card shadow="never"><template #header>销售预测（未来3天）</template>
        <div ref="predictChart" style="height:300px"/>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getSalesTrend, getTopDishes, getSalesPrediction, getReviewAnalysis, getWindowEfficiency, getLowStockList } from '@/api/canteen'
import request from '@/utils/request'
import * as echarts from 'echarts'

const period = ref('week')
const salesChart = ref(null), topChart = ref(null), predictChart = ref(null)
const reviewChart = ref(null), windowChart = ref(null)
const kpi = ref({ todayRevenue: 0, todayOrders: 0, pendingOrders: 0, lowStockCount: 0 })
const lowStockList = ref([])
const satisfactionScore = ref('--')

onMounted(async () => {
  await nextTick()
  try { const res = await request({ url: '/canteen/manager/analysis/kpi', method: 'get' }); kpi.value = res.data } catch(e) {}
  loadSalesTrend()
  loadTopDishes()
  loadPrediction()
  loadReviewAnalysis()
  loadWindowEfficiency()
  loadLowStock()
})

const loadSalesTrend = async () => {
  try {
    const res = await getSalesTrend(period.value)
    const chart = echarts.init(salesChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: res.data.dates },
      yAxis: { type: 'value', name: '元' },
      series: [{ data: res.data.sales, type: 'line', smooth: true, areaStyle: { color: 'rgba(64,158,255,0.15)' } }]
    })
  } catch(e) {}
}

const loadTopDishes = async () => {
  try {
    const res = await getTopDishes(10)
    const chart = echarts.init(topChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow'} },
      grid: { left: 80, right: 20, top: 10, bottom: 20 },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: res.data.map(d => d.name).reverse(), axisLabel: { fontSize: 11 } },
      series: [{ data: res.data.map(d => d.sales).reverse(), type: 'bar', itemStyle: { color: '#409EFF' } }]
    })
  } catch(e) {}
}

const loadPrediction = async () => {
  try {
    const res = await getSalesPrediction(3)
    const chart = echarts.init(predictChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 60, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: res.data.map(d => d.date) },
      yAxis: { type: 'value', name: '元' },
      series: [{ data: res.data.map(d => d.predictedSales), type: 'line', smooth: true, itemStyle: { color: '#E6A23C' }, areaStyle: { color: 'rgba(230,162,60,0.15)' } }]
    })
  } catch(e) {}
}

const loadReviewAnalysis = async () => {
  try {
    const res = await getReviewAnalysis()
    // 计算综合满意度
    const counts = res.data.ratingCounts || []
    let total = 0, sum = 0
    counts.forEach((c, i) => { total += c; sum += c * (i + 1) })
    satisfactionScore.value = total > 0 ? (sum / total).toFixed(1) + ' / 5' : '--'
    // 饼图
    const chart = echarts.init(reviewChart.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}条 ({d}%)' },
      series: [{
        type: 'pie', radius: ['45%', '72%'], center: ['50%', '50%'],
        data: counts.map((c, i) => ({ value: c, name: (i+1) + '星' })),
        label: { formatter: '{b}\n{d}%' }
      }]
    })
  } catch(e) {}
}

const loadWindowEfficiency = async () => {
  try {
    const res = await getWindowEfficiency()
    const data = res.data || []
    const chart = echarts.init(windowChart.value)
    const names = data.map(d => d.windowName || d.windowNo || '窗口' + d.windowId)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 80, right: 40, top: 20, bottom: 30 },
      legend: { data: ['订单量', '平均耗时(秒)'], bottom: 0, textStyle: { fontSize: 11 } },
      xAxis: { type: 'category', data: names, axisLabel: { fontSize: 10, rotate: 20 } },
      yAxis: [
        { type: 'value', name: '单' },
        { type: 'value', name: '秒' }
      ],
      series: [
        { name: '订单量', type: 'bar', data: data.map(d => d.orderCount || 0), itemStyle: { color: '#409EFF' }, barWidth: '40%' },
        { name: '平均耗时(秒)', type: 'line', yAxisIndex: 1, data: data.map(d => d.avgProcessTime || 0), smooth: true, itemStyle: { color: '#E6A23C' } }
      ]
    })
  } catch(e) {}
}

const loadLowStock = async () => {
  try { lowStockList.value = (await getLowStockList()).rows || [] } catch(e) {}
}
</script>

<style scoped>
.analytics-page { padding: 20px; max-width: 1500px; margin: 0 auto; }

.kpi-row { display: grid; grid-template-columns: repeat(5,1fr); gap: 16px; margin-bottom: 20px; }
.kpi-card { background: #fff; border-radius: 12px; padding: 20px; text-align: center; box-shadow: 0 2px 12px rgba(0,0,0,0.06); cursor: default; }
.kpi-card .kpi-icon { font-size: 28px; margin-bottom: 6px; }
.kpi-card .kpi-num { font-size: 26px; font-weight: 700; }
.kpi-card .kpi-label { font-size: 13px; color: #909399; margin-top: 4px; }
.kpi-card.revenue .kpi-num { color: #67c23a; }
.kpi-card.orders .kpi-num { color: #409EFF; }
.kpi-card.pending .kpi-num { color: #e6a23c; }
.kpi-card.stock .kpi-num { color: #f56c6c; }
.kpi-card.satisfaction .kpi-num { color: #9b59b6; }

.section-card { margin-bottom: 20px; }
</style>
