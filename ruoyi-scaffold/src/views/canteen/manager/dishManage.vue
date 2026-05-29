<template>
  <div class="page"><h2>菜品信息管理</h2>
    <div class="toolbar">
      <el-select v-model="query.categoryId" placeholder="按分类筛选" clearable style="width:150px" @change="load">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"/>
      </el-select>
      <el-input v-model="query.name" placeholder="搜索菜品" clearable style="width:200px;margin-left:8px" @change="load"/>
      <el-button type="primary" style="margin-left:8px" @click="showAdd">新增菜品</el-button>
    </div>
    <el-table :data="list" style="width:100%">
      <el-table-column label="图片" width="80">
        <template #default="s">
          <el-image v-if="s.row.image" :src="s.row.image" style="width:50px;height:50px" fit="cover">
            <template #error><div class="img-placeholder">{{ s.row.name?.charAt(0) || '菜' }}</div></template>
          </el-image>
          <div v-else class="img-placeholder">{{ s.row.name?.charAt(0) || '菜' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称"/>
      <el-table-column prop="price" label="价格" width="100"><template #default="s">¥{{ s.row.price }}</template></el-table-column>
      <el-table-column label="状态" width="80"><template #default="s"><el-switch :model-value="s.row.status==='1'" @change="v=>updateRow({...s.row,status:v?'1':'0'})"/></template></el-table-column>
      <el-table-column label="销量/评分" width="120"><template #default="s">{{ s.row.sales }} / {{ s.row.avgRating?.toFixed(1) }}</template></el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="s">
          <el-button size="small" @click="showMaterials(s.row)">原料</el-button>
          <el-button size="small" @click="showEdit(s.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="del(s.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination :total="total" v-model:page="query.pageNum" v-model:limit="query.pageSize" @pagination="load"/>

    <!-- 菜品编辑对话框 -->
    <el-dialog v-model="visible" :title="isEdit?'编辑菜品':'新增菜品'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="名称"><el-input v-model="form.name"/></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="分类"><el-select v-model="form.categoryId" style="width:100%"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"/></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%"/></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" active-value="1" inactive-value="0"/></el-form-item></el-col>
        </el-row>
        <el-form-item label="口味"><el-input v-model="form.flavor" placeholder="逗号分隔，如:辣,甜"/></el-form-item>
        <el-form-item label="材料"><el-input v-model="form.ingredients"/></el-form-item>
        <el-form-item label="图片">
          <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false" :on-success="onUploadSuccess" :before-upload="beforeUpload" accept="image/*">
            <img v-if="form.image" :src="form.image" class="upload-preview"/>
            <el-button v-else type="primary">点击上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>

    <!-- 原料配置对话框 -->
    <el-dialog v-model="matVisible" title="菜品原料配置" width="550px">
      <el-table :data="matLocalList" style="width:100%" max-height="300">
        <el-table-column label="原料">
          <template #default="{row}">{{ row.materialName || (materialMap[row.materialId]?.name) || '-' }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="用量" width="100" />
        <el-table-column label="单位" width="80">
          <template #default="{row}">{{ materialMap[row.materialId]?.unit || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{row,$index}"><el-button size="small" type="danger" @click="matLocalList.splice($index,1)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-divider />
      <div style="display:flex;gap:8px;align-items:center">
        <el-select v-model="matForm.materialId" placeholder="选择原料" style="flex:1" clearable>
          <el-option v-for="m in materialList" :key="m.id" :label="m.name" :value="m.id"/>
        </el-select>
        <el-input-number v-model="matForm.quantity" :min="0.01" :precision="2" placeholder="用量" style="width:120px"/>
        <el-button type="primary" @click="addMatLocal">添加</el-button>
      </div>
      <template #footer>
        <el-button @click="matVisible=false">取消</el-button>
        <el-button type="primary" @click="saveMaterials" :loading="matSaving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getManagerDishList, addDish, updateDish, deleteDish, getCategoryList, getManagerDishDetail, addDishMaterial, deleteDishMaterial, getMaterialList } from '@/api/canteen'
import { getToken } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const uploadUrl = import.meta.env.VITE_APP_BASE_API + '/canteen/manager/upload'
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + getToken() }))
const onUploadSuccess = (res) => { if (res.code === 200) { form.image = res.data; ElMessage.success('上传成功') } }
const beforeUpload = (file) => { const ok = file.size < 5 * 1024 * 1024; if (!ok) ElMessage.error('图片不能超过5MB'); return ok }

const list = ref([]); const total = ref(0); const categories = ref([]);
const query = reactive({ pageNum: 1, pageSize: 10, categoryId: null, name: '' })
const visible = ref(false); const isEdit = ref(false)
const form = reactive({ id: null, name: '', categoryId: null, price: 0, image: '', flavor: '', ingredients: '', description: '', status: '1' })

// 原料配置
const matVisible = ref(false); const matSaving = ref(false)
const currentDishId = ref(null)
const matForm = reactive({ materialId: null, quantity: 1 })
const materialList = ref([]); const materialMap = ref({})
const matLocalList = ref([])
const originalMatIds = ref([])

onMounted(async () => {
  load(); try { const res = await getCategoryList(); categories.value = res.data || res.rows || [] } catch (e) {}
})

async function load() {
  try { const res = await getManagerDishList({...query}); list.value = res.rows; total.value = res.total } catch (e) {}
}

function resetForm() { Object.assign(form, { id: null, name: '', categoryId: null, price: 0, image: '', flavor: '', ingredients: '', description: '', status: '1' }) }
function showAdd() { resetForm(); isEdit.value = false; visible.value = true }
function showEdit(row) { Object.assign(form, row); isEdit.value = true; visible.value = true }
async function save() {
  try {
    if (isEdit.value) { await updateDish({...form}); ElMessage.success('编辑成功') }
    else { await addDish({...form}); ElMessage.success('新增成功') }
    visible.value = false; load()
  } catch (e) {}
}
async function del(id) { try { await ElMessageBox.confirm('确定删除？'); await deleteDish(id); ElMessage.success('已删除'); load() } catch (e) {} }
async function updateRow(row) { await updateDish(row); load() }

// 原料配置
async function showMaterials(row) {
  currentDishId.value = row.id
  matForm.materialId = null; matForm.quantity = 1
  try {
    const res = await getMaterialList({ pageSize: 500 })
    materialList.value = res.rows || []
    const map = {}
    materialList.value.forEach(m => { map[m.id] = m })
    materialMap.value = map
    const detail = await getManagerDishDetail(row.id)
    matLocalList.value = (detail.data.materials || []).map(m => ({
      ...m, _existing: true, _origId: m.id
    }))
    originalMatIds.value = matLocalList.value.map(m => m.id)
  } catch (e) {}
  matVisible.value = true
}

function addMatLocal() {
  if (!matForm.materialId) return
  if (matLocalList.value.some(m => m.materialId === matForm.materialId)) {
    ElMessage.warning('该原料已添加')
    return
  }
  matLocalList.value.push({
    materialId: matForm.materialId,
    quantity: matForm.quantity || 1,
    _existing: false
  })
  matForm.materialId = null; matForm.quantity = 1
}

async function saveMaterials() {
  matSaving.value = true
  try {
    // 删除被移除的旧原料
    const newIds = matLocalList.value.filter(m => m._existing).map(m => m.id)
    for (const origId of originalMatIds.value) {
      if (!newIds.includes(origId)) {
        try { await deleteDishMaterial(origId) } catch(e) {}
      }
    }
    // 添加新原料
    for (const m of matLocalList.value) {
      if (!m._existing) {
        await addDishMaterial({ dishId: currentDishId.value, materialId: m.materialId, quantity: m.quantity })
      }
    }
    ElMessage.success('原料配置已保存')
    matVisible.value = false
  } catch(e) { ElMessage.error('保存失败') }
  finally { matSaving.value = false }
}
</script>

<style scoped>
.page { padding: 20px; } .toolbar { margin-bottom: 16px; display: flex; gap: 8px; align-items: center; }
.upload-preview { width: 120px; height: 90px; object-fit: cover; border-radius: 8px; border: 2px dashed #ddd; }
.upload-preview:hover { border-color: #409EFF; }
.img-placeholder { width: 50px; height: 50px; border-radius: 6px; background: #f0f2f5; display: flex; align-items: center; justify-content: center; color: #909399; font-size: 18px; font-weight: 600; }
</style>
