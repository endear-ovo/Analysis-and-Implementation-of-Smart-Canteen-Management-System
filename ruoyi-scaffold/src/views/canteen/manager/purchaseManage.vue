<template>
  <div class="page"><h2>采购与库存管理</h2>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="采购单管理" name="purchase"/>
      <el-tab-pane label="库存管理" name="inventory"/>
    </el-tabs>

    <!-- 采购单管理 -->
    <div v-if="activeTab==='purchase'">
      <div class="toolbar">
        <el-select v-model="pQuery.status" placeholder="审核状态" clearable style="width:130px" @change="loadPurchases">
          <el-option label="待审核" value="pending"/><el-option label="通过" value="approved"/>
          <el-option label="拒绝" value="rejected"/><el-option label="已入库" value="stocked"/>
        </el-select>
        <el-button type="primary" style="margin-left:8px" @click="showAddPurchase">新增采购单</el-button>
      </div>
      <el-table :data="purchases" style="width:100%">
        <el-table-column prop="purchaseNo" label="采购单号" width="180"/>
        <el-table-column prop="purchaseDate" label="采购日期" width="110"/>
        <el-table-column label="状态" width="100">
          <template #default="s"><el-tag :type={pending:'warning',approved:'success',rejected:'danger',stocked:'info'}[s.row.status]>{{ {pending:'待审核',approved:'通过',rejected:'拒绝',stocked:'已入库'}[s.row.status] }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="s">
            <el-button v-if="s.row.status==='pending'" size="small" type="success" @click="audit(s.row.id,'approved')">通过</el-button>
            <el-button v-if="s.row.status==='pending'" size="small" type="danger" @click="audit(s.row.id,'rejected')">拒绝</el-button>
            <el-button v-if="s.row.status==='approved'" size="small" type="primary" @click="doStockIn(s.row.id)">入库</el-button>
            <el-button v-if="s.row.status==='pending'" size="small" @click="showEditPurchase(s.row)">编辑</el-button>
            <el-button v-if="s.row.status==='pending'" size="small" type="danger" @click="delPurchase(s.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 库存管理 -->
    <div v-if="activeTab==='inventory'">
      <div class="toolbar">
        <el-alert v-if="lowStockCount>0" :title="`${lowStockCount} 种原料库存不足！`" type="error" show-icon style="margin-bottom:12px"/>
      </div>
      <el-table :data="inventories" style="width:100%">
        <el-table-column prop="materialName" label="原料"/>
        <el-table-column prop="stock" label="当前库存"/>
        <el-table-column prop="materialUnit" label="单位"/>
        <el-table-column prop="alertThreshold" label="预警阈值"/>
        <el-table-column label="状态" width="100">
          <template #default="s"><el-tag v-if="s.row.stock <= s.row.alertThreshold" type="danger">库存不足</el-tag><el-tag v-else type="success">正常</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="s">
            <el-input-number v-model="s.row._delta" :min="-999" :max="9999" size="small" style="width:100px" controls-position="right"/>
            <el-button size="small" type="primary" @click="adjustStock(s.row)" style="margin-left:4px">调整</el-button>
            <el-button size="small" @click="editThreshold(s.row)">阈值</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增采购单对话框 -->
    <el-dialog v-model="pVisible" :title="pIsEdit?'编辑采购单':'新增采购单'" width="600px">
      <el-form :model="pForm" label-width="80px">
        <el-form-item label="供应商"><el-select v-model="pForm.supplierId" style="width:100%"><el-option v-for="s in suppliers" :key="s.id" :label="s.name" :value="s.id"/></el-select></el-form-item>
        <el-form-item label="采购日期"><el-date-picker v-model="pForm.purchaseDate" type="date" style="width:100%"/></el-form-item>
        <el-form-item label="采购明细">
          <div v-for="(d,idx) in pForm.details" :key="idx" style="display:flex;gap:8px;margin-bottom:4px">
            <el-select v-model="d.materialId" placeholder="原料" style="flex:1">
              <el-option v-for="m in materialList" :key="m.id" :label="m.name" :value="m.id"/>
            </el-select>
            <el-input-number v-model="d.quantity" :min="0.01" :precision="4" placeholder="数量"/>
            <el-button size="small" type="danger" @click="pForm.details.splice(idx,1)">×</el-button>
          </div>
          <el-button size="small" type="primary" @click="pForm.details.push({materialId:null,quantity:0})">+ 添加原料</el-button>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="pVisible=false">取消</el-button><el-button type="primary" @click="savePurchase">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPurchaseList, addPurchase, updatePurchase, deletePurchase, auditPurchase, stockInPurchase, getInventoryList, updateStock, updateThreshold, getLowStockList, getSupplierList, getMaterialList, getPurchaseDetail } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('purchase')
// 采购
const purchases = ref([]); const pQuery = reactive({ status: '' }); const pVisible = ref(false); const pIsEdit = ref(false)
const pForm = reactive({ id: null, supplierId: null, purchaseDate: '', details: [] })
const suppliers = ref([]); const materialList = ref([])
// 库存
const inventories = ref([]); const lowStockCount = ref(0)

onMounted(async () => {
  loadPurchases()
  try { suppliers.value = (await getSupplierList()).rows || [] } catch (e) {}
  try { materialList.value = (await getMaterialList()).rows || [] } catch (e) {}
})

async function loadPurchases() { try { purchases.value = (await getPurchaseList({...pQuery})).rows } catch (e) {} }
async function loadInventory() {
  try { inventories.value = (await getInventoryList()).rows || []; inventories.value.forEach(i => i._delta = 0) } catch (e) {}
  try { lowStockCount.value = ((await getLowStockList()).rows || []).length } catch (e) {}
}

function resetPForm() { pForm.id = null; pForm.supplierId = null; pForm.purchaseDate = ''; pForm.details = [] }
function showAddPurchase() { resetPForm(); pIsEdit.value = false; pVisible.value = true }
async function showEditPurchase(row) {
  pIsEdit.value = true
  try { const res = await getPurchaseDetail(row.id); Object.assign(pForm, res.data); pVisible.value = true } catch (e) {}
}
async function savePurchase() {
  try {
    pForm.purchaseDate = pForm.purchaseDate || new Date().toISOString().split('T')[0]
    if (pIsEdit.value) { await updatePurchase({...pForm}) } else { await addPurchase({...pForm}) }
    pVisible.value = false; loadPurchases()
  } catch (e) { ElMessage.error(e.message || '操作失败') }
}
async function delPurchase(id) { try { await ElMessageBox.confirm('确定删除？'); await deletePurchase(id); loadPurchases() } catch (e) {} }
async function audit(id, status) {
  try { await auditPurchase(id, { status, remark: '' }); ElMessage.success('审核完成'); loadPurchases() } catch (e) {}
}
async function doStockIn(id) { try { await stockInPurchase(id); ElMessage.success('入库成功'); loadPurchases(); loadInventory() } catch (e) {} }
async function adjustStock(row) {
  if (!row._delta) return
  try { await updateStock({ materialId: row.materialId, delta: String(row._delta) }); ElMessage.success('调整成功'); loadInventory() } catch (e) {}
}
async function editThreshold(row) {
  try {
    const { value } = await ElMessageBox.prompt('输入预警阈值', '设置阈值', { inputValue: String(row.alertThreshold || 100) })
    await updateThreshold({ id: row.id, alertThreshold: parseFloat(value) }); ElMessage.success('已更新'); loadInventory()
  } catch (e) {}
}
</script>

<style scoped>.page { padding: 20px; } .toolbar { margin-bottom: 16px; }</style>
