/**
 * 打印 / 导出任务模型（纯数据层，无 Node/Electron 依赖）。
 *
 * 一个「任务」= 一条「来源 → 保存文件地址」的一对一映射：
 *   - source: 来源，可为本地 PDF / 本地 HTML / http(s) 网页
 *   - output: 该来源要保存成的文件地址（完整路径，含文件名）
 * 批量 = 多条任务；GUI 以可增删行的表格呈现，每行一条映射。
 */

export type SourceKind = 'pdf' | 'html' | 'url'

export interface PrintSource {
  kind: SourceKind
  /** 本地路径或 URL */
  location: string
  /** 用于默认文件名的名称（不含扩展名） */
  name: string
}

/** 一条导出任务：来源 → 保存文件地址 */
export interface ExportTask {
  /** 来源文本：本地 PDF/HTML 路径，或 http(s) 网址 */
  source: string
  /** 保存文件地址（完整路径，含文件名）；输出方式为"仅打印"时可留空 */
  output: string
}

/** 根据来源文本识别来源类型 */
export function parseSourceLine(line: string): PrintSource {
  const text = line.trim()
  if (/^https?:\/\//i.test(text)) {
    return { kind: 'url', location: text, name: nameFromUrl(text) }
  }
  if (/^file:\/\//i.test(text)) {
    const withoutProtocol = text.replace(/^file:\/\//i, '')
    const isHtml = /\.(html?|htm)$/i.test(withoutProtocol)
    return { kind: isHtml ? 'html' : 'pdf', location: text, name: nameFromPath(withoutProtocol) }
  }
  if (/\.(html?|htm)$/i.test(text)) {
    return { kind: 'html', location: text, name: nameFromPath(text) }
  }
  return { kind: 'pdf', location: text, name: nameFromPath(text) }
}

/**
 * 解析任务列表：
 * - 数组：直接规范化（GUI 表格传数组）
 * - 字符串：先尝试 JSON；否则按行解析「来源 => 保存地址」（CLI 友好）
 */
export function parseTasks(raw: unknown): ExportTask[] {
  let items: unknown[] = []
  if (Array.isArray(raw)) {
    items = raw
  } else if (typeof raw === 'string' && raw.trim()) {
    const text = raw.trim()
    if (text.startsWith('[')) {
      try { items = JSON.parse(text) } catch { items = [] }
    } else {
      items = text.split(/[\r\n]+/)
        .map((l) => l.trim())
        .filter((l) => l && !l.startsWith('#'))
        .map((line) => {
          const sep = line.indexOf('=>')
          return sep >= 0
            ? { source: line.slice(0, sep).trim(), output: line.slice(sep + 2).trim() }
            : { source: line, output: '' }
        })
    }
  }
  return items
    .filter((t): t is Record<string, unknown> => !!t && typeof t === 'object')
    .map((t) => ({
      source: String(t.source ?? t.from ?? t.url ?? '').trim(),
      output: String(t.output ?? t.to ?? t.save ?? t.path ?? '').trim(),
    }))
    .filter((t) => t.source.length > 0)
}

/** 从 URL 提取可作文件名的名称：优先路径末段，否则主机名 */
function nameFromUrl(url: string): string {
  try {
    const u = new URL(url)
    const seg = u.pathname.split('/').filter(Boolean).pop()
    const base = seg ? decodeURIComponent(seg) : u.hostname
    return sanitizeName(base.replace(/\.[a-z0-9]+$/i, '')) || '网页'
  } catch {
    return '网页'
  }
}

/** 从本地路径提取名称（不含扩展名） */
function nameFromPath(p: string): string {
  const clean = p.replace(/[\\/]+$/, '')
  const base = clean.split(/[\\/]/).pop() || '文档'
  return sanitizeName(base.replace(/\.[a-z0-9]+$/i, ''))
}

function sanitizeName(s: string): string {
  return s.replace(/[\\/:*?"<>|\r\n]/g, '_').trim()
}

/** 把来源转成可传给 BrowserWindow.loadURL 的地址 */
export function sourceToUrl(source: PrintSource): string {
  return source.location
}

/**
 * 根据保存地址与来源生成最终输出路径（补 .pdf 扩展名）。
 * 保存地址为空时用来源默认名存到当前工作目录。
 */
export function resolveOutputPath(task: ExportTask, source: PrintSource): string {
  let out = task.output.trim()
  if (!out) {
    // 兜底：来源名_导出.pdf 到当前目录
    out = `${source.name}_导出.pdf`
  }
  // 只补扩展名，不改动用户写的目录/文件名
  if (!/\.pdf$/i.test(out)) out = `${out}.pdf`
  return out
}
