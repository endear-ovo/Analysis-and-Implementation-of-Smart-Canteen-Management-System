import { createWebHistory, createRouter } from 'vue-router'
/* Layout */
import Layout from '@/layout'

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 *                                  // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 *                                  // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 *                                  // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
    noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'                // 设置该路由的图标，对应路径src/assets/icons/svg
    breadcrumb: false               // 如果设置为false，则不会在breadcrumb面包屑中显示
    activeMenu: '/system/user'      // 当路由设置了该属性，则会高亮相对应的侧边栏。
  }
 */

// 公共路由
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue')
      }
    ]
  },
  {
    path: '/login',
    component: () => import('@/views/login'),
    hidden: true
  },
  {
    path: '/register',
    component: () => import('@/views/register'),
    hidden: true
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import('@/views/error/404'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    children: []
  },
  {
    path: '/lock',
    component: () => import('@/views/lock'),
    hidden: true,
    meta: { title: '锁定屏幕' }
  },
  {
    path: '/user',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'profile/:activeTab?',
        component: () => import('@/views/system/user/profile/index'),
        name: 'Profile',
        meta: { title: '个人中心', icon: 'user' }
      }
    ]
  }
]

// 动态路由，基于用户权限动态去加载
export const dynamicRoutes = [
  // 管理后台主页
  {
    path: '/home',
    component: Layout,
    hidden: false,
    roles: ['admin'],
    meta: { title: '主页', icon: 'dashboard' },
    children: [{ path: '', component: () => import('@/views/monitor/server/index'), name: 'AdminDashboard', meta: { title: '主页' } }]
  },
  // 首页（仅顾客可见）
  {
    path: '/index',
    component: Layout,
    hidden: false,
    roles: ['customer'],
    excludeRoles: ['admin'],
    meta: { title: '首页', icon: 'dashboard' },
    children: [{ path: '', component: () => import('@/views/index'), name: 'IndexPage', meta: { title: '首页' } }]
  },
  // ===== 智慧食堂 - 顾客端 =====
  {
    path: '/cart',
    component: Layout,
    hidden: false,
    roles: ['customer'],
    meta: { title: '购物车', icon: 'shopping' },
    children: [{ path: '', component: () => import('@/views/canteen/customer/cart'), name: 'CanteenCart', meta: { title: '购物车' } }]
  },
  {
    path: '/orders',
    component: Layout,
    hidden: false,
    roles: ['customer'],
    meta: { title: '订单中心', icon: 'list' },
    children: [{ path: '', component: () => import('@/views/canteen/customer/orderList'), name: 'CanteenOrders', meta: { title: '订单中心' } }]
  },
  {
    path: '/favorites',
    component: Layout,
    hidden: false,
    roles: ['customer'],
    meta: { title: '我的收藏', icon: 'star' },
    children: [{ path: '', component: () => import('@/views/canteen/customer/favorites'), name: 'CanteenFavorites', meta: { title: '我的收藏' } }]
  },
  {
    path: '/dish/:id',
    component: Layout,
    hidden: true,
    roles: ['customer', 'employee', 'manager'],
    meta: { title: '菜品详情' },
    children: [{ path: '', component: () => import('@/views/canteen/customer/dishDetail'), name: 'CanteenDishDetail', meta: { title: '菜品详情' } }]
  },
  // ===== 智慧食堂 - 员工端 =====
  {
    path: '/staff/orders',
    component: Layout,
    hidden: false,
    roles: ['employee', 'manager'],
    meta: { title: '订单管理', icon: 'job' },
    children: [{ path: '', component: () => import('@/views/canteen/employee/orderManage'), name: 'StaffOrders', meta: { title: '订单管理' } }]
  },
  // ===== 智慧食堂 - 经理端 =====
  // 运营分析
  {
    path: '/canteen/manager/analytics',
    component: Layout,
    hidden: false,
    roles: ['manager'],
    meta: { title: '运营分析', icon: 'chart' },
    children: [{ path: '', component: () => import('@/views/canteen/manager/analytics'), name: 'Analytics', meta: { title: '运营分析' } }]
  },
  // 食堂管理
  {
    path: '/canteen/manager',
    component: Layout,
    hidden: false,
    roles: ['manager'],
    redirect: '/canteen/manager/report',
    children: [
      { path: 'report', component: () => import('@/views/canteen/manager/reportExport'), name: 'ReportExport', meta: { title: '报表导出' } },
      { path: 'status', component: () => import('@/views/canteen/manager/businessStatus'), name: 'BusinessStatus', meta: { title: '运营状态' } },
    ]
  },
  // 菜品管理
  {
    path: '/canteen/manager/dish',
    component: Layout,
    hidden: false,
    roles: ['manager'],
    redirect: '/canteen/manager/dish/info',
    children: [
      { path: 'category', component: () => import('@/views/canteen/manager/categoryManage'), name: 'CategoryManage', meta: { title: '菜品分类' } },
      { path: 'info', component: () => import('@/views/canteen/manager/dishManage'), name: 'DishManage', meta: { title: '菜品信息' } },
      { path: 'material', component: () => import('@/views/canteen/manager/materialManage'), name: 'MaterialManage', meta: { title: '原料管理' } },
    ]
  },
  // 采购库存
  {
    path: '/canteen/manager/purchase',
    component: Layout,
    hidden: false,
    roles: ['manager'],
    redirect: '/canteen/manager/purchase/supplier',
    children: [
      { path: 'supplier', component: () => import('@/views/canteen/manager/supplierManage'), name: 'SupplierManage', meta: { title: '供应商管理' } },
      { path: 'order', component: () => import('@/views/canteen/manager/purchaseOrderManage'), name: 'PurchaseOrderManage', meta: { title: '采购单管理' } },
      { path: 'inventory', component: () => import('@/views/canteen/manager/inventoryManage'), name: 'InventoryManage', meta: { title: '库存管理' } },
    ]
  },
  {
    path: '/system/user-auth',
    component: Layout,
    hidden: true,
    permissions: ['system:user:edit'],
    children: [
      {
        path: 'role/:userId(\\d+)',
        component: () => import('@/views/system/user/authRole'),
        name: 'AuthRole',
        meta: { title: '分配角色', activeMenu: '/system/user' }
      }
    ]
  },
  {
    path: '/system/role-auth',
    component: Layout,
    hidden: true,
    permissions: ['system:role:edit'],
    children: [
      {
        path: 'user/:roleId(\\d+)',
        component: () => import('@/views/system/role/authUser'),
        name: 'AuthUser',
        meta: { title: '分配用户', activeMenu: '/system/role' }
      }
    ]
  },
  {
    path: '/system/dict-data',
    component: Layout,
    hidden: true,
    permissions: ['system:dict:list'],
    children: [
      {
        path: 'index/:dictId(\\d+)',
        component: () => import('@/views/system/dict/data'),
        name: 'Data',
        meta: { title: '字典数据', activeMenu: '/system/dict' }
      }
    ]
  },
  {
    path: '/monitor/job-log',
    component: Layout,
    hidden: true,
    permissions: ['monitor:job:list'],
    children: [
      {
        path: 'index/:jobId(\\d+)',
        component: () => import('@/views/monitor/job/log'),
        name: 'JobLog',
        meta: { title: '调度日志', activeMenu: '/monitor/job' }
      }
    ]
  },
  {
    path: '/tool/gen-edit',
    component: Layout,
    hidden: true,
    permissions: ['tool:gen:edit'],
    children: [
      {
        path: 'index/:tableId(\\d+)',
        component: () => import('@/views/tool/gen/editTable'),
        name: 'GenEdit',
        meta: { title: '修改生成配置', activeMenu: '/tool/gen' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  },
})

export default router
