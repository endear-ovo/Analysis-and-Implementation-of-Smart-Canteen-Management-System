<template>
  <div class="admin-page">
    <h2>系统主页</h2>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="16">
        <el-card shadow="never">
          <template #header><span style="font-weight:600">欢迎使用智慧食堂管理系统</span></template>
          <p style="color:#606266;line-height:2;font-size:14px">
            本系统包含以下功能模块：
          </p>
          <el-row :gutter="16">
            <el-col :span="12" v-for="m in modules" :key="m.title" style="margin-bottom:12px">
              <div class="module-card" @click="$router.push(m.path)">
                <span class="module-icon">{{ m.icon }}</span>
                <div>
                  <div class="module-title">{{ m.title }}</div>
                  <div class="module-desc">{{ m.desc }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" style="margin-bottom:16px">
          <template #header><span style="font-weight:600">快捷入口</span></template>
          <div class="quick-links">
            <div class="quick-link" @click="$router.push('/system/user')">👤 用户管理</div>
            <div class="quick-link" @click="$router.push('/system/role')">🔑 角色管理</div>
            <div class="quick-link" @click="$router.push('/monitor/online')">🌐 在线用户</div>
            <div class="quick-link" @click="$router.push('/monitor/operlog')">📝 操作日志</div>
            <div class="quick-link" @click="$router.push('/monitor/logininfor')">🔐 登录日志</div>
            <div class="quick-link" @click="$router.push('/system/notice')">📢 通知公告</div>
          </div>
        </el-card>
        <el-card shadow="never">
          <template #header><span style="font-weight:600">系统信息</span></template>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="系统版本">RuoYi v3.9.2</el-descriptions-item>
            <el-descriptions-item label="Spring Boot">4.0.3</el-descriptions-item>
            <el-descriptions-item label="Java 版本">26</el-descriptions-item>
            <el-descriptions-item label="数据库">MySQL 8.0</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
const modules = [
  { icon: '👤', title: '用户管理', desc: '管理系统用户、分配角色权限', path: '/system/user' },
  { icon: '🔑', title: '角色管理', desc: '管理角色及菜单权限分配', path: '/system/role' },
  { icon: '🌐', title: '在线用户', desc: '查看在线用户、强制下线', path: '/monitor/online' },
  { icon: '📝', title: '操作日志', desc: '查看系统操作记录', path: '/monitor/operlog' },
  { icon: '🔐', title: '登录日志', desc: '查看用户登录记录', path: '/monitor/logininfor' },
  { icon: '📢', title: '通知公告', desc: '发布系统通知公告', path: '/system/notice' },
]
</script>

<style scoped>
.admin-page { max-width: 1100px; margin: 0 auto; padding: 20px; }
.module-card { display: flex; align-items: center; gap: 12px; padding: 14px; background: #f5f7fa; border-radius: 8px; cursor: pointer; transition: background .2s; }
.module-card:hover { background: #ecf5ff; }
.module-icon { font-size: 24px; }
.module-title { font-size: 15px; font-weight: 600; color: #303133; }
.module-desc { font-size: 12px; color: #909399; margin-top: 2px; }
.quick-links { display: flex; flex-wrap: wrap; gap: 8px; }
.quick-link { padding: 10px 16px; background: #f5f7fa; border-radius: 8px; cursor: pointer; font-size: 14px; transition: background .2s; }
.quick-link:hover { background: #ecf5ff; }
</style>
