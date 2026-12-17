<template>
  <div class="page">
    <a-row :gutter="16" class="dt-row">
      <!-- 左：schema + 表列表 -->
      <a-col :span="8" class="dt-col">
        <a-card size="small" :bordered="false" class="dt-card">
          <template #title>
            <div class="card-title">
              <span>数据表</span>
              <a-select
                v-model:value="currentSchema"
                class="schema-select"
                :loading="schemaLoading"
                placeholder="schema"
                @change="onSchemaChange"
              >
                <a-select-option v-for="s in schemas" :key="s.name" :value="s.name">
                  {{ s.name }}（{{ s.tableCount }}）{{ s.editable ? '' : ' · 只读' }}
                </a-select-option>
              </a-select>
              <a-tooltip title="新建 schema">
                <a-button @click="openSchemaModal">
                  <PlusOutlined />
                </a-button>
              </a-tooltip>
            </div>
          </template>

          <div class="table-toolbar">
            <a-input
              v-model:value="query.keyword"
              placeholder="表名关键字（输入即查询）"
              allow-clear
            />
            <a-tooltip title="刷新列表">
              <a-button @click="reloadTables"><ReloadOutlined /></a-button>
            </a-tooltip>
            <a-tooltip v-if="currentSchemaEditable" title="新建表">
              <a-button type="primary" @click="openCreateTable">
                <PlusOutlined />
              </a-button>
            </a-tooltip>
          </div>

          <a-list :data-source="tables" :loading="tableLoading" size="small" class="table-list">
            <template #renderItem="{ item }">
              <a-list-item
                class="table-item"
                :class="{ active: item.tableName === currentTable }"
                @click="selectTable(item)"
              >
                <a-list-item-meta>
                  <template #title><div class="table-name">{{ item.tableName }}</div></template>
                  <template #description>
                    <div class="table-meta">
                      {{ item.comment || '无描述' }} · {{ item.columnCount }} 字段
                    </div>
                  </template>
                </a-list-item-meta>
                <template #actions><RightOutlined class="arrow" /></template>
              </a-list-item>
            </template>
            <template #empty>
              <a-empty description="该 schema 下暂无数据表" :image-size="48" />
            </template>
          </a-list>
        </a-card>
      </a-col>

      <!-- 右：表详情 -->
      <a-col :span="16" class="dt-col">
        <a-card size="small" :bordered="false" class="dt-card">
          <template #title>
            <div class="card-title">
              <span v-if="detail">{{ schema }}.{{ detail.tableName }}</span>
              <span v-else>表结构详情</span>
              <a-tag v-if="detail?.comment" color="blue">{{ detail.comment }}</a-tag>
              <a-tag v-if="!currentSchemaEditable && detail" color="default">只读</a-tag>
              <a-button
                v-if="detail && currentSchemaEditable"
                type="primary"
                class="edit-btn"
                @click="openEditTable"
              >
                <EditOutlined /> 编辑表结构
              </a-button>
            </div>
          </template>

          <a-spin :spinning="detailLoading">
            <a-result v-if="!detail" status="info" title="请选择左侧的数据表" sub-title="选中后可查看字段、索引与 SQL 预览">
              <template #extra>
                <span class="hint-tag">
                  {{ currentSchemaEditable ? '该 schema 可创建/编辑表' : '受保护 schema 仅可查看' }}
                </span>
              </template>
            </a-result>

            <div v-else>
              <a-tabs v-model:activeKey="activeTab" @change="onTabChange">
                <a-tab-pane key="columns" tab="字段">
                  <a-table
                    row-key="name"
                    size="small"
                    :columns="columnColumns"
                    :data-source="detail.columns"
                    :pagination="false"
                    :scroll="{ x: 860 }"
                  >
                    <template #bodyCell="{ column, record }">
                      <template v-if="column.key === 'name'">
                        <span class="col-name">{{ record.name }}</span>
                        <a-tag v-if="record.primaryKey" color="gold" class="mini-tag">PK</a-tag>
                        <a-tag v-if="record.autoIncrement" color="purple" class="mini-tag">自增</a-tag>
                      </template>
                      <template v-else-if="column.key === 'fullType'">
                        <span class="mono">{{ record.fullType }}</span>
                      </template>
                      <template v-else-if="column.key === 'nullable'">
                        <a-tag :color="record.nullable ? 'default' : 'red'">
                          {{ record.nullable ? '是' : '否' }}
                        </a-tag>
                      </template>
                      <template v-else-if="column.key === 'defaultValue'">
                        <span class="mono">{{ record.defaultValue || '-' }}</span>
                      </template>
                      <template v-else-if="column.key === 'comment'">
                        {{ record.comment || '-' }}
                      </template>
                    </template>
                  </a-table>
                </a-tab-pane>

                <a-tab-pane key="indexes" tab="索引">
                  <a-table
                    row-key="name"
                    size="small"
                    :columns="indexColumns"
                    :data-source="detail.indexes"
                    :pagination="false"
                    :scroll="{ x: 760 }"
                  >
                    <template #bodyCell="{ column, record }">
                      <template v-if="column.key === 'name'">
                        <span class="col-name">{{ record.name }}</span>
                      </template>
                      <template v-else-if="column.key === 'unique'">
                        <a-tag :color="record.unique ? 'blue' : 'default'">
                          {{ record.unique ? '唯一' : '普通' }}
                        </a-tag>
                      </template>
                      <template v-else-if="column.key === 'columns'">
                        <span class="mono">{{ record.columns }}</span>
                      </template>
                    </template>
                  </a-table>
                </a-tab-pane>

                <a-tab-pane key="fk" tab="外键">
                  <a-table
                    row-key="name"
                    size="small"
                    :columns="fkColumns"
                    :data-source="detail.foreignKeys"
                    :pagination="false"
                    :scroll="{ x: 880 }"
                  >
                    <template #bodyCell="{ column, record }">
                      <template v-if="column.key === 'name'">
                        <span class="col-name">{{ record.name }}</span>
                      </template>
                      <template v-else-if="column.key === 'ref'">
                        <span class="mono">{{ record.refSchema }}.{{ record.refTable }}({{ record.refColumns }})</span>
                      </template>
                      <template v-else-if="column.key === 'rules'">
                        <span class="dim">删:{{ record.onDelete || '-' }} / 改:{{ record.onUpdate || '-' }}</span>
                      </template>
                    </template>
                  </a-table>
                </a-tab-pane>

                <a-tab-pane key="ddl" tab="SQL 预览">
                  <div class="ddl-preview">
                    <div class="preview-label">SQL 预览（由当前结构反推，仅供参考）：</div>
                    <SqlCode :code="detail.createSql" />
                  </div>
                  <div class="ddl-toolbar">
                    <a-space>
                      <a-button size="small" type="primary" @click="copyText(detail.createSql)">
                        <CopyOutlined /> 拷贝 SQL
                      </a-button>
                      <a-button size="small" @click="downloadSql"><DownloadOutlined /> 下载 .sql</a-button>
                    </a-space>
                  </div>
                </a-tab-pane>
              </a-tabs>
            </div>
          </a-spin>
        </a-card>
      </a-col>
    </a-row>

    <!-- ============ 新建 schema 弹窗 ============ -->
    <a-modal
      v-model:open="schemaModalVisible"
      title="新建 schema"
      ok-text="创建"
      cancel-text="取消"
      :confirm-loading="schemaSubmitting"
      @ok="submitSchema"
    >
      <a-form layout="vertical" class="form-pad">
        <a-form-item label="schema 名称" required>
          <a-input v-model:value="schemaName" placeholder="例如 biz、crm_data" />
          <span class="form-hint">只允许字母、数字、下划线，且以字母或下划线开头；public 等系统 schema 受保护</span>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- ============ 建表 / 编辑表 弹窗 ============ -->
    <a-modal
      v-model:open="tableModalVisible"
      class="table-modal"
      :width="1200"
      :ok-text="'预览 SQL'"
      cancel-text="取消"
      @ok="submitTablePreview"
    >
      <template #title>
        <div class="modal-title-row">
          <span>{{ tableMode === 'create' ? '新建表' : '编辑表结构' }}</span>
          <a-button v-if="tableMode === 'create'" type="link" size="small" @click="openSqlImport">
            <ImportOutlined /> 粘贴 SQL 解析
          </a-button>
        </div>
      </template>
      <a-alert
        v-if="tableMode === 'edit'"
        type="info"
        show-icon
        message="编辑为增量变更：填写要新增的字段/索引，或勾选要删除的字段/索引；不填即保持不变。"
        class="edit-alert"
      />

      <a-form layout="vertical" class="table-form">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-form-item :label="tableMode === 'create' ? '表名' : '表名（不可修改）'">
              <a-input v-model:value="tableForm.tableName" :disabled="tableMode === 'edit'" placeholder="例如 biz_order" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item :label="tableMode === 'create' ? '表注释' : '表注释（勾选后修改）'">
              <a-input
                v-model:value="tableForm.comment"
                placeholder="表的中文描述（可选）"
              />
              <a-checkbox
                v-if="tableMode === 'edit'"
                v-model:checked="tableForm.commentChanged"
                class="comment-check"
              >修改此注释</a-checkbox>
            </a-form-item>
          </a-col>
        </a-row>

        <!-- 编辑模式：删除现有字段 / 索引 -->
        <template v-if="tableMode === 'edit'">
          <a-divider orientation="left" class="sec-divider">删除字段 / 索引（勾选即删除）</a-divider>
          <a-row :gutter="12">
            <a-col :span="12">
              <div class="sec-label">删除字段</div>
              <a-checkbox-group v-model:value="tableForm.dropColumns" class="check-col">
                <a-checkbox v-for="c in detail?.columns || []" :key="c.name" :value="c.name">
                  {{ c.name }} <span class="mono dim">({{ c.fullType }})</span>
                </a-checkbox>
                <span v-if="!detail?.columns?.length" class="dim">无字段</span>
              </a-checkbox-group>
            </a-col>
            <a-col :span="12">
              <div class="sec-label">删除索引</div>
              <a-checkbox-group v-model:value="tableForm.dropIndexes" class="check-col">
                <a-checkbox
                  v-for="i in (detail?.indexes || []).filter(x => !x.name.endsWith('_pkey'))"
                  :key="i.name"
                  :value="i.name"
                >
                  {{ i.name }}
                </a-checkbox>
                <span v-if="!(detail?.indexes || []).some(x => !x.name.endsWith('_pkey'))" class="dim">无索引</span>
              </a-checkbox-group>
            </a-col>
          </a-row>
        </template>

        <!-- 字段定义 -->
        <a-divider orientation="left" class="sec-divider">
          {{ tableMode === 'create' ? '字段定义' : '新增字段' }}
        </a-divider>
        <div class="col-editor">
          <div class="col-head">
            <span>字段名</span><span>类型</span><span>长度/精度</span><span>可空</span>
            <span>主键</span><span>自增</span><span>默认值</span><span>描述</span><span></span>
          </div>
          <div v-for="(col, idx) in tableForm.columns" :key="idx" class="col-row">
            <a-input v-model:value="col.name" placeholder="字段名" />
            <a-select v-model:value="col.dataType" placeholder="类型" @change="onColumnTypeChange(col)">
              <a-select-option v-for="t in columnTypes" :key="t.value" :value="t.value">{{ t.value }}</a-select-option>
            </a-select>
            <a-input
              v-model:value="col.length"
              placeholder="n 或 p,s"
              :disabled="!needsParam(col.dataType)"
            />
            <a-checkbox v-model:checked="col.nullable" />
            <a-checkbox v-model:checked="col.primaryKey" />
            <a-tooltip v-if="!supportsAutoIncrement(col.dataType)" title="自增仅支持整数类型（int2/int4/int8），请先把类型改为整数">
              <a-checkbox :checked="false" disabled />
            </a-tooltip>
            <a-checkbox v-else v-model:checked="col.autoIncrement" />
            <a-input v-model:value="col.defaultValue" placeholder="-" />
            <a-input v-model:value="col.comment" placeholder="描述" />
            <a-button type="text" danger @click="removeColumn(idx)">
              <DeleteOutlined />
            </a-button>
          </div>
          <a-button type="dashed" class="add-row" @click="addColumn">
            <PlusOutlined /> 添加字段
          </a-button>
          <div class="type-hint">提示：varchar/char 填长度（如 64）；numeric 填精度（如 10,2）；主键字段自动非空。</div>
        </div>

        <!-- 审计字段（可选，追加到字段末尾） -->
        <template v-if="tableMode === 'create'">
          <div class="audit-box">
            <a-checkbox-group v-model:value="auditFields">
              <div class="audit-grid">
                <a-checkbox v-for="p in auditPresets" :key="p.columnName" :value="p.columnName" class="audit-item">
                  <span class="mono">{{ p.columnName }}</span>
                  <span class="audit-type">{{ auditLabel(p.columnName) }}</span>
                  <span v-if="p.comment" class="audit-comment">{{ p.comment }}</span>
                </a-checkbox>
              </div>
            </a-checkbox-group>
            <div class="type-hint">勾选后按固定顺序追加到字段列表末尾；create_time 默认为 now()，create_by / update_by 为 varchar(32)。</div>
          </div>
        </template>

        <!-- 索引定义 -->
        <a-divider orientation="left" class="sec-divider">
          {{ tableMode === 'create' ? '索引（可选）' : '新增索引（可选）' }}
        </a-divider>
        <div class="col-editor">
          <div class="col-head idx-head">
            <span>索引名(可空)</span><span>字段(逗号分隔)</span><span>唯一</span><span>方法</span><span></span>
          </div>
          <div v-for="(idx, i) in tableForm.indexes" :key="i" class="col-row idx-row">
            <a-input v-model:value="idx.name" placeholder="自动生成" />
            <a-input v-model:value="idxColumnsModel[i]" placeholder="col1,col2" />
            <a-checkbox v-model:checked="idx.unique" />
            <a-select v-model:value="idx.method">
              <a-select-option value="btree">btree</a-select-option>
              <a-select-option value="hash">hash</a-select-option>
              <a-select-option value="gin">gin</a-select-option>
              <a-select-option value="gist">gist</a-select-option>
            </a-select>
            <a-button type="text" danger @click="removeIndex(i)"><DeleteOutlined /></a-button>
          </div>
          <a-button type="dashed" class="add-row" @click="addIndex">
            <PlusOutlined /> 添加索引
          </a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- ============ SQL 预览 + 二次确认弹窗 ============ -->
    <a-modal
      v-model:open="previewVisible"
      class="preview-modal"
      title="SQL 预览"
      :width="1000"
      ok-text="确认执行"
      cancel-text="返回修改"
      :confirm-loading="executing"
      @ok="confirmExecute"
    >
      <a-alert
        v-if="preview?.warning"
        :type="preview.reverseSql || preview.warning.includes('⚠') ? 'warning' : 'info'"
        show-icon
        :message="preview.warning"
        class="preview-alert"
      />
      <div class="preview-label">执行 SQL：</div>
      <SqlCode :code="preview?.sql || ''" />
      <template v-if="preview?.reverseSql">
        <div class="preview-label">回滚 SQL（供参考）：</div>
        <SqlCode :code="preview.reverseSql" reverse />
      </template>
      <div class="preview-footer">
        <a-button size="small" @click="copyText(preview?.sql || '')"><CopyOutlined /> 拷贝</a-button>
        <span class="dim">确认后将在事务内执行，出错自动回滚</span>
      </div>
    </a-modal>

    <!-- ============ 粘贴建表 SQL 解析弹窗 ============ -->
    <a-modal
      v-model:open="sqlImportVisible"
      title="粘贴建表 SQL"
      :width="820"
      ok-text="解析并填入"
      cancel-text="取消"
      :confirm-loading="sqlImporting"
      @ok="doImportSql"
    >
      <a-alert
        type="info"
        show-icon
        message="粘贴 CREATE TABLE 及 COMMENT ON 语句，解析后自动填入表单（不会执行 SQL）。已有字段将被替换。"
        class="edit-alert"
      />
      <a-textarea
        v-model:value="sqlImportText"
        :rows="14"
        :placeholder="sqlImportPlaceholder"
        class="sql-import-area"
      />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  CopyOutlined,
  DeleteOutlined,
  DownloadOutlined,
  EditOutlined,
  ImportOutlined,
  PlusOutlined,
  ReloadOutlined,
  RightOutlined,
} from '@ant-design/icons-vue'
import SqlCode from '@/components/SqlCode.vue'
import {
  alterTable,
  createSchema,
  createTable,
  getTableDetail,
  listColumnTypes,
  listSchemas,
  listTables,
  parseCreateSql,
  previewAlterTable,
  previewCreateTable,
  type AlterTablePayload,
  type ColumnDef,
  type CreateTablePayload,
  type IndexDef,
  type SchemaItem,
  type SqlPreview,
  type TableDetail,
  type TableItem,
  type TypeOption,
} from '@/api/dyntable'
import { listEnabledPresets, type EnabledPreset } from '@/api/fieldPreset'
import { useAutoQuery } from '@/utils/useAutoQuery'
import { useTabSync } from '@/utils/useTabSync'

