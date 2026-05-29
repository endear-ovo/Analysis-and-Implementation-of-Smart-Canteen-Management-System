<template>
  <div class="page"><h2>取餐窗口管理</h2>
    <div class="toolbar"><el-button type="primary" @click="showAdd">新增窗口</el-button></div>
    <el-table :data="list" style="width:100%">
      <el-table-column prop="windowNo" label="窗口编号"/>
      <el-table-column prop="maxLoad" label="最大负载"/>
      <el-table-column prop="currentLoad" label="当前负载"/>
      <el-table-column label="状态" width="100">
        <template #default="s"><el-switch :model-value="s.row.status==='1'" @change="v=>updateRow({...s.row,status:v?'1':'0'})"/></template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="s">
          <el-button size="small" @click="showEdit(s.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="del(s.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" :title="isEdit?'编辑窗口':'新增窗口'" width="400px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="窗口编号"><el-input v-model="form.windowNo"/></el-form-item>
        <el-form-item label="最大负载"><el-input-number v-model="form.maxLoad" :min="1" :max="100"/></el-form-item>
        <el-form-item label="启用状态"><el-switch v-model="form.status" active-value="1" inactive-value="0"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getWindowList, addWindow, updateWindow, deleteWindow } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const visible = ref(false)
const isEdit = ref(false)
const form = reactive({ id: null, windowNo: '', maxLoad: 10, currentLoad: 0, status: '1' })

onMounted(load)
async function load() { try { list.value = (await getWindowList()).rows } catch (e) {} }
function resetForm() { form.id = null; form.windowNo = ''; form.maxLoad = 10; form.status = '1' }
function showAdd() { resetForm(); isEdit.value = false; visible.value = true }
function showEdit(row) { Object.assign(form, row); isEdit.value = true; visible.value = true }
async function save() {
  try {
    if (isEdit.value) { await updateWindow({...form}); ElMessage.success('编辑成功') }
    else { await addWindow({...form}); ElMessage.success('新增成功') }
    visible.value = false; load()
  } catch (e) {}
}
async function del(id) {
  try { await ElMessageBox.confirm('确定删除？'); await deleteWindow(id); ElMessage.success('已删除'); load() } catch (e) {}
}
async function updateRow(row) { try { await updateWindow(row); load() } catch (e) {} }
</script>

<style scoped>.page { padding: 20px; } .toolbar { margin-bottom: 16px; }</style>
