/**
 * 文件与路径公共工具。
 */
import { mkdir, access } from 'node:fs/promises'
import path from 'node:path'

/** 递归创建目录 */
export async function ensureDir(dir: string): Promise<void> {
  await mkdir(dir, { recursive: true })
}

/** 判断文件/目录是否存在 */
export async function exists(target: string): Promise<boolean> {
  try {
    await access(target)
    return true
  } catch {
    return false
  }
}

/** 取文件名（不含扩展名） */
export function baseName(file: string): string {
  return path.basename(file, path.extname(file))
}

/** 根据原文件名生成默认输出目录：<文件所在目录>/<文件名>_输出 */
export function defaultOutDir(file: string): string {
  return path.join(path.dirname(file), `${baseName(file)}_输出`)
}

/** 生成不重复的输出文件路径，避免覆盖已有文件 */
export async function uniquePath(dir: string, filename: string, ext: string): Promise<string> {
  const cleanExt = ext.startsWith('.') ? ext : `.${ext}`
  let candidate = path.join(dir, `${filename}${cleanExt}`)
  let i = 2
  while (await exists(candidate)) {
    candidate = path.join(dir, `${filename}_${i}${cleanExt}`)
    i++
  }
  return candidate
}

/** 清洗文件名中的非法字符 */
export function safeName(name: string): string {
  return name.replace(/[\\/:*?"<>|]/g, '_').trim() || 'output'
}