// ---- 列表状态 ----
const schemas = ref<SchemaItem[]>([])
const currentSchema = ref<string>('')
const schemaLoading = ref(false)
const tables = ref<TableItem[]>([])
const tableLoading = ref(false)
const query = reactive<{ keyword: string }>({ keyword: '' })
const detail = ref<TableDetail | null>(null)
const currentTable = ref<string>('')
const detailLoading = ref(false)
// 详情区 Tab：用独立 query key（detailTab），避免与父级 DatabaseManager 的 tab 冲突
const { activeTab, onTabChange } = useTabSync({
  keys: ['columns', 'indexes', 'fk', 'ddl'] as const,
  defaultKey: 'columns',
  queryKey: 'detailTab',
})
const columnTypes = ref<TypeOption[]>([])

const schema = computed(() => currentSchema.value)
const currentSchemaEditable = computed(() => schemas.value.find((s) => s.name === currentSchema.value)?.editable ?? false)

const columnColumns = [
  { title: '#', key: 'index', width: 48, customRender: ({ index }: { index: number }) => index + 1 },
  { title: '字段名', key: 'name', width: 180 },
  { title: '类型', key: 'fullType', width: 150 },
  { title: '可空', key: 'nullable', width: 80 },
  { title: '默认值', key: 'defaultValue', width: 150 },
  { title: '描述', key: 'comment' },
]
const indexColumns = [
  { title: '索引名', key: 'name', width: 220 },
  { title: '类型', key: 'unique', width: 100 },
  { title: '列', key: 'columns' },
]
const fkColumns = [
  { title: '约束名', key: 'name', width: 220 },
  { title: '本表列', key: 'columns', width: 150, customRender: ({ text }: { text: string }) => text || '-' },
  { title: '引用', key: 'ref' },
  { title: '规则', key: 'rules', width: 180 },
]

