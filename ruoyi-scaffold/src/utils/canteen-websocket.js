import { ElNotification } from 'element-plus'
import { addCanteenNotice } from '@/store/modules/canteenNotice'
import { pollNotifications } from '@/api/canteen'

let socket = null
let reconnectTimer = null
let pollTimer = null
let currentUserId = null
let reconnectDelay = 5000

export function connectCanteenSocket(userId) {
  if (!userId) return
  currentUserId = userId

  // 已连接且userId相同则不重连
  if (socket && (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING)) return
  disconnectCanteenSocket()

  const url = `ws://localhost:8080/ws/canteen?userId=${userId}`
  socket = new WebSocket(url)

  socket.onopen = () => {
    console.log('[CanteenWS] 已连接 userId=' + userId)
    reconnectDelay = 5000
  }

  socket.onmessage = (event) => {
    handleMessage(event.data)
  }

  socket.onclose = () => {
    socket = null
    reconnectTimer = setTimeout(() => {
      if (currentUserId) connectCanteenSocket(currentUserId)
    }, reconnectDelay)
    reconnectDelay = Math.min(reconnectDelay * 1.5, 30000)
  }

  socket.onerror = () => {
    socket = null
  }

  // 同时启动轮询作为兜底
  startPolling()
}

function handleMessage(raw) {
  try {
    const msg = JSON.parse(raw)
    dispatchNotification(msg)
  } catch(e) {}
}

function dispatchNotification(msg) {
  if (msg.type === 'pickup_notify') {
    const text = `订单 ${msg.data.orderNo} 已出餐！请到【${msg.data.windowNo}】窗口取餐`
    addCanteenNotice({ title: '取餐通知', content: text, type: 'pickup' })
    ElNotification({ title: '取餐通知', message: text + '，取餐码：' + msg.data.pickupCode, type: 'success', duration: 8000 })
  } else if (msg.type === 'order_completed') {
    const text = `订单 ${msg.data.orderNo} 已完成，感谢您的光临！`
    addCanteenNotice({ title: '取餐完成', content: text, type: 'completed' })
    ElNotification({ title: '取餐完成', message: text, type: 'info', duration: 5000 })
  }
}

// 轮询获取通知(每5秒)
function startPolling() {
  if (pollTimer) return
  pollTimer = setInterval(async () => {
    try {
      const res = await pollNotifications()
      const messages = res.data || []
      messages.forEach(msg => dispatchNotification(msg))
    } catch(e) {}
  }, 5000)
}

export function disconnectCanteenSocket() {
  if (reconnectTimer) { clearTimeout(reconnectTimer); reconnectTimer = null }
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
  if (socket) {
    socket.onclose = null
    socket.close()
    socket = null
  }
}
