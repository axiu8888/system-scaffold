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
  onDelete?: string | null
  onUpdate?: string | null
  definition?: string | null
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
  /** 前端拖拽排序用的临时唯一标识，提交时剔除 */
  __uid?: string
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

/** 修改现有字段的差异（仅变化属性出现；null 由后端视为未改，此处省略即未改） */
export interface ModifyColumn {
  name: string
  dataType?: string
  length?: number | null
  precision?: number | null
  scale?: number | null
  nullable?: boolean
  defaultValue?: string | null
  comment?: string | null
}

export interface AlterTablePayload {
  schema: string
  tableName: string
  /** 新表名；与 tableName 不同时在同一事务内改名，相同/空则不改 */
  newTableName?: string
  comment?: string
  commentChanged: boolean
  addColumns: ColumnDef[]
  modifyColumns?: ModifyColumn[]
  /** 目标主键列；不传=不改动，空数组=去掉主键 */
  primaryKeys?: string[]
  dropColumns: string[]
  addIndexes: IndexDef[]
  dropIndexes: string[]
  /** 新增外键（结构同 ForeignKeyItem，name 可空自动生成） */
  addForeignKeys?: ForeignKeyItem[]
  dropForeignKeys?: string[]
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

export interface TableOpPayload {
  schema: string
  table: string
  newTable?: string
}

export function previewDropTable(data: TableOpPayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/table/drop/preview', data)
}

export function dropTable(data: TableOpPayload) {
  return request.delete<ApiResult>('/sys/dyntable/table', { data })
}

// ============ 视图 / 物化视图 ============

export interface ViewItem {
  schema: string
  name: string
  /** VIEW / MATERIALIZED_VIEW */
  kind: 'VIEW' | 'MATERIALIZED_VIEW'
  definition: string
  comment: string | null
  columnCount: number
  estimatedRows: number
}

export interface ViewSavePayload {
  schema: string
  name: string
  kind: 'VIEW' | 'MATERIALIZED_VIEW'
  sql: string
  replace: boolean
  withData: boolean
  comment?: string
}

export interface ViewOpPayload {
  schema: string
  name: string
  kind: 'VIEW' | 'MATERIALIZED_VIEW'
  concurrently?: boolean
}

export function listViews(schema: string, keyword?: string, kind?: string) {
  return request.get<ApiResult<ViewItem[]>>('/sys/dyntable/views', {
    params: { schema, keyword, kind },
  })
}

export function previewSaveView(data: ViewSavePayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/view/preview', data)
}

export function saveView(data: ViewSavePayload) {
  return request.post<ApiResult>('/sys/dyntable/view', data)
}

export function refreshView(data: ViewOpPayload) {
  return request.post<ApiResult>('/sys/dyntable/view/refresh', data)
}

export function previewDropView(data: ViewOpPayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/view/drop/preview', data)
}

export function dropView(data: ViewOpPayload) {
  return request.delete<ApiResult>('/sys/dyntable/view', { data })
}

// ============ 函数（仅 LANGUAGE sql + 只读 SELECT） ============

export interface FunctionItem {
  schema: string
  name: string
  arguments: string
  returnType: string
  language: string
  volatility: 'IMMUTABLE' | 'STABLE' | 'VOLATILE'
  definition: string
  comment: string | null
}

export interface FunctionSavePayload {
  schema: string
  name: string
  arguments: string
  returnType: string
  volatility: 'IMMUTABLE' | 'STABLE'
  body: string
  comment?: string
}

export interface FunctionOpPayload {
  schema: string
  name: string
  arguments: string
}

export function listFunctions(schema: string, keyword?: string) {
  return request.get<ApiResult<FunctionItem[]>>('/sys/dyntable/functions', {
    params: { schema, keyword },
  })
}

export function previewSaveFunction(data: FunctionSavePayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/function/preview', data)
}

export function saveFunction(data: FunctionSavePayload) {
  return request.post<ApiResult>('/sys/dyntable/function', data)
}

export function previewDropFunction(data: FunctionOpPayload) {
  return request.post<ApiResult<SqlPreview>>('/sys/dyntable/function/drop/preview', data)
}

export function dropFunction(data: FunctionOpPayload) {
  return request.delete<ApiResult>('/sys/dyntable/function', { data })
}

