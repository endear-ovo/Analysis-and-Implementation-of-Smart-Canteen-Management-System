<template>
  <div class="page">
    <h2>菜品分类</h2>
    <div style="margin:16px 0">
      <el-button type="primary" @click="openAdd">新增分类</el-button>
    </div>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑分类':'新增分类'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="分类名称"><el-input v-model="form.name" placeholder="如：热菜、凉菜、主食" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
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
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]), loading = ref(false), dialogVisible = ref(false), isEdit = ref(false)
const form = reactive({ id: null, name: '', sortOrder: 0 })

onMounted(loadList)

async function loadList() {
  loading.value = true
  try { const res = await getCategoryList(); list.value = res.rows || [] } catch(e) {} finally { loading.value = false }
}

function openAdd() { isEdit.value = false; form.id = null; form.name = ''; form.sortOrder = 0; dialogVisible.value = true }
function openEdit(row) { isEdit.value = true; form.id = row.id; form.name = row.name; form.sortOrder = row.sortOrder; dialogVisible.value = true }

async function doSave() {
  if (!form.name.trim()) return
  try {
    if (isEdit.value) await updateCategory({ id: form.id, name: form.name, sortOrder: form.sortOrder })
    else await addCategory({ name: form.name, sortOrder: form.sortOrder })
    ElMessage.success(isEdit.value?'已更新':'已添加'); dialogVisible.value = false; loadList()
  } catch(e) {}
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除分类「${row.name}」？`, '提示', { type: 'warning' })
    await deleteCategory(row.id); ElMessage.success('已删除'); loadList()
  } catch(e) {}
}
</script>

<style scoped>.page{max-width:900px;margin:0 auto;padding:20px}</style>
