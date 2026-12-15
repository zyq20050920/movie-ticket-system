function pad(value) {
  return String(value).padStart(2, '0')
}

export function parseDateTime(value) {
  if (!value) {
    return null
  }
  const date = new Date(String(value).replace(' ', 'T'))
  return Number.isNaN(date.getTime()) ? null : date
}

export function formatDuration(minutes) {
  const value = Number(minutes)
  if (!Number.isFinite(value) || value <= 0) {
    return '—'
  }
  const hours = Math.floor(value / 60)
  const remaining = value % 60
  if (hours === 0) {
    return `${remaining}分钟`
  }
  return remaining === 0 ? `${hours}小时` : `${hours}小时${remaining}分`
}

export function formatDateTime(value) {
  const date = parseDateTime(value)
  if (!date) {
    return '—'
  }
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function formatMonthDay(value) {
  const date = parseDateTime(value)
  if (!date) {
    return '—'
  }
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

export function formatWeekday(value) {
  const date = parseDateTime(value)
  if (!date) {
    return ''
  }
  return `周${['日', '一', '二', '三', '四', '五', '六'][date.getDay()]}`
}

export function formatTime(value) {
  const date = parseDateTime(value)
  if (!date) {
    return '—'
  }
  return `${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function formatPrice(value) {
  const price = Number(value)
  return Number.isFinite(price) ? `¥${price.toFixed(2)}` : '—'
}

export function formatSeatLabel(rowNo, colNo) {
  return `${rowNo}排${colNo}列`
}

export function formatTimeRange(startTime, endTime) {
  return `${formatTime(startTime)} - ${formatTime(endTime)}`
}

export function orderStatusLabel(status) {
  if (status === 'PENDING_PAYMENT') {
    return '待支付'
  }
  if (status === 'PAID') {
    return '已支付 · 已出票'
  }
  if (status === 'CANCELLED') {
    return '已取消'
  }
  if (status === 'REFUNDED') {
    return '已退款'
  }
  return '未知状态'
}

export function orderStatusClass(status) {
  if (status === 'PENDING_PAYMENT') {
    return 'is-pending'
  }
  if (status === 'PAID') {
    return 'is-paid'
  }
  if (status === 'CANCELLED') {
    return 'is-cancelled'
  }
  if (status === 'REFUNDED') {
    return 'is-refunded'
  }
  return 'is-cancelled'
}

export function userRoleLabel(role) {
  return role === 'ADMIN' ? '管理员' : '普通用户'
}

export function userStatusLabel(status) {
  return status === 'ACTIVE' ? '启用' : '已禁用'
}

export function toDateTimeInputValue(value) {
  if (!value) {
    return ''
  }
  const raw = String(value).replace('T', ' ')
  if (raw.length >= 19) {
    return raw.slice(0, 19)
  }
  return raw.length === 16 ? `${raw}:00` : raw
}

export function toApiDateTimeValue(value) {
  if (!value) {
    return ''
  }
  const raw = String(value).trim().replace(' ', 'T')
  if (raw.length >= 19) {
    return raw.slice(0, 19)
  }
  return raw.length === 16 ? `${raw}:00` : raw
}

export function movieStatusClass(status) {
  if (status === '热映') {
    return 'is-now'
  }
  if (status === '即将上映') {
    return 'is-soon'
  }
  return 'is-offline'
}

export function showtimeStatusLabel(status) {
  if (status === 'ON_SALE') {
    return '售票中'
  }
  if (status === 'SOLD_OUT') {
    return '已售罄'
  }
  if (status === 'CANCELLED') {
    return '已取消'
  }
  return '未知状态'
}

export function showtimeStatusTagType(status) {
  if (status === 'ON_SALE') {
    return 'success'
  }
  if (status === 'SOLD_OUT') {
    return 'warning'
  }
  return 'info'
}

export function hallTypeTagType(type) {
  if (type === 'IMAX') {
    return 'warning'
  }
  if (type === '杜比') {
    return 'success'
  }
  return 'info'
}
