import request from '@/utils/request'

// ===== 顾客端 =====
export function getDishList(params) { return request({ url: '/canteen/customer/dish/list', method: 'get', params }) }
export function getDishDetail(id) { return request({ url: '/canteen/customer/dish/' + id, method: 'get' }) }
export function getHotDishes(limit) { return request({ url: '/canteen/customer/dish/hot', method: 'get', params: { limit } }) }
export function getRecommendDishes() { return request({ url: '/canteen/customer/dish/recommend', method: 'get' }) }
export function createOrder(data) { return request({ url: '/canteen/customer/order/create', method: 'post', data }) }
export function payOrder(orderId) { return request({ url: '/canteen/customer/order/pay/' + orderId, method: 'post' }) }
export function cancelOrder(orderId) { return request({ url: '/canteen/customer/order/cancel/' + orderId, method: 'post' }) }
export function getOrderList(params) { return request({ url: '/canteen/customer/order/list', method: 'get', params }) }
export function getOrderDetail(id) { return request({ url: '/canteen/customer/order/' + id, method: 'get' }) }
export function submitReview(data) { return request({ url: '/canteen/customer/review/submit', method: 'post', data }) }
export function getFavoriteList(params) { return request({ url: '/canteen/customer/favorite/list', method: 'get', params }) }
export function addFavorite(dishId) { return request({ url: '/canteen/customer/favorite/add/' + dishId, method: 'post' }) }
export function removeFavorite(dishId) { return request({ url: '/canteen/customer/favorite/remove/' + dishId, method: 'post' }) }
export function getTastes() { return request({ url: '/canteen/customer/taste/list', method: 'get' }) }
export function saveTastes(data) { return request({ url: '/canteen/customer/taste/save', method: 'post', data }) }
export function updateUserPwd(oldPwd, newPwd) { return request({ url: '/canteen/customer/updatePwd', method: 'post', data: { oldPassword: oldPwd, newPassword: newPwd } }) }
export function deleteAccount() { return request({ url: '/canteen/customer/deleteAccount', method: 'post' }) }

// ===== 员工端 =====
export function getPendingOrders(params) { return request({ url: '/canteen/employee/order/pending', method: 'get', params }) }
export function getPreparedOrders(params) { return request({ url: '/canteen/employee/order/prepared', method: 'get', params }) }
export function searchOrdersByPhone(phone) { return request({ url: '/canteen/employee/order/search', method: 'get', params: { phone } }) }
export function getAllOrders(params) { return request({ url: '/canteen/employee/order/all', method: 'get', params }) }
export function getEmployeeOrderDetail(id) { return request({ url: '/canteen/employee/order/' + id, method: 'get' }) }
export function prepareOrder(orderId) { return request({ url: '/canteen/employee/order/prepare/' + orderId, method: 'post' }) }
export function verifyPickup(orderId, pickupCode) { return request({ url: '/canteen/employee/order/verify/' + orderId, method: 'post', data: { pickupCode } }) }

// ===== 经理端 =====
// 窗口
export function getWindowList(params) { return request({ url: '/canteen/manager/window/list', method: 'get', params }) }
export function getWindowDetail(id) { return request({ url: '/canteen/manager/window/' + id, method: 'get' }) }
export function addWindow(data) { return request({ url: '/canteen/manager/window', method: 'post', data }) }
export function updateWindow(data) { return request({ url: '/canteen/manager/window', method: 'put', data }) }
export function deleteWindow(id) { return request({ url: '/canteen/manager/window/' + id, method: 'delete' }) }

// 经营状态
export function getBusinessStatus() { return request({ url: '/canteen/manager/businessStatus', method: 'get' }) }
export function setBusinessStatus(status) { return request({ url: '/canteen/manager/businessStatus', method: 'post', data: { status } }) }

// 分类
export function getCategoryList() { return request({ url: '/canteen/manager/category/list', method: 'get' }) }
export function addCategory(data) { return request({ url: '/canteen/manager/category', method: 'post', data }) }
export function updateCategory(data) { return request({ url: '/canteen/manager/category', method: 'put', data }) }
export function deleteCategory(id) { return request({ url: '/canteen/manager/category/' + id, method: 'delete' }) }