// ---- 新建 schema ----
const schemaModalVisible = ref(false)
const schemaName = ref('')
const schemaSubmitting = ref(false)

function openSchemaModal() {
  schemaName.value = ''
  schemaModalVisible.value = true
}

async function submitSchema() {
  const name = (schemaName.value || '').trim()
  if (!name) {
    message.warning('请输入 schema 名称')
    return
  }
  schemaSubmitting.value = true
  try {
    await createSchema(name)
    message.success(`schema「${name}」创建成功`)
    schemaModalVisible.value = false
    await loadSchemas()
    currentSchema.value = name
    onSchemaChange()
  } catch (e) {
    message.error('创建 schema 失败：' + (e as Error).message)
  } finally {
    schemaSubmitting.value = false
  }
}

// ---- 建表 / 编辑表 ----
type TableMode = 'create' | 'edit'
const tableModalVisible = ref(false)
const tableMode = ref<TableMode>('create')
const tableForm = reactive({
  tableName: '',
  comment: '',
  commentChanged: false,
  columns: [] as ColumnDef[],
  indexes: [] as IndexDef[],
  dropColumns: [] as string[],
  dropIndexes: [] as string[],
})
// 索引字段用字符串编辑，单独维护，提交时拆分
const idxColumnsModel = reactive<Record<number, string>>({})

