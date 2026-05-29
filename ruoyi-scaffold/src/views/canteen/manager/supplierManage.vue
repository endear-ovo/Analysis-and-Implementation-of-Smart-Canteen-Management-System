<template>
  <div class="page"><h2>供应商管理</h2>
    <div class="toolbar"><el-button type="primary" @click="showAdd">新增供应商</el-button></div>
    <el-table :data="list" style="width:100%">
      <el-table-column prop="name" label="名称"/>
      <el-table-column prop="contact" label="联系人"/>
      <el-table-column prop="phone" label="联系方式"/>
      <el-table-column prop="address" label="地址"/>
      <el-table-column label="操作" width="180">
        <template #default="s"><el-button size="small" @click="showEdit(s.row)">编辑</el-button>
        <el-button size="small" type="danger" @click="del(s.row.id)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" :title="isEdit?'编辑供应商':'新增供应商'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contact"/></el-form-item>
        <el-form-item label="联系方式"><el-input v-model="form.phone"/></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSupplierList, addSupplier, updateSupplier, deleteSupplier } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]); const visible = ref(false); const isEdit = ref(false)
const form = reactive({ id: null, name: '', contact: '', phone: '', address: '' })

onMounted(load)
async function load() { try { list.value = (await getSupplierList()).rows } catch (e) {} }
function resetForm() { form.id = null; form.name = ''; form.contact = ''; form.phone = ''; form.address = '' }
function showAdd() { resetForm(); isEdit.value = false; visible.value = true }
function showEdit(row) { Object.assign(form, row); isEdit.value = true; visible.value = true }
async function save() {
  try { if (isEdit.value) { await updateSupplier({...form}); ElMessage.success('已更新') } else { await addSupplier({...form}); ElMessage.success('已新增') }; visible.value = false; load() } catch (e) {}
}
async function del(id) { try { await ElMessageBox.confirm('确定删除？'); await deleteSupplier(id); ElMessage.success('已删除'); load() } catch (e) {} }
</script>

<style scoped>.page { padding: 20px; } .toolbar { margin-bottom: 16px; }</style>