// 菜品管理
export function getManagerDishList(params) { return request({ url: '/canteen/manager/dish/list', method: 'get', params }) }
export function getManagerDishDetail(id) { return request({ url: '/canteen/manager/dish/' + id, method: 'get' }) }
export function addDish(data) { return request({ url: '/canteen/manager/dish', method: 'post', data }) }
export function updateDish(data) { return request({ url: '/canteen/manager/dish', method: 'put', data }) }
export function deleteDish(id) { return request({ url: '/canteen/manager/dish/' + id, method: 'delete' }) }

// 菜品原料
export function addDishMaterial(data) { return request({ url: '/canteen/manager/dishMaterial', method: 'post', data }) }
export function updateDishMaterial(data) { return request({ url: '/canteen/manager/dishMaterial', method: 'put', data }) }
export function deleteDishMaterial(id) { return request({ url: '/canteen/manager/dishMaterial/' + id, method: 'delete' }) }

// 原料
export function getMaterialList(params) { return request({ url: '/canteen/manager/material/list', method: 'get', params }) }
export function addMaterial(data) { return request({ url: '/canteen/manager/material', method: 'post', data }) }
export function updateMaterial(data) { return request({ url: '/canteen/manager/material', method: 'put', data }) }
export function deleteMaterial(id) { return request({ url: '/canteen/manager/material/' + id, method: 'delete' }) }

// 供应商
export function getSupplierList(params) { return request({ url: '/canteen/manager/supplier/list', method: 'get', params }) }
export function addSupplier(data) { return request({ url: '/canteen/manager/supplier', method: 'post', data }) }
export function updateSupplier(data) { return request({ url: '/canteen/manager/supplier', method: 'put', data }) }
export function deleteSupplier(id) { return request({ url: '/canteen/manager/supplier/' + id, method: 'delete' }) }

// 采购
export function getPurchaseList(params) { return request({ url: '/canteen/manager/purchase/list', method: 'get', params }) }
export function getPurchaseDetail(id) { return request({ url: '/canteen/manager/purchase/' + id, method: 'get' }) }
export function addPurchase(data) { return request({ url: '/canteen/manager/purchase', method: 'post', data }) }
export function updatePurchase(data) { return request({ url: '/canteen/manager/purchase', method: 'put', data }) }
export function deletePurchase(id) { return request({ url: '/canteen/manager/purchase/' + id, method: 'delete' }) }
export function auditPurchase(id, data) { return request({ url: '/canteen/manager/purchase/audit/' + id, method: 'post', data }) }
export function stockInPurchase(id) { return request({ url: '/canteen/manager/purchase/stockIn/' + id, method: 'post' }) }

// 库存
export function getInventoryList(params) { return request({ url: '/canteen/manager/inventory/list', method: 'get', params }) }
export function updateStock(data) { return request({ url: '/canteen/manager/inventory/stock', method: 'put', data }) }
export function updateThreshold(data) { return request({ url: '/canteen/manager/inventory/threshold', method: 'put', data }) }
export function getLowStockList() { return request({ url: '/canteen/manager/inventory/lowStock', method: 'get' }) }

// 经营分析
export function getSalesTrend(period) { return request({ url: '/canteen/manager/analysis/salesTrend', method: 'get', params: { period } }) }
export function getTopDishes(limit) { return request({ url: '/canteen/manager/analysis/topDishes', method: 'get', params: { limit } }) }
export function getSalesPrediction(days) { return request({ url: '/canteen/manager/analysis/salesPrediction', method: 'get', params: { days } }) }
export function getWindowEfficiency() { return request({ url: '/canteen/manager/analysis/windowEfficiency', method: 'get' }) }
export function getReviewAnalysis(dishId) { return request({ url: '/canteen/manager/analysis/reviewAnalysis', method: 'get', params: { dishId } }) }
export function pollNotifications() { return request({ url: '/canteen/customer/notification/poll', method: 'get' }) }

// 公告通知
export function getNoticeList(params) { return request({ url: '/canteen/manager/notice/list', method: 'get', params }) }
export function publishNotice(data) { return request({ url: '/canteen/manager/notice/publish', method: 'post', data }) }
export function deleteNotice(ids) { return request({ url: '/canteen/manager/notice/' + ids, method: 'delete' }) }
