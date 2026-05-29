<template>
  <div class="page">
    <h2>原料管理</h2>
    <div style="margin:16px 0">
      <el-button type="primary" @click="openAdd">新增原料</el-button>
    </div>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="原料名称" />
      <el-table-column prop="unit" label="单位" width="80" />
      <el-table-column prop="unitPrice" label="参考单价(元)" width="120" />
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑原料':'新增原料'" width="420px">
      <el-form label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="form.unit" placeholder="如：kg、L、个" /></el-form-item>
        <el-form-item label="参考单价"><el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="doSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getMaterialList, addMaterial, updateMaterial, deleteMaterial } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]), loading = ref(false), dialogVisible = ref(false), isEdit = ref(false)
const form = reactive({ id: null, name: '', unit: '', unitPrice: 0 })

onMounted(loadList)

async function loadList() {
  loading.value = true
  try { const res = await getMaterialList({}); list.value = res.rows || [] } catch(e) {} finally { loading.value = false }
}

function openAdd() { isEdit.value = false; form.id = null; form.name = ''; form.unit = ''; form.unitPrice = 0; dialogVisible.value = true }
function openEdit(row) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }

async function doSave() {
  if (!form.name.trim()) return
  try {
    const data = { id: form.id, name: form.name, unit: form.unit, unitPrice: form.unitPrice }
    if (isEdit.value) await updateMaterial(data)
    else await addMaterial(data)
    ElMessage.success(isEdit.value?'已更新':'已添加'); dialogVisible.value = false; loadList()
  } catch(e) {}
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除原料「${row.name}」？`, '提示', { type: 'warning' })
    await deleteMaterial(row.id); ElMessage.success('已删除'); loadList()
  } catch(e) {}
}
</script>

<style scoped>.page{max-width:900px;margin:0 auto;padding:20px}</style>
