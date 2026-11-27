/**
 * 将 Quartz 6 位 Cron（秒 分 时 日 月 周）转成中文描述。
 * 例：0 * * * * ? → 每分钟的第 0 秒执行一次
 */

const WEEK_MAP: Record<string, string> = {
  SUN: '周日',
  MON: '周一',
  TUE: '周二',
  WED: '周三',
  THU: '周四',
  FRI: '周五',
  SAT: '周六',
  '1': '周日',
  '2': '周一',
  '3': '周二',
  '4': '周三',
  '5': '周四',
  '6': '周五',
  '7': '周六',
}

function weekLabel(v: string): string {
  const key = v.trim().toUpperCase()
  return WEEK_MAP[key] || v
}

function joinPoints(values: string[], unit: string): string {
  return values.map((v) => `${v}${unit}`).join('、')
}

type PartKind = 'every' | 'unset' | 'interval' | 'range' | 'points' | 'raw'

interface ParsedPart {
  kind: PartKind
  start?: number
  step?: number
  from?: number
  to?: number
  points?: string[]
  raw?: string
}

function parsePart(part: string): ParsedPart {
  const p = (part || '').trim()
  if (!p || p === '*') return { kind: 'every' }
  if (p === '?') return { kind: 'unset' }
  if (p.includes('/')) {
    const [a, b] = p.split('/')
    const start = a === '*' || a === '' ? 0 : Number(a)
    const step = Number(b)
    return { kind: 'interval', start: Number.isFinite(start) ? start : 0, step: Number.isFinite(step) ? step : 1 }
  }
  if (p.includes('-') && !p.includes(',')) {
    const [a, b] = p.split('-')
    return { kind: 'range', from: Number(a), to: Number(b) }
  }
  if (p.includes(',') || /^\d+$/.test(p) || /^[A-Za-z]+$/.test(p)) {
    return { kind: 'points', points: p.split(',').map((x) => x.trim()).filter(Boolean) }
  }
  return { kind: 'raw', raw: p }
}

function describeSec(p: ParsedPart): string {
  if (p.kind === 'every') return '每一秒'
  if (p.kind === 'interval') return `从第 ${p.start} 秒起每隔 ${p.step} 秒`
  if (p.kind === 'range') return `在 ${p.from}-${p.to} 秒`
  if (p.kind === 'points') {
    if (p.points!.length === 1) return `在第 ${p.points![0]} 秒`
    return `在第 ${p.points!.join('、')} 秒`
  }
  return p.raw || ''
}

function describeMin(p: ParsedPart): string {
  if (p.kind === 'every') return '每分钟'
  if (p.kind === 'interval') {
    if (p.start === 0) return `每隔 ${p.step} 分钟`
    return `从第 ${p.start} 分起每隔 ${p.step} 分钟`
  }
  if (p.kind === 'range') return `在 ${p.from}-${p.to} 分`
  if (p.kind === 'points') {
    if (p.points!.length === 1) return `在第 ${p.points![0]} 分`
    return `在第 ${p.points!.join('、')} 分`
  }
  return p.raw || ''
}

function describeHour(p: ParsedPart): string {
  if (p.kind === 'every') return '每小时'
  if (p.kind === 'interval') {
    if (p.start === 0) return `每隔 ${p.step} 小时`
    return `从 ${p.start} 点起每隔 ${p.step} 小时`
  }
  if (p.kind === 'range') return `在 ${p.from}-${p.to} 点`
  if (p.kind === 'points') {
    if (p.points!.length === 1) return `在 ${p.points![0]} 点`
    return `在 ${joinPoints(p.points!, '点')}`
  }
  return p.raw || ''
}

function describeDay(p: ParsedPart): string {
  if (p.kind === 'every') return '每天'
  if (p.kind === 'unset') return ''
  if (p.kind === 'interval') return `从 ${p.start} 号起每隔 ${p.step} 天`
  if (p.kind === 'range') return `每月 ${p.from}-${p.to} 号`
  if (p.kind === 'points') {
    if (p.points!.length === 1) return `每月 ${p.points![0]} 号`
    return `每月 ${p.points!.join('、')} 号`
  }
  return p.raw || ''
}

function describeMonth(p: ParsedPart): string {
  if (p.kind === 'every') return ''
  if (p.kind === 'interval') return `从 ${p.start} 月起每隔 ${p.step} 个月`
  if (p.kind === 'range') return `${p.from}-${p.to} 月`
  if (p.kind === 'points') {
    if (p.points!.length === 1) return `${p.points![0]} 月`
    return `${p.points!.join('、')} 月`
  }
  return p.raw || ''
}