/** 审计字段预设：由「新建表默认字段」Tab 配置，追加在字段列表末尾 */
const auditPresets = ref<EnabledPreset[]>([])
/** 当前选中的审计字段名 */
const auditFields = ref<string[]>([])

function loadAuditPresets() {
  return listEnabledPresets().then(({ data }) => {
    auditPresets.value = data.result ?? data.data ?? []
    // 勾选后端配置为「默认选中」的字段
    auditFields.value = auditPresets.value.filter((p) => p.defaultSelected).map((p) => p.columnName)
  }).catch(() => {
    auditPresets.value = []
    auditFields.value = []
  })
}

function auditLabel(name: string): string {
  const preset = auditPresets.value.find((p) => p.columnName === name)
  if (!preset) return ''
  if ((preset.dataType === 'varchar' || preset.dataType === 'char') && preset.length) return `${preset.dataType}(${preset.length})`
  return preset.dataType
}

function newColumn(): ColumnDef {
  return {
    name: '', dataType: 'varchar', length: 64, precision: null, scale: null,
    nullable: true, primaryKey: false, autoIncrement: false, defaultValue: '', comment: '',
  }
}
function newIndex(): IndexDef {
  return { name: '', unique: false, columns: [], method: 'btree' }
}

function needsParam(type: string) {
  return ['varchar', 'char', 'numeric'].includes(type)
}

