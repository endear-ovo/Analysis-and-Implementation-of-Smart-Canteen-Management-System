<template>
  <div class="page">
    <h2>库存管理</h2>
    <div class="toolbar">
      <el-alert v-if="lowStockCount>0" :title="`${lowStockCount} 种原料库存不足！`" type="error" show-icon style="margin-bottom:12px"/>
    </div>
    <el-table :data="inventories" border stripe v-loading="loading">
      <el-table-column prop="materialName" label="原料名称" />
      <el-table-column prop="stock" label="当前库存" width="120" />
      <el-table-column prop="materialUnit" label="单位" width="80" />
      <el-table-column prop="alertThreshold" label="预警阈值" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{row}">
          <el-tag v-if="parseFloat(row.stock) <= parseFloat(row.alertThreshold||0)" type="danger">库存不足</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{row}">
          <el-input-number v-model="row._delta" :min="-999" :max="9999" size="small" style="width:100px" controls-position="right"/>
          <el-button size="small" type="primary" @click="adjustStock(row)" style="margin-left:4px">调整</el-button>
          <el-button size="small" @click="editThreshold(row)">阈值</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getInventoryList, updateStock, updateThreshold, getLowStockList } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const inventories = ref([]), lowStockCount = ref(0), loading = ref(false)

onMounted(loadInventory)

async function loadInventory() {
  loading.value = true
  try {
    const res = await getInventoryList()
    inventories.value = (res.rows || []).map(i => ({ ...i, _delta: 0 }))
    lowStockCount.value = ((await getLowStockList()).rows || []).length
  } catch(e) {} finally { loading.value = false }
}

async function adjustStock(row) {
  if (!row._delta) return
  try {
    await updateStock({ materialId: row.materialId, delta: String(row._delta) })
    ElMessage.success('库存已调整')
    loadInventory()
  } catch(e) {}
}

async function editThreshold(row) {
  try {
    const { value } = await ElMessageBox.prompt('输入预警阈值', '设置阈值', { inputValue: String(row.alertThreshold||100) })
    await updateThreshold({ id: row.id, alertThreshold: parseFloat(value) })
    ElMessage.success('阈值已更新')
    loadInventory()
  } catch(e) {}
}
</script>

<style scoped>.page{max-width:1000px;margin:0 auto;padding:20px}.toolbar{margin-bottom:16px}</style>
