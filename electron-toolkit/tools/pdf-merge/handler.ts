/**
 * PDF 合并：按给定顺序把多个 PDF 的页面复制进一个新文档。
 */
import { PDFDocument } from 'pdf-lib'
import { readFile, writeFile, mkdir } from 'node:fs/promises'
import path from 'node:path'
import {
  type Tool, type ToolContext, type ToolResult,
  str, requireParam,
} from '../core/types'
import { pdfMergeManifest } from './manifest'

async function run(params: Record<string, unknown>, ctx: ToolContext): Promise<ToolResult> {
  const files = requireParam(params, 'files', 'PDF 文件列表')
    .split(',')
    .map((f) => f.trim())
    .filter(Boolean)
  if (files.length < 2) throw new Error('至少需要 2 个 PDF 文件才能合并')
  const output = requireParam(params, 'output', '输出文件路径')

  const merged = await PDFDocument.create()
  for (let i = 0; i < files.length; i++) {
    const file = files[i]
    const src = await PDFDocument.load(await readFile(file))
    const pages = await merged.copyPages(src, src.getPageIndices())
    pages.forEach((p) => merged.addPage(p))
    ctx.progress(Math.round(((i + 1) / files.length) * 100), path.basename(file))
  }

  await mkdir(path.dirname(output), { recursive: true })
  await writeFile(output, await merged.save())
  return {
    message: `完成：已将 ${files.length} 个 PDF 合并为 ${output}`,
    outputs: [output],
  }
}

export const pdfMergeTool: Tool = { ...pdfMergeManifest, run }