/** PostgreSQL 只有整数类型支持自增（IDENTITY） */
const INTEGER_TYPES = ['int2', 'int4', 'int8', 'smallint', 'integer', 'bigint']
function supportsAutoIncrement(type: string) {
  return INTEGER_TYPES.includes((type || '').toLowerCase())
}

/** 字段类型改为非整数时，自动取消自增（PG 自增列仅支持整数类型） */
function onColumnTypeChange(col: ColumnDef) {
  if (col.autoIncrement && !supportsAutoIncrement(col.dataType)) {
    col.autoIncrement = false
  }
}

function openCreateTable() {
  tableMode.value = 'create'
  tableForm.tableName = ''
  tableForm.comment = ''
  tableForm.commentChanged = false
  tableForm.columns = [newColumn()]
  tableForm.columns[0].primaryKey = true
  tableForm.columns[0].nullable = false
  tableForm.columns[0].name = 'id'
  tableForm.columns[0].dataType = 'int8'
  tableForm.columns[0].autoIncrement = true
  tableForm.indexes = []
  tableForm.dropColumns = []
  tableForm.dropIndexes = []
  Object.keys(idxColumnsModel).forEach((k) => delete idxColumnsModel[Number(k)])
  loadAuditPresets()
  tableModalVisible.value = true
}

function openEditTable() {
  if (!detail.value) return
  tableMode.value = 'edit'
  tableForm.tableName = detail.value.tableName
  tableForm.comment = detail.value.comment || ''
  tableForm.commentChanged = false
  tableForm.columns = []
  tableForm.indexes = []
  tableForm.dropColumns = []
  tableForm.dropIndexes = []
  Object.keys(idxColumnsModel).forEach((k) => delete idxColumnsModel[Number(k)])
  tableModalVisible.value = true
}

function addColumn() {
  tableForm.columns.push(newColumn())
}
function removeColumn(idx: number) {
  tableForm.columns.splice(idx, 1)
}
function addIndex() {
  const i = tableForm.indexes.length
  tableForm.indexes.push(newIndex())
  idxColumnsModel[i] = ''
}
function removeIndex(i: number) {
  tableForm.indexes.splice(i, 1)
  const rest: Record<number, string> = {}
  tableForm.indexes.forEach((_, j) => { rest[j] = idxColumnsModel[j > i ? j + 1 : j] || '' })
  Object.keys(idxColumnsModel).forEach((k) => delete idxColumnsModel[Number(k)])
  Object.assign(idxColumnsModel, rest)
}

