import { reactive } from 'vue'

// 使用独立响应式对象，不依赖 Pinia 上下文
const state = reactive({
  noticeList: [],
  unreadCount: 0
})

export function addCanteenNotice(notice) {
  state.noticeList.unshift({
    id: Date.now(),
    title: notice.title,
    content: notice.content,
    type: notice.type || 'canteen',
    time: notice.time || new Date().toLocaleString(),
    isRead: false
  })
  state.unreadCount++
}

export function markCanteenRead(id) {
  const item = state.noticeList.find(n => n.id === id)
  if (item && !item.isRead) {
    item.isRead = true
    state.unreadCount = Math.max(0, state.unreadCount - 1)
  }
}

export function markCanteenAllRead() {
  state.noticeList.forEach(n => { n.isRead = true })
  state.unreadCount = 0
}

export function useCanteenNoticeState() {
  return state
}
