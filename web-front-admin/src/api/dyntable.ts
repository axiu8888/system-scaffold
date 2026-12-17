import request, { type ApiResult } from '@/utils/request'

export interface SchemaItem {
  name: string
  tableCount: number
  /** 是否可编辑（受保护 schema 为 false，只能查看） */
  editable: boolean
}

export interface TableItem {
  schema: string
  tableName: string
  comment: string | null
  columnCount: number
  estimatedRows: number
}

export interface ColumnItem {
  name: string
  dataType: string
  fullType: string
  maxLength: number | null
  precision: number | null
  scale: number | null
  nullable: boolean
  defaultValue: string | null
  comment: string | null
  primaryKey: boolean
  autoIncrement: boolean
  ordinalPosition: number
}

export interface IndexItem {
  name: string
  unique: boolean
  columns: string
  method: string
  definition: string | null
}

export interface ForeignKeyItem {
  name: string
  columns: string
  refSchema: string
  refTable: string
  refColumns: string
  onDelete: string | null
  onUpdate: string | null
  definition: string | null
}

export interface TableDetail {
  schema: string
  tableName: string
  comment: string | null
  columns: ColumnItem[]
  indexes: IndexItem[]
  foreignKeys: ForeignKeyItem[]
  createSql: string
}

export interface TypeOption {
  value: string
  label: string
}

export interface SqlPreview {
  sql: string
  reverseSql: string
  warning: string
}

/** 粘贴 DDL 解析结果 */
export interface ParsedTable {
  schema: string | null
  tableName: string
  comment: string | null
  columns: ColumnDef[]
  indexes: IndexDef[]
}

/** 解析粘贴的建表 SQL（不执行） */
export function parseCreateSql(sql: string) {
  return request.post<ApiResult<ParsedTable>>('/sys/dyntable/table/parse', { sql })
}

/** 字段/索引定义（建表与编辑共用） */
export interface ColumnDef {
  name: string
  dataType: string
  length?: number | null
  precision?: number | null
  scale?: number | null
  nullable: boolean
  primaryKey: boolean
  autoIncrement: boolean
  defaultValue?: string
  comment?: string
}

export interface IndexDef {
  name?: string
  unique: boolean
  columns: string[]
  method?: string
}

export interface CreateTablePayload {
  schema: string
  tableName: string
  comment?: string
  columns: ColumnDef[]
  indexes: IndexDef[]
}

export interface AlterTablePayload {
  schema: string
  tableName: string
  comment?: string
  commentChanged: boolean
  addColumns: ColumnDef[]
  dropColumns: string[]
  addIndexes: IndexDef[]
  dropIndexes: string[]
}

// ============ 只读 ============

export function listSchemas() {
  return request.get<ApiResult<SchemaItem[]>>('/sys/dyntable/schemas')
}

export function listTables(schema: string, keyword?: string) {
  return request.get<ApiResult<TableItem[]>>('/sys/dyntable/tables', {
    params: { schema, keyword },
  })
}

export function getTableDetail(schema: string, table: string) {
  return request.get<ApiResult<TableDetail>>('/sys/dyntable/detail', {
    params: { schema, table },
  })
}

export function listColumnTypes() {
  return request.get<ApiResult<TypeOption[]>>('/sys/dyntable/column-types')
}

// ============ 写操作 ============

export function createSchema(name: string) {
  return request.post<ApiResult>('/sys/dyntable/schema', { name })
}

export function previewCreateTable(data: CreateTablePayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/table/preview', data)
}

export function createTable(data: CreateTablePayload) {
  return request.post<ApiResult>('/sys/dyntable/table', data)
}

export function previewAlterTable(data: AlterTablePayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/table/alter/preview', data)
}

export function alterTable(data: AlterTablePayload) {
  return request.put<ApiResult>('/sys/dyntable/table', data)
}