// ---- 粘贴 SQL 解析 ----
const sqlImportVisible = ref(false)
const sqlImportText = ref('')
const sqlImporting = ref(false)
const sqlImportPlaceholder = `CREATE TABLE "biz"."biz_demo" (
  "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,
  "name" varchar(64),
  PRIMARY KEY ("id")
);
COMMENT ON TABLE "biz"."biz_demo" IS '示例';`

function openSqlImport() {
  sqlImportText.value = ''
  sqlImportVisible.value = true
}

async function doImportSql() {
  if (!sqlImportText.value.trim()) {
    message.warning('请先粘贴建表 SQL')
    return
  }
  sqlImporting.value = true
  try {
    const { data } = await parseCreateSql(sqlImportText.value)
    const parsed = data.result ?? data.data
    if (!parsed) throw new Error('解析结果为空')
    // 回填表名 / 注释
    tableForm.tableName = parsed.tableName || ''
    tableForm.comment = parsed.comment || ''
    // 回填字段：把 length/precision/scale 拼回字符串编辑模型
    tableForm.columns = (parsed.columns || []).map((c): ColumnDef => {
      let length: number | string | null = null
      if (c.dataType === 'numeric' && c.precision != null) {
        length = c.scale != null ? `${c.precision},${c.scale}` : String(c.precision)
      } else if (c.length != null) {
        length = c.length
      }
      return {
        name: c.name,
        dataType: c.dataType,
        length,
        precision: null,
        scale: null,
        nullable: c.nullable !== false,
        primaryKey: !!c.primaryKey,
        // varchar 等非整数类型不支持自增，自动纠正，避免建表时数据库报错
        autoIncrement: !!c.autoIncrement && supportsAutoIncrement(c.dataType),
        defaultValue: c.defaultValue || '',
        comment: c.comment || '',
      } as ColumnDef
    })
    // 回填索引
    tableForm.indexes = []
    Object.keys(idxColumnsModel).forEach((k) => delete idxColumnsModel[Number(k)])
    ;(parsed.indexes || []).forEach((idx, i) => {
      tableForm.indexes.push({
        name: idx.name || '', unique: !!idx.unique,
        columns: idx.columns || [], method: idx.method || 'btree',
      })
      idxColumnsModel[i] = (idx.columns || []).join(',')
    })
    sqlImportVisible.value = false
    message.success(`已解析 ${tableForm.columns.length} 个字段，请核对后预览`)
  } catch (e: unknown) {
    message.error((e as { message?: string })?.message || '解析失败，请检查 SQL 格式')
  } finally {
    sqlImporting.value = false
  }
}

/** 把索引字段字符串拆成数组，并把长度/精度字符串拆成 number */
function buildColumns(): ColumnDef[] {
  const cols = tableForm.columns.map((c) => {
    const col: ColumnDef = { ...c }
    if (typeof c.length === 'string') {
      const parts = (c.length as unknown as string).split(',').map((x) => Number(x.trim())).filter((n) => !isNaN(n))
      if (c.dataType === 'numeric') {
        col.precision = parts[0] ?? null
        col.scale = parts[1] ?? null
        col.length = null
      } else {
        col.length = parts[0] ?? null
      }
    }
    return col
  })
  // 新建表时，把选中的审计字段（后端配置）按配置顺序追加到末尾；编辑模式为增量，不适用
  if (tableMode.value === 'create') {
    const existing = new Set(cols.map((c) => c.name.trim().toLowerCase()))
    for (const p of auditPresets.value) {
      if (!auditFields.value.includes(p.columnName) || existing.has(p.columnName)) continue
      cols.push({
        name: p.columnName,
        dataType: p.dataType,
        length: p.length ?? null,
        precision: p.precision ?? null,
        scale: p.scale ?? null,
        nullable: p.nullable,
        primaryKey: false,
        autoIncrement: false,
        defaultValue: p.defaultValue ?? '',
        comment: p.comment ?? '',
      } as ColumnDef)
    }
  }
  return cols
}

function buildIndexes(): IndexDef[] {
  return tableForm.indexes.map((idx, i) => ({
    ...idx,
    columns: (idxColumnsModel[i] || '').split(',').map((s) => s.trim()).filter(Boolean),
  }))
}

