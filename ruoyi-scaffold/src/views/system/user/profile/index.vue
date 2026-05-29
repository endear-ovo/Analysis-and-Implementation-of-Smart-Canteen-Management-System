<template>
   <div class="app-container">
      <el-row :gutter="20">
         <el-col :span="6" :xs="24">
            <el-card class="box-card">
               <template v-slot:header>
                 <div class="clearfix">
                   <span>个人信息</span>
                 </div>
               </template>
               <div>
                  <div class="text-center">
                     <userAvatar />
                  </div>
                  <ul class="list-group list-group-striped">
                     <li class="list-group-item">
                        <svg-icon icon-class="user" />用户名称
                        <div class="pull-right">{{ state.user.userName }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="phone" />手机号码
                        <div class="pull-right">{{ state.user.phonenumber }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="email" />用户邮箱
                        <div class="pull-right">{{ state.user.email }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="peoples" />所属角色
                        <div class="pull-right">{{ state.roleGroup }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="date" />创建日期
                        <div class="pull-right">{{ state.user.createTime }}</div>
                     </li>
                  </ul>
               </div>
            </el-card>
         </el-col>
         <el-col :span="18" :xs="24">
            <el-card>
               <template v-slot:header>
                 <div class="clearfix">
                   <span>基本资料</span>
                 </div>
               </template>
               <el-tabs v-model="selectedTab">
                  <el-tab-pane label="基本资料" name="userinfo">
                     <userInfo :user="state.user" />
                  </el-tab-pane>
                  <el-tab-pane label="修改密码" name="resetPwd">
                     <resetPwd />
                  </el-tab-pane>
                  <el-tab-pane label="口味偏好" name="tastePref">
                     <div style="padding:10px">
                        <p style="color:#606266;margin-bottom:12px">设置您的口味偏好，帮助我们为您精准推荐菜品</p>
                        <el-checkbox-group v-model="tastes" @change="saveTastes">
                          <el-checkbox label="辣">🌶️ 辣</el-checkbox>
                          <el-checkbox label="甜">🍬 甜</el-checkbox>
                          <el-checkbox label="酸">🍋 酸</el-checkbox>
                          <el-checkbox label="咸">🧂 咸</el-checkbox>
                          <el-checkbox label="清淡">🌿 清淡</el-checkbox>
                        </el-checkbox-group>
                     </div>
                  </el-tab-pane>
                  <el-tab-pane label="账户注销" name="deleteAccount">
                     <div style="padding:20px">
                        <el-alert title="注销后所有个人数据将被永久清除，此操作不可恢复" type="error" show-icon :closable="false"/>
                        <el-button type="danger" style="margin-top:16px" @click="handleDeleteAccount">确认注销账户</el-button>
                     </div>
                  </el-tab-pane>
               </el-tabs>
            </el-card>
         </el-col>
      </el-row>
   </div>
</template>

<script setup name="Profile">
import userAvatar from "./userAvatar"
import userInfo from "./userInfo"
import resetPwd from "./resetPwd"
import { getUserProfile } from "@/api/system/user"
import { getTastes, saveTastes as saveTastesApi, deleteAccount } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const selectedTab = ref("userinfo")
const tastes = ref([])
const state = reactive({
  user: {},
  roleGroup: {},
  postGroup: {}
})

const loadTastes = async () => {
  try { tastes.value = (await getTastes()).data || [] } catch (e) {}
}
loadTastes()

const saveTastes = async () => {
  try { await saveTastesApi(tastes.value); ElMessage.success('口味偏好已保存') } catch (e) {}
}

const handleDeleteAccount = async () => {
  try {
    await ElMessageBox.confirm('注销后所有数据将被清除，不可恢复！确定继续？', '最后确认', { type: 'error', confirmButtonText: '确定注销' })
    await deleteAccount()
    ElMessage.success('账户已注销')
    router.push('/login')
  } catch (e) {}
}

function getUser() {
  getUserProfile().then(response => {
    state.user = response.data
    state.roleGroup = response.roleGroup
    state.postGroup = response.postGroup
  })
}

onMounted(() => {
  const activeTab = route.params && route.params.activeTab
  if (activeTab) {
    selectedTab.value = activeTab
  }
  getUser()
})
</script>
