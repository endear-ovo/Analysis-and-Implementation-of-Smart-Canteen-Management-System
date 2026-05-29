<template>
  <div class="page">
    <h2>采购单管理</h2>
    <div class="toolbar">
      <el-select v-model="pQuery.status" placeholder="审核状态" clearable style="width:130px" @change="loadPurchases">
        <el-option label="待审核" value="pending"/><el-option label="通过" value="approved"/>
        <el-option label="拒绝" value="rejected"/><el-option label="已入库" value="stocked"/>
      </el-select>
      <el-button type="primary" style="margin-left:8px" @click="showAddPurchase">新增采购单</el-button>
    </div>
    <el-table :data="purchases" border stripe v-loading="loading">
      <el-table-column prop="purchaseNo" label="采购单号" width="180"/>
      <el-table-column label="供应商" width="130">
        <template #default="{row}">{{ row.supplierName || '-' }}</template>
      </el-table-column>
      <el-table-column prop="purchaseDate" label="采购日期" width="110"/>
      <el-table-column prop="totalAmount" label="总金额(元)" width="110"/>
      <el-table-column label="状态" width="90">
        <template #default="s">
          <el-tag :type="{pending:'warning',approved:'success',rejected:'danger',stocked:'info'}[s.row.status]">
            {{ {pending:'待审核',approved:'通过',rejected:'拒绝',stocked:'已入库'}[s.row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="280">
        <template #default="s">
          <el-button v-if="s.row.status==='pending'" size="small" type="success" @click="audit(s.row.id,'approved')">通过</el-button>
          <el-button v-if="s.row.status==='pending'" size="small" type="danger" @click="audit(s.row.id,'rejected')">拒绝</el-button>
          <el-button v-if="s.row.status==='approved'" size="small" type="primary" @click="doStockIn(s.row.id)">入库</el-button>
          <el-button v-if="s.row.status==='pending'" size="small" @click="showEditPurchase(s.row)">编辑</el-button>
          <el-button v-if="s.row.status==='pending'" size="small" type="danger" @click="delPurchase(s.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑采购单 -->
    <el-dialog v-model="pVisible" :title="pIsEdit?'编辑采购单':'新增采购单'" width="700px" @open="onDialogOpen">
      <el-form :model="pForm" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-select v-model="pForm.supplierId" placeholder="请选择供应商" style="width:100%">
                <el-option v-for="s in suppliers" :key="s.id" :label="s.name" :value="s.id"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采购日期">
              <el-date-picker v-model="pForm.purchaseDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD"/>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="采购明细">
          <el-table :data="pForm.details" border size="small" style="width:100%" max-height="300">
            <el-table-column label="原料" min-width="180">
              <template #default="{row}">
                <el-select v-model="row.materialId" placeholder="选择原料" style="width:100%" size="small" clearable>
                  <el-option v-for="m in materialList" :key="m.id" :label="m.name + ' (' + (m.unit||'') + ')'" :value="m.id"/>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="160">
              <template #default="{row}">
                <el-input-number v-model="row.quantity" :min="0.01" :precision="2" size="small" style="width:130px"/>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="60" align="center">
              <template #default="{$index}">
                <el-button size="small" type="danger" @click="pForm.details.splice($index,1)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button size="small" type="primary" plain style="margin-top:8px" @click="pForm.details.push({materialId:null,quantity:1})">+ 添加原料明细</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pVisible=false">取消</el-button>
        <el-button type="primary" @click="savePurchase" :loading="pSaving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPurchaseList, addPurchase, updatePurchase, deletePurchase, auditPurchase, stockInPurchase, getSupplierList, getMaterialList, getPurchaseDetail } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const purchases = ref([]), loading = ref(false), pSaving = ref(false)
const pQuery = reactive({ status: '' }), pVisible = ref(false), pIsEdit = ref(false)
const pForm = reactive({ id: null, supplierId: null, purchaseDate: '', details: [] })
const suppliers = ref([]), materialList = ref([])

async function onDialogOpen() {
  if (materialList.value.length === 0) {
    try { materialList.value = (await getMaterialList({ pageSize: 500 })).rows || [] } catch(e) {}
  }
  if (suppliers.value.length === 0) {
    try { suppliers.value = (await getSupplierList({ pageSize: 500 })).rows || [] } catch(e) {}
  }
}

onMounted(async () => {
  loadPurchases()
})

async function loadPurchases() {
  loading.value = true
  try { purchases.value = (await getPurchaseList({...pQuery})).rows || [] } catch(e) {} finally { loading.value = false }
}

function resetPForm() { pForm.id = null; pForm.supplierId = null; pForm.purchaseDate = new Date().toISOString().slice(0,10); pForm.details = [] }
function showAddPurchase() { resetPForm(); pIsEdit.value = false; pVisible.value = true }

async function showEditPurchase(row) {
  pIsEdit.value = true
  try {
    const res = await getPurchaseDetail(row.id)
    const data = res.data
    pForm.id = data.id || row.id
    pForm.supplierId = data.supplierId || row.supplierId
    pForm.purchaseDate = data.purchaseDate || row.purchaseDate || ''
    pForm.details = (data.details || []).map(d => ({ materialId: d.materialId, quantity: d.quantity }))
    pVisible.value = true
  } catch(e) { ElMessage.error('加载采购单详情失败') }
}

async function savePurchase() {
  if (!pForm.supplierId) { ElMessage.warning('请选择供应商'); return }
  if (!pForm.details.length) { ElMessage.warning('请添加采购明细'); return }
  pSaving.value = true
  try {
    pForm.purchaseDate = pForm.purchaseDate || new Date().toISOString().split('T')[0]
    if (pIsEdit.value) await updatePurchase({...pForm})
    else await addPurchase({...pForm})
    ElMessage.success(pIsEdit.value ? '采购单已更新' : '采购单已创建')
    pVisible.value = false; loadPurchases()
  } catch(e) { ElMessage.error(e.message||'操作失败') }
  finally { pSaving.value = false }
}

async function delPurchase(id) {
  try { await ElMessageBox.confirm('确定删除？'); await deletePurchase(id); ElMessage.success('已删除'); loadPurchases() } catch(e) {}
}

async function audit(id, status) {
  try { await auditPurchase(id, { status, remark: '' }); ElMessage.success('审核完成'); loadPurchases() } catch(e) {}
}

async function doStockIn(id) {
  try { await ElMessageBox.confirm('确认入库？库存将自动更新'); await stockInPurchase(id); ElMessage.success('入库成功'); loadPurchases() } catch(e) {}
}
</script>

<style scoped>.page{max-width:1100px;margin:0 auto;padding:20px}.toolbar{margin-bottom:16px}</style>