async function submitTablePreview() {
  try {
    if (tableMode.value === 'create') {
      const payload: CreateTablePayload = {
        schema: currentSchema.value,
        tableName: (tableForm.tableName || '').trim(),
        comment: tableForm.comment,
        columns: buildColumns(),
        indexes: buildIndexes(),
      }
      const { data } = await previewCreateTable(payload)
      pendingCreate = payload
      pendingAlter = null
      applyPreview(data.result ?? data.data ?? null)
    } else {
      const payload: AlterTablePayload = {
        schema: currentSchema.value,
        tableName: tableForm.tableName,
        comment: tableForm.comment,
        commentChanged: tableForm.commentChanged,
        addColumns: buildColumns(),
        dropColumns: [...tableForm.dropColumns],
        addIndexes: buildIndexes(),
        dropIndexes: [...tableForm.dropIndexes],
      }
      const { data } = await previewAlterTable(payload)
      pendingAlter = payload
      pendingCreate = null
      applyPreview(data.result ?? data.data ?? null)
    }
  } catch (e) {
    message.error('预览失败：' + (e as Error).message)
  }
}

// ---- SQL 预览 + 执行 ----
const previewVisible = ref(false)
const preview = ref<SqlPreview | null>(null)
const executing = ref(false)
let pendingCreate: CreateTablePayload | null = null
let pendingAlter: AlterTablePayload | null = null

function applyPreview(data: SqlPreview | null) {
  if (!data) {
    message.error('预览返回为空')
    return
  }
  preview.value = data
  tableModalVisible.value = false
  previewVisible.value = true
}

function confirmExecute() {
  const danger = (pendingAlter?.dropColumns?.length || 0) > 0 || (pendingAlter?.dropIndexes?.length || 0) > 0
  const doIt = async () => {
    executing.value = true
    try {
      if (pendingCreate) {
        await createTable(pendingCreate)
        message.success('建表成功')
      } else if (pendingAlter) {
        await alterTable(pendingAlter)
        message.success('表结构更新成功')
      }
      previewVisible.value = false
      await reloadTables()
      if (detail.value && pendingAlter) {
        await selectTable({ tableName: pendingAlter.tableName } as TableItem)
      }
    } catch (e) {
      message.error('执行失败：' + (e as Error).message)
    } finally {
      executing.value = false
    }
  }
  if (danger) {
    Modal.confirm({
      title: '危险操作确认',
      content: '该变更包含删除字段/索引，数据不可恢复。确定继续执行吗？',
      okText: '确定执行',
      cancelText: '再想想',
      okType: 'danger',
      onOk: doIt,
    })
  } else {
    doIt()
  }
}

// ---- 列表加载 ----
async function loadSchemas() {
  schemaLoading.value = true
  try {
    const { data } = await listSchemas()
    schemas.value = data.result ?? data.data ?? []
    if (!currentSchema.value && schemas.value.length) {
      currentSchema.value = schemas.value[0].name
    }
    await loadTables()
  } catch (e) {
    message.error('加载 schema 列表失败：' + (e as Error).message)
  } finally {
    schemaLoading.value = false
  }
}

async function loadTables() {
  if (!currentSchema.value) {
    tables.value = []
    return
  }
  tableLoading.value = true
  try {
    const { data } = await listTables(currentSchema.value, query.keyword || undefined)
    tables.value = data.result ?? data.data ?? []
    if (currentTable.value && !tables.value.some((t) => t.tableName === currentTable.value)) {
      clearDetail()
    }
  } catch (e) {
    message.error('加载表列表失败：' + (e as Error).message)
  } finally {
    tableLoading.value = false
  }
}

function reloadTables() { return loadTables() }
function onSchemaChange() { clearDetail(); return loadTables() }
function clearDetail() { detail.value = null; currentTable.value = '' }

async function selectTable(item: TableItem) {
  currentTable.value = item.tableName
  detailLoading.value = true
  activeTab.value = 'columns'
  try {
    const { data } = await getTableDetail(currentSchema.value, item.tableName)
    detail.value = data.result ?? data.data ?? null
  } catch (e) {
    message.error('加载表详情失败：' + (e as Error).message)
    detail.value = null
  } finally {
    detailLoading.value = false
  }
}

useAutoQuery(query, () => { loadTables() })

// ---- 工具 ----
async function copyText(text: string) {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    message.success('SQL 已复制到剪贴板')
  } catch {
    const ta = document.createElement('textarea')
    ta.value = text
    ta.style.position = 'fixed'
    ta.style.opacity = '0'
    document.body.appendChild(ta)
    ta.select()
    const ok = document.execCommand('copy')
    document.body.removeChild(ta)
    message.success(ok ? 'SQL 已复制' : '复制失败，请手动选择文本')
  }
}

