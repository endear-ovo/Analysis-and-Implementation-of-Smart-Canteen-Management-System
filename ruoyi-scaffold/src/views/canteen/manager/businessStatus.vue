<template>
  <div class="page">
    <h2>运营状态</h2>
    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="营业开关" name="status" />
      <el-tab-pane label="发布通知" name="notice" />
      <el-tab-pane label="窗口管理" name="window" />
    </el-tabs>

    <!-- 营业开关 -->
    <div v-if="activeTab==='status'">
      <el-card style="margin-top:12px">
        <div class="status-row">
          <div>
            <h3>食堂当前状态</h3>
            <el-tag :type="status==='open'?'success':'danger'" size="large" style="font-size:18px;padding:10px 24px;margin:10px 0">
              {{ status==='open' ? '营业中' : '已闭店' }}
            </el-tag>
            <p style="color:#909399;font-size:13px;margin-top:8px">
              {{ status==='open' ? '顾客可以正常浏览菜品、下单' : '顾客端菜品列表为空，无法下单' }}
            </p>
          </div>
          <div>
            <el-switch
              :model-value="status==='open'"
              active-text="营业"
              inactive-text="闭店"
              inline-prompt
              size="large"
              @change="toggleStatus"
              style="--el-switch-on-color:#67c23a;--el-switch-off-color:#f56c6c"
            />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 发布通知 -->
    <div v-if="activeTab==='notice'" style="margin-top:12px">
      <el-card style="margin-bottom:16px">
        <template #header><span style="font-weight:600">发布新通知</span></template>
        <el-form label-width="60px">
          <el-form-item label="标题">
            <el-input v-model="noticeForm.title" placeholder="请输入通知标题" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="noticeForm.content" type="textarea" :rows="4" placeholder="请输入通知内容" maxlength="500" show-word-limit />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="doPublish" :loading="publishing">发布通知</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card>
        <template #header><span style="font-weight:600">已发布通知</span><span style="color:#909399;font-size:12px;margin-left:8px">（共 {{ noticeList.length }} 条）</span></template>
        <el-empty v-if="noticeList.length===0" description="暂无通知" :image-size="60" />
        <div v-for="n in noticeList" :key="n.noticeId" class="notice-item">
          <div class="notice-title">{{ n.noticeTitle }}</div>
          <div class="notice-content">{{ n.noticeContent }}</div>
          <div class="notice-time">
            <span>{{ n.createTime }}</span>
            <el-button size="small" type="danger" link @click="delNotice(n.noticeId)">删除</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 窗口管理 -->
    <div v-if="activeTab==='window'" style="margin-top:12px">
      <el-button type="primary" @click="showAddWindow">新增窗口</el-button>
      <el-table :data="windowList" border stripe style="margin-top:12px">
        <el-table-column prop="windowNo" label="窗口编号" />
        <el-table-column prop="maxLoad" label="最大负载" />
        <el-table-column prop="currentLoad" label="当前负载" />
        <el-table-column label="状态" width="100">
          <template #default="{row}">
            <el-switch :model-value="row.status==='1'" @change="v=>updateWindowRow({...row,status:v?'1':'0'})" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{row}">
            <el-button size="small" @click="showEditWindow(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteWindowRow(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="windowVisible" :title="windowIsEdit?'编辑窗口':'新增窗口'" width="420px">
        <el-form :model="windowForm" label-width="100px">
          <el-form-item label="窗口编号"><el-input v-model="windowForm.windowNo" /></el-form-item>
          <el-form-item label="最大负载"><el-input-number v-model="windowForm.maxLoad" :min="1" :max="100" /></el-form-item>
          <el-form-item label="启用状态"><el-switch v-model="windowForm.status" active-value="1" inactive-value="0" /></el-form-item>
        </el-form>
        <template #footer><el-button @click="windowVisible=false">取消</el-button><el-button type="primary" @click="saveWindow">保存</el-button></template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { getBusinessStatus, setBusinessStatus, getNoticeList, publishNotice, deleteNotice, getWindowList, addWindow, updateWindow, deleteWindow } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('status')
const status = ref('open')

// ===== 营业状态 =====
async function loadStatus() {
  try { const res = await getBusinessStatus(); status.value = res.data || 'open' } catch(e) {}
}
loadStatus()

async function toggleStatus(val) {
  const newStatus = val ? 'open' : 'closed'
  try { await setBusinessStatus(newStatus); status.value = newStatus; ElMessage.success(newStatus==='open'?'已开业':'已闭店') }
  catch(e) { ElMessage.error('切换失败') }
}

// ===== 通知管理 =====
const noticeForm = reactive({ title: '', content: '' })
const noticeList = ref([])
const publishing = ref(false)

async function loadNotices() {
  try { noticeList.value = (await getNoticeList()).rows || [] } catch(e) {}
}

async function doPublish() {
  if (!noticeForm.title.trim()) { ElMessage.warning('请输入标题'); return }
  if (!noticeForm.content.trim()) { ElMessage.warning('请输入内容'); return }
  publishing.value = true
  try {
    await publishNotice({ noticeTitle: noticeForm.title, noticeContent: noticeForm.content })
    ElMessage.success('通知已发布')
    noticeForm.title = ''
    noticeForm.content = ''
    loadNotices()
  } catch(e) {} finally { publishing.value = false }
}

async function delNotice(id) {
  try { await ElMessageBox.confirm('确定删除这条通知？', '提示', { type: 'warning' }); await deleteNotice(id); ElMessage.success('已删除'); loadNotices() } catch(e) {}
}

// ===== 窗口管理 =====
const windowList = ref([])
const windowVisible = ref(false), windowIsEdit = ref(false)
const windowForm = reactive({ id: null, windowNo: '', maxLoad: 10, currentLoad: 0, status: '1' })

async function loadWindows() { try { windowList.value = (await getWindowList()).rows || [] } catch(e) {} }

function resetWindowForm() { windowForm.id = null; windowForm.windowNo = ''; windowForm.maxLoad = 10; windowForm.status = '1' }
function showAddWindow() { resetWindowForm(); windowIsEdit.value = false; windowVisible.value = true }
function showEditWindow(row) { Object.assign(windowForm, row); windowIsEdit.value = true; windowVisible.value = true }

async function saveWindow() {
  try {
    if (windowIsEdit.value) { await updateWindow({...windowForm}); ElMessage.success('已更新') }
    else { await addWindow({...windowForm}); ElMessage.success('已新增') }
    windowVisible.value = false; loadWindows()
  } catch(e) {}
}

async function deleteWindowRow(id) {
  try { await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }); await deleteWindow(id); ElMessage.success('已删除'); loadWindows() } catch(e) {}
}

async function updateWindowRow(row) { try { await updateWindow(row); loadWindows() } catch(e) {} }

function onTabChange(tab) {
  if (tab === 'notice' && noticeList.value.length === 0) loadNotices()
  if (tab === 'window' && windowList.value.length === 0) loadWindows()
}
</script>

<style scoped>
.page { max-width: 900px; margin: 0 auto; padding: 20px; }
.status-row { display: flex; justify-content: space-between; align-items: center; }
.notice-item { padding: 12px 0; border-bottom: 1px solid #ebeef5; }
.notice-item:last-child { border-bottom: none; }
.notice-title { font-weight: 600; font-size: 15px; color: #303133; margin-bottom: 6px; }
.notice-content { font-size: 14px; color: #606266; margin-bottom: 6px; line-height: 1.6; white-space: pre-wrap; }
.notice-time { font-size: 12px; color: #c0c4cc; display: flex; justify-content: space-between; align-items: center; }
</style>