function describeWeek(p: ParsedPart): string {
  if (p.kind === 'every') return '每周'
  if (p.kind === 'unset') return ''
  if (p.kind === 'points') {
    const labels = p.points!.map(weekLabel)
    if (labels.length === 1) return `每${labels[0]}`
    return `在${labels.join('、')}`
  }
  if (p.kind === 'range') return `每周 ${weekLabel(String(p.from))}-${weekLabel(String(p.to))}`
  return p.raw || ''
}

/** 常见表达式快捷描述 */
const PRESET_DESC: Record<string, string> = {
  '0 * * * * ?': '每分钟的第 0 秒执行一次',
  '0 */5 * * * ?': '每隔 5 分钟执行一次（整分第 0 秒）',
  '0 */10 * * * ?': '每隔 10 分钟执行一次（整分第 0 秒）',
  '0 */30 * * * ?': '每隔 30 分钟执行一次（整分第 0 秒）',
  '0 0 * * * ?': '每小时整点执行一次',
  '0 0 0 * * ?': '每天 0 点执行一次',
  '0 0 2 * * ?': '每天 2 点执行一次',
  '0 0 8 * * ?': '每天 8 点执行一次',
  '0 0 12 * * ?': '每天 12 点执行一次',
  '0 0 18 * * ?': '每天 18 点执行一次',
  '0 0 9 ? * MON': '每周一 9 点执行一次',
  '0 0 0 1 * ?': '每月 1 号 0 点执行一次',
}

export function describeCron(cron?: string | null): string {
  const expr = (cron || '').trim()
  if (!expr) return ''
  if (PRESET_DESC[expr]) return PRESET_DESC[expr]

  const parts = expr.split(/\s+/)
  if (parts.length < 6) return '表达式格式不正确（需 6 位：秒 分 时 日 月 周）'

  const [s, m, h, d, mo, w] = parts
  const sec = parsePart(s)
  const min = parsePart(m)
  const hour = parsePart(h)
  const day = parsePart(d)
  const month = parsePart(mo)
  const week = parsePart(w)

  // 高频模式：秒固定 + 分间隔/每分 + 时每天
  if (sec.kind === 'points' && sec.points!.length === 1 && hour.kind === 'every' && day.kind === 'every' && month.kind === 'every' && week.kind === 'unset') {
    const secNo = sec.points![0]
    if (min.kind === 'every') return `每分钟的第 ${secNo} 秒执行一次`
    if (min.kind === 'interval' && min.start === 0) return `每隔 ${min.step} 分钟的第 ${secNo} 秒执行一次`
    if (min.kind === 'interval') return `从第 ${min.start} 分起每隔 ${min.step} 分钟，在第 ${secNo} 秒执行`
    if (min.kind === 'points' && min.points!.length === 1) return `每小时的第 ${min.points![0]} 分第 ${secNo} 秒执行一次`
  }

  // 每天固定时分秒
  if (
    sec.kind === 'points' &&
    min.kind === 'points' &&
    hour.kind === 'points' &&
    day.kind === 'every' &&
    month.kind === 'every' &&
    week.kind === 'unset' &&
    sec.points!.length === 1 &&
    min.points!.length === 1 &&
    hour.points!.length === 1
  ) {
    return `每天 ${hour.points![0]}:${String(min.points![0]).padStart(2, '0')}:${String(sec.points![0]).padStart(2, '0')} 执行一次`
  }

  // 每周固定
  if (
    sec.kind === 'points' &&
    min.kind === 'points' &&
    hour.kind === 'points' &&
    day.kind === 'unset' &&
    month.kind === 'every' &&
    week.kind === 'points' &&
    sec.points!.length === 1 &&
    min.points!.length === 1 &&
    hour.points!.length === 1
  ) {
    const weeks = week.points!.map(weekLabel).join('、')
    return `每${weeks} ${hour.points![0]}:${String(min.points![0]).padStart(2, '0')} 执行一次`
  }

  const chunks: string[] = []
  const monthDesc = describeMonth(month)
  const weekDesc = describeWeek(week)
  const dayDesc = describeDay(day)
  if (monthDesc) chunks.push(monthDesc)
  if (weekDesc) chunks.push(weekDesc)
  else if (dayDesc) chunks.push(dayDesc)
  chunks.push(describeHour(hour))
  chunks.push(describeMin(min))
  chunks.push(describeSec(sec))
  chunks.push('执行')
  return chunks.filter(Boolean).join('，').replace(/，+/g, '，')
}