function downloadSql() {
  if (!detail.value?.createSql) return
  const blob = new Blob([detail.value.createSql], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${currentSchema.value}.${detail.value.tableName}.sql`
  link.click()
  URL.revokeObjectURL(url)
}

// ---- 初始化 ----
loadSchemas()
listColumnTypes().then(({ data }) => { columnTypes.value = data.result ?? data.data ?? [] }).catch(() => {})
</script>

<style scoped>
.dt-row { min-height: 620px; }
.dt-col { min-width: 0; }
.dt-card { height: 100%; min-height: 620px; }
.card-title { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.schema-select { width: 200px; }
.card-title { font-size: 14px; }
.schema-select :deep(.ant-select-selector),
.table-toolbar :deep(.ant-input) { font-size: 14px; }
.edit-btn { margin-left: auto; }
.table-toolbar { display: flex; gap: 8px; margin-bottom: 10px; }
.table-toolbar .ant-input { flex: 1; }
.table-list { max-height: 520px; overflow-y: auto; }
.table-item { cursor: pointer; padding: 8px 10px; transition: background 0.15s; }
.table-item:hover { background: var(--app-primary-soft); }
.table-item.active { background: var(--app-primary-soft); border-left: 3px solid var(--app-primary); }
.table-name { font-weight: 600; color: var(--app-ink-strong); }
.table-meta { color: var(--app-muted); font-size: 12px; }
.arrow { color: var(--app-muted); }
.col-name { font-weight: 600; }
.mini-tag { margin-left: 6px; transform: scale(0.9); }
.mono { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 12px; }
.dim { color: var(--app-muted); }
.ddl-preview { margin-bottom: 12px; }
.ddl-toolbar { margin-top: 10px; display: flex; justify-content: flex-end; }
.modal-title-row { display: flex; align-items: center; justify-content: space-between; width: 100%; }
.sql-import-area { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 13px; line-height: 1.6; }
.hint-tag { color: var(--app-muted); font-size: 13px; }
.form-pad { padding-top: 12px; }
.form-hint { color: var(--app-muted); font-size: 13px; }
.edit-alert { margin-bottom: 16px; }
.sec-divider { margin: 12px 0 16px; font-size: 15px; }
.sec-label { font-size: 14px; color: var(--app-ink); margin-bottom: 10px; font-weight: 600; }
.check-col { display: flex; flex-direction: column; gap: 8px; max-height: 150px; overflow: auto; font-size: 14px; }
/* 内部表单区滚动，弹窗外层固定不滚（高度留给 :deep 版控制） */
.table-form { flex: 1; min-height: 0; overflow-y: auto; padding-right: 10px; font-size: 14px; }
.table-form :deep(.ant-form-item-label > label) { font-size: 14px; }
.table-form :deep(.ant-input),
.table-form :deep(.ant-select-selection-item),
.table-form :deep(.ant-select-selection-placeholder) { font-size: 14px; }
.col-editor { border: 1px solid var(--app-line); border-radius: 8px; padding: 14px; }
.col-head, .col-row {
  display: grid;
  grid-template-columns: 1.1fr 1fr 1fr 56px 56px 56px 1fr 1fr 40px;
  gap: 10px; align-items: center; margin-bottom: 10px;
}
.col-head { font-size: 13px; color: var(--app-muted); font-weight: 600; }
.idx-head, .idx-row { grid-template-columns: 1.2fr 1.6fr 72px 1fr 40px; }
.add-row { width: 100%; margin-top: 8px; height: 36px; font-size: 14px; }
.type-hint { color: var(--app-muted); font-size: 13px; margin-top: 12px; }
.audit-box { border: 1px solid var(--app-line); border-radius: 8px; padding: 14px; margin-top: 16px; }
.audit-grid { display: flex; flex-direction: column; align-items: flex-start; gap: 10px; }
.audit-item { display: flex; align-items: center; gap: 8px; font-size: 14px; }
.audit-type { color: var(--app-muted); font-size: 12px; }
.audit-comment { color: var(--app-muted); font-size: 12px; margin-left: 4px; }
.preview-label { font-size: 13px; font-weight: 600; margin: 10px 0 6px; }
.preview-alert { margin-bottom: 12px; }
.preview-footer { display: flex; align-items: center; gap: 12px; margin-top: 10px; }
.comment-check { margin-top: 6px; font-size: 12px; color: var(--app-muted); }
</style>

<!-- 建表弹窗被 teleport 到 body，需非 scoped 样式按类名精确控制：外层固定、仅表单区滚动 -->
<style>
.table-modal .ant-modal-content {
  display: flex;
  flex-direction: column;
  max-height: 88vh;
}
.table-modal .ant-modal-header {
  flex: none;
}
.table-modal .ant-modal-body {
  flex: 1;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.table-modal .ant-modal-footer {
  flex: none;
}
/* SQL 预览弹窗：外层固定，内容区滚动，宽度在模板里设为 1000 */
.preview-modal .ant-modal-content {
  display: flex;
  flex-direction: column;
  max-height: 86vh;
}
.preview-modal .ant-modal-header,
.preview-modal .ant-modal-footer {
  flex: none;
}
.preview-modal .ant-modal-body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}
</style>
