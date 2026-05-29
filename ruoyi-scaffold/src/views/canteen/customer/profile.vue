<template>
  <div class="profile-page"><h2>个人管理</h2>
    <el-tabs>
      <el-tab-pane label="账户信息">
        <el-form :model="form" label-width="100px" style="max-width:500px">
          <el-form-item label="口味偏好">
            <el-checkbox-group v-model="form.tastes">
              <el-checkbox label="辣">辣</el-checkbox>
              <el-checkbox label="清淡">清淡</el-checkbox>
              <el-checkbox label="甜">甜</el-checkbox>
              <el-checkbox label="酸">酸</el-checkbox>
              <el-checkbox label="咸">咸</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="form.gender">
              <el-radio value="0">男</el-radio>
              <el-radio value="1">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="联系方式"><el-input v-model="form.phone"/></el-form-item>
          <el-form-item><el-button type="primary" @click="saveProfile">保存修改</el-button></el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="账户安全">
        <el-form :model="pwdForm" label-width="100px" style="max-width:500px">
          <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password/></el-form-item>
          <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password/></el-form-item>
          <el-form-item label="确认密码"><el-input v-model="pwdForm.confirmPassword" type="password" show-password/></el-form-item>
          <el-form-item><el-button type="primary" @click="changePassword">修改密码</el-button></el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="账户注销">
        <div style="padding:20px">
          <el-alert title="注销账户后，所有个人数据将被清除，此操作不可恢复" type="error" show-icon :closable="false"/>
          <el-button type="danger" style="margin-top:20px" @click="deleteAccount">确认注销</el-button>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { saveTastes, getTastes } from '@/api/canteen'
import { updateUserPwd, deleteAccount as doDelete } from '@/api/canteen'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const form = ref({ tastes: [], gender: '0', phone: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

onMounted(async () => {
  try { form.value.tastes = (await getTastes()).data || [] } catch (e) {}
})

const saveProfile = async () => {
  try { await saveTastes(form.value.tastes); ElMessage.success('口味偏好已保存') } catch (e) { ElMessage.error('保存失败') }
}

const changePassword = async () => {
  if (!pwdForm.value.oldPassword) { ElMessage.error('请输入原密码'); return }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) { ElMessage.error('两次密码不一致'); return }
  if (pwdForm.value.newPassword.length < 5) { ElMessage.error('密码长度至少5位'); return }
  try {
    await updateUserPwd(pwdForm.value.oldPassword, pwdForm.value.newPassword)
    ElMessage.success('密码修改成功')
    pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (e) { ElMessage.error('修改失败，请检查原密码是否正确') }
}

const deleteAccount = async () => {
  try {
    await ElMessageBox.confirm('注销后所有数据将被清除，不可恢复！', '最后确认', { type: 'error', confirmButtonText: '确定注销' })
    await doDelete()
    ElMessage.success('账户已注销')
    router.push('/login')
  } catch (e) {}
}
</script>

<style scoped>
.profile-page { padding: 20px; max-width: 800px; margin: 0 auto; }
</style>
