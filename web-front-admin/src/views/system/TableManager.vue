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
              placeholder="表名关键字"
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
                  <template #title>
                    <a-tooltip v-if="item.comment" :title="item.comment" :overlay-inner-style="{ whiteSpace: 'pre-wrap', maxWidth: '420px' }">
                      <div class="table-name">{{ item.tableName }}</div>
                    </a-tooltip>
                    <div v-else class="table-name">{{ item.tableName }}</div>
                  </template>
                  <template #description>
                    <a-tooltip v-if="item.comment" :title="item.comment" :overlay-inner-style="{ whiteSpace: 'pre-wrap', maxWidth: '420px' }">
                      <div class="table-meta">{{ oneLine(item.comment) }} · {{ item.columnCount }} 字段</div>
                    </a-tooltip>
                    <div v-else class="table-meta">无描述 · {{ item.columnCount }} 字段</div>
                  </template>
                </a-list-item-meta>
                <template #actions>
                  <template v-if="currentSchemaEditable">
                    <a-tooltip title="删除表">
                      <a-button type="text" size="small" danger @click.stop="requestDrop(item)"><DeleteOutlined /></a-button>
                    </a-tooltip>
                  </template>
                  <RightOutlined v-else class="arrow" />
                </template>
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
              <a-tag v-if="detail?.comment" color="processing">{{ detail.comment }}</a-tag>
              <a-tag v-if="!currentSchemaEditable && detail" color="default">只读</a-tag>
              <a-button
                v-if="detail && currentSchemaEditable"
                type="primary"
                class="edit-btn"
                @click="openEditTable"
              >
                <EditOutlined /> 编辑表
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
                        <a-tag :color="!record.nullable ? 'red' : 'default'">
                          {{ !record.nullable ? '是' : '否' }}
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
          <span>{{ tableMode === 'create' ? '新建表' : '编辑表' }}</span>
          <a-button v-if="tableMode === 'create'" type="link" size="small" @click="openSqlImport">
            <ImportOutlined /> 粘贴 SQL 解析
          </a-button>
        </div>
      </template>
      <a-form layout="vertical" class="table-form">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-form-item label="表名">
              <a-tooltip v-if="tableMode === 'edit' && tableForm.tableName !== originalTableName" :title="`原表名：${originalTableName}`">
                <a-input v-model:value="tableForm.tableName" placeholder="例如 biz_order" class="changed-highlight" />
              </a-tooltip>
              <a-input v-else v-model:value="tableForm.tableName" placeholder="例如 biz_order" />
              <span v-if="tableMode === 'edit' && tableForm.tableName !== originalTableName" class="form-hint">
                改名将在保存时与其他结构变更在同一事务内完成
              </span>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="表注释">
              <a-tooltip
                :title="tableForm.comment || undefined"
                :overlay-inner-style="{ whiteSpace: 'pre-wrap', maxWidth: '420px' }"
              >
                <a-input
                  :value="commentSummary"
                  readonly
                  placeholder="点击编辑表注释（支持多行）"
                  class="comment-trigger"
                  :class="{ 'changed-highlight': tableMode === 'edit' && tableForm.comment !== originalComment }"
                  @click="openCommentModal"
                >
                  <template #suffix><EditOutlined class="dim" /></template>
                </a-input>
              </a-tooltip>
            </a-form-item>
          </a-col>
        </a-row>

        <!-- ==================== 编辑模式：Tab 分组（字段 / 索引） ==================== -->
        <a-tabs v-if="tableMode === 'edit'" v-model:activeKey="editTab" class="edit-tabs">
          <a-tab-pane key="columns" tab="字段">
            <div class="field-toolbar">
              <span class="sec-label">现有字段（勾选后点「删除选中」）</span>
              <a-popconfirm
                title="确认删除选中的字段？删除不可恢复。"
                ok-text="确认删除"
                cancel-text="取消"
                ok-type="danger"
                :disabled="!pendingDropSelection.length"
                @confirm="confirmDropColumns"
              >
                <a-button type="primary" danger size="small" :disabled="!pendingDropSelection.length">
                  <DeleteOutlined /> 删除选中（{{ pendingDropSelection.length }}）
                </a-button>
              </a-popconfirm>
            </div>
            <a-table
              row-key="name"
              size="small"
              :columns="existingColumnColumns"
              :data-source="existingFields"
              :pagination="false"
              :row-selection="{ selectedRowKeys: pendingDropSelection, onChange: onDropColumnChange, getCheckboxProps: onDropCheckboxProps }"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'index'"><span class="dim">{{ existingFields.indexOf(record as EditableField) + 1 }}</span></template>
                <template v-else-if="column.key === 'name'"><span class="col-name" :class="{ 'line-through': tableForm.dropColumns.includes(record.name) }">{{ record.name }}</span><a-tag v-if="tableForm.dropColumns.includes(record.name)" color="red" class="mini-tag">待删除</a-tag></template>
                <template v-else-if="column.key === 'dataType'">
                  <a-tooltip v-if="fldChanged(record.name, 'dataType') || fldChanged(record.name, 'length')" :title="`原类型：${origFld(record.name, 'dataType')}  原长度：${origFld(record.name, 'length')}`">
                    <a-select v-model:value="record.dataType" size="small" style="width:100%" class="changed-highlight" :disabled="tableForm.dropColumns.includes(record.name)">
                      <a-select-option v-for="t in columnTypes" :key="t.value" :value="t.value">{{ t.value }}</a-select-option>
                    </a-select>
                  </a-tooltip>
                  <a-select v-else v-model:value="record.dataType" size="small" style="width:100%" :disabled="tableForm.dropColumns.includes(record.name)">
                    <a-select-option v-for="t in columnTypes" :key="t.value" :value="t.value">{{ t.value }}</a-select-option>
                  </a-select>
                </template>
                <template v-else-if="column.key === 'length'">
                  <a-tooltip v-if="fldChanged(record.name, 'dataType') || fldChanged(record.name, 'length')" :title="`原长度：${origFld(record.name, 'length')}`">
                    <a-input v-model:value="record.length" size="small" placeholder="-" class="changed-highlight" :disabled="tableForm.dropColumns.includes(record.name) || !needsParam(record.dataType)" />
                  </a-tooltip>
                  <a-input v-else v-model:value="record.length" size="small" placeholder="-" :disabled="tableForm.dropColumns.includes(record.name) || !needsParam(record.dataType)" />
                </template>
                <template v-else-if="column.key === 'nullable'">
                  <a-tooltip v-if="fldChanged(record.name, 'nullable')" :title="`原非空：${!originalFields.find(o => o.name === record.name)?.nullable ? '是' : '否'}`">
                    <span class="changed-highlight inline-changed"><a-checkbox :checked="!record.nullable" :disabled="tableForm.dropColumns.includes(record.name) || record.primaryKey" @change="onEditNotNullChange(record as EditableField, $event.target.checked)" /></span>
                  </a-tooltip>
                  <a-checkbox v-else :checked="!record.nullable" :disabled="tableForm.dropColumns.includes(record.name) || record.primaryKey" @change="onEditNotNullChange(record as EditableField, $event.target.checked)" />
                </template>
                <template v-else-if="column.key === 'defaultValue'">
                  <a-auto-complete
                    v-model:value="record.defaultValue"
                    size="small"
                    placeholder="默认值"
                    :options="defaultValueOptions(record.dataType)"
                    :get-popup-container="popupToBody"
                    :dropdown-match-select-width="false"
                    dropdown-class-name="default-value-dropdown"
                    :class="fldChanged(record.name, 'defaultValue') ? 'changed-highlight' : ''"
                    :disabled="tableForm.dropColumns.includes(record.name)"
                    allow-clear
                  />
                </template>
                <template v-else-if="column.key === 'comment'">
                  <a-tooltip v-if="fldChanged(record.name, 'comment')" :title="`原注释：${origFld(record.name, 'comment')}`">
                    <a-input v-model:value="record.comment" size="small" placeholder="-" class="changed-highlight" :disabled="tableForm.dropColumns.includes(record.name)" />
                  </a-tooltip>
                  <a-input v-else v-model:value="record.comment" size="small" placeholder="-" :disabled="tableForm.dropColumns.includes(record.name)" />
                </template>
                <template v-else-if="column.key === 'primaryKey'">
                  <a-tooltip v-if="pkChanged(record.name)" :title="`原主键：${originalPrimaryKeys.includes(record.name) ? '是' : '否'}`">
                    <span class="changed-highlight inline-changed"><a-checkbox v-model:checked="record.primaryKey" :disabled="tableForm.dropColumns.includes(record.name)" @change="onEditPkChange(record as EditableField)" /></span>
                  </a-tooltip>
                  <a-checkbox v-else v-model:checked="record.primaryKey" :disabled="tableForm.dropColumns.includes(record.name)" @change="onEditPkChange(record as EditableField)" />
                </template>
              </template>
            </a-table>

            <a-divider orientation="left" class="sec-divider">新增字段</a-divider>
            <div class="col-editor">
              <div class="col-head col-head-sortable">
                <span></span><span>字段名</span><span>类型</span><span>长度/精度</span><span>非空</span>
                <span>主键</span><span>主键生成</span><span>默认值</span><span>描述</span><span></span>
              </div>
              <draggable v-model="tableForm.columns" item-key="__uid" handle=".drag-handle" ghost-class="col-ghost" :animation="150">
                <template #item="{ element: col, index: idx }">
              <div :key="col.__uid" class="col-row">
                <span class="drag-handle" title="拖拽调整顺序"><HolderOutlined /></span>
                <a-input v-model:value="col.name" placeholder="字段名" />
                <a-select v-model:value="col.dataType" placeholder="类型" @change="onColumnTypeChange(col)">
                  <a-select-option v-for="t in columnTypes" :key="t.value" :value="t.value">{{ t.value }}</a-select-option>
                </a-select>
                <a-input v-model:value="col.length" placeholder="n 或 p,s" :disabled="!needsParam(col.dataType)" />
                <a-checkbox :checked="!col.nullable" :disabled="col.primaryKey" @change="onNotNullChange(col, $event.target.checked)" />
                <a-checkbox v-model:checked="col.primaryKey" @change="onPrimaryKeyChange(col)" />
                <a-select
                  :value="pkStrategyOf(col)"
                  size="small"
                  placeholder="生成方式"
                  style="width:100%"
                  :disabled="!col.primaryKey"
                  @change="onPkStrategyChange(col, $event)"
                >
                  <a-select-option value="none">无（手动）</a-select-option>
                  <a-select-option value="identity">自增</a-select-option>
                  <a-select-option value="uuid">UUID</a-select-option>
                </a-select>
                <a-auto-complete
                  v-model:value="col.defaultValue"
                  placeholder="默认值(可选)"
                  :options="defaultValueOptions(col.dataType)"
                  :get-popup-container="popupToBody"
                  :dropdown-match-select-width="false"
                  dropdown-class-name="default-value-dropdown"
                  :disabled="col.autoIncrement"
                  allow-clear
                />
                <a-input v-model:value="col.comment" placeholder="描述" />
                <span class="col-actions">
                  <a-tooltip title="上移"><a-button type="text" size="small" :disabled="idx === 0" @click="moveColumn(idx, -1)"><UpOutlined /></a-button></a-tooltip>
                  <a-tooltip title="下移"><a-button type="text" size="small" :disabled="idx === tableForm.columns.length - 1" @click="moveColumn(idx, 1)"><DownOutlined /></a-button></a-tooltip>
                  <a-button type="text" danger @click="removeColumn(idx)"><DeleteOutlined /></a-button>
                </span>
              </div>
                </template>
              </draggable>
              <a-button type="dashed" class="add-row" @click="addColumn"><PlusOutlined /> 添加字段</a-button>
            </div>
          </a-tab-pane>

          <a-tab-pane key="indexes" tab="索引">
            <div class="sec-label">现有索引（勾选要删除的）</div>
            <a-checkbox-group v-model:value="tableForm.dropIndexes" class="check-col">
              <a-checkbox
                v-for="i in (detail?.indexes || []).filter(x => !x.name.endsWith('_pkey'))"
                :key="i.name"
                :value="i.name"
              >{{ i.name }}</a-checkbox>
              <span v-if="!(detail?.indexes || []).some(x => !x.name.endsWith('_pkey'))" class="dim">无索引</span>
            </a-checkbox-group>

            <a-divider orientation="left" class="sec-divider">新增索引</a-divider>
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
              <a-button type="dashed" class="add-row" @click="addIndex"><PlusOutlined /> 添加索引</a-button>
            </div>
          </a-tab-pane>

          <a-tab-pane key="fk" tab="外键">
            <div class="sec-label">现有外键（勾选要删除的）</div>
            <a-checkbox-group v-model:value="tableForm.dropForeignKeys" class="check-col">
              <a-checkbox v-for="fk in (detail?.foreignKeys || [])" :key="fk.name" :value="fk.name">
                {{ fk.name }} <span class="mono dim">→ {{ fk.refSchema }}.{{ fk.refTable }}({{ fk.refColumns }})</span>
              </a-checkbox>
              <span v-if="!(detail?.foreignKeys || []).length" class="dim">无外键</span>
            </a-checkbox-group>

            <a-divider orientation="left" class="sec-divider">新增外键</a-divider>
            <div class="col-editor">
              <div v-for="(fk, i) in tableForm.foreignKeys" :key="i" class="fk-editor-item">
                <a-row :gutter="8">
                  <a-col :span="8">
                    <a-input v-model:value="fk.name" placeholder="约束名（可空自动生成）" />
                  </a-col>
                  <a-col :span="16">
                    <a-input v-model:value="fk.columns" placeholder="本表列（逗号分隔，多列用逗号）" />
                  </a-col>
                </a-row>
                <a-row :gutter="8" class="fk-row2">
                  <a-col :span="7">
                    <a-input v-model:value="fk.refSchema" placeholder="引用 schema" />
                  </a-col>
                  <a-col :span="7">
                    <a-input v-model:value="fk.refTable" placeholder="引用表" />
                  </a-col>
                  <a-col :span="6">
                    <a-input v-model:value="fk.refColumns" placeholder="引用列" />
                  </a-col>
                  <a-col :span="2">
                    <a-button type="text" danger @click="removeForeignKey(i)"><DeleteOutlined /></a-button>
                  </a-col>
                </a-row>
                <a-row :gutter="8" class="fk-row2">
                  <a-col :span="12">
                    删除规则：<a-select v-model:value="fk.onDelete" style="width: calc(100% - 70px)" :options="fkRuleOptions" />
                  </a-col>
                  <a-col :span="12">
                    更新规则：<a-select v-model:value="fk.onUpdate" style="width: calc(100% - 70px)" :options="fkRuleOptions" />
                  </a-col>
                </a-row>
              </div>
              <a-button type="dashed" class="add-row" @click="addForeignKey"><PlusOutlined /> 添加外键</a-button>
            </div>
          </a-tab-pane>
        </a-tabs>

        <!-- ==================== 新建模式：字段 / 审计 / 索引 平铺 ==================== -->
        <template v-if="tableMode === 'create'">
        <!-- 字段定义 -->
        <a-divider orientation="left" class="sec-divider">
          {{ tableMode === 'create' ? '字段定义' : '新增字段' }}
        </a-divider>
        <div class="col-editor">
          <div class="col-head col-head-sortable">
            <span></span><span>字段名</span><span>类型</span><span>长度/精度</span><span>非空</span>
            <span>主键</span><span>主键生成</span><span>默认值</span><span>描述</span><span></span>
          </div>
          <draggable v-model="tableForm.columns" item-key="__uid" handle=".drag-handle" ghost-class="col-ghost" :animation="150">
            <template #item="{ element: col, index: idx }">
          <div :key="col.__uid" class="col-row">
            <span class="drag-handle" title="拖拽调整顺序"><HolderOutlined /></span>
            <a-input v-model:value="col.name" placeholder="字段名" />
            <a-select v-model:value="col.dataType" placeholder="类型" @change="onColumnTypeChange(col)">
              <a-select-option v-for="t in columnTypes" :key="t.value" :value="t.value">{{ t.value }}</a-select-option>
            </a-select>
            <a-input
              v-model:value="col.length"
              placeholder="n 或 p,s"
              :disabled="!needsParam(col.dataType)"
            />
            <a-checkbox :checked="!col.nullable" :disabled="col.primaryKey" @change="onNotNullChange(col, $event.target.checked)" />
            <a-checkbox v-model:checked="col.primaryKey" @change="onPrimaryKeyChange(col)" />
            <a-select
              :value="pkStrategyOf(col)"
              size="small"
              placeholder="生成方式"
              style="width:100%"
              :disabled="!col.primaryKey"
              @change="onPkStrategyChange(col, $event)"
            >
              <a-select-option value="none">无（手动）</a-select-option>
              <a-select-option value="identity">自增</a-select-option>
              <a-select-option value="uuid">UUID</a-select-option>
            </a-select>
            <a-auto-complete
              v-model:value="col.defaultValue"
              placeholder="默认值(可选)"
              :options="defaultValueOptions(col.dataType)"
              :get-popup-container="popupToBody"
              :dropdown-match-select-width="false"
              dropdown-class-name="default-value-dropdown"
              :disabled="col.autoIncrement"
              allow-clear
            />
            <a-input v-model:value="col.comment" placeholder="描述" />
            <span class="col-actions">
              <a-tooltip title="上移">
                <a-button type="text" size="small" :disabled="idx === 0" @click="moveColumn(idx, -1)"><UpOutlined /></a-button>
              </a-tooltip>
              <a-tooltip title="下移">
                <a-button type="text" size="small" :disabled="idx === tableForm.columns.length - 1" @click="moveColumn(idx, 1)"><DownOutlined /></a-button>
              </a-tooltip>
              <a-button type="text" danger @click="removeColumn(idx)"><DeleteOutlined /></a-button>
            </span>
          </div>
            </template>
          </draggable>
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
        </template>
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
      @cancel="onBackToEdit"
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

    <!-- ============ 表注释编辑弹窗（支持多行） ============ -->
    <a-modal
      v-model:open="commentModalVisible"
      title="编辑表注释"
      :width="640"
      ok-text="确定"
      cancel-text="取消"
      @ok="confirmComment"
    >
      <a-alert
        v-if="tableMode === 'edit' && originalComment"
        type="info"
        show-icon
        class="edit-alert"
        :message="`原注释：${originalComment}`"
      />
      <a-textarea
        v-model:value="commentDraft"
        :rows="10"
        placeholder="输入表的中文描述，支持换行"
        class="sql-import-area"
      />
      <div class="preview-footer">
        <a-button size="small" v-if="commentDraft" @click="commentDraft = ''">清空</a-button>
        <span class="dim">可输入多行，保存时写入 COMMENT ON TABLE</span>
      </div>
    </a-modal>

  </div>
</template>

<script setup lang="ts">
import { computed, h, reactive, ref } from 'vue'
import { message, Modal } from 'ant-design-vue'
import draggable from 'vuedraggable'
import {
  CopyOutlined,
  DeleteOutlined,
  ExclamationCircleFilled,
  DownOutlined,
  DownloadOutlined,
  EditOutlined,
  HolderOutlined,
  ImportOutlined,
  PlusOutlined,
  ReloadOutlined,
  RightOutlined,
  UpOutlined,
} from '@ant-design/icons-vue'
import SqlCode from '@/components/SqlCode.vue'
import {
  alterTable,
  createSchema,
  createTable,
  dropTable,
  previewDropTable,
  type TableOpPayload,
  getTableDetail,
  listColumnTypes,
  listSchemas,
  listTables,
  parseCreateSql,
  previewAlterTable,
  previewCreateTable,
  type AlterTablePayload,
  type ColumnDef,
  type ColumnItem,
  type CreateTablePayload,
  type IndexDef,
  type ModifyColumn,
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
  { title: '非空', key: 'nullable', width: 80 },
  { title: '默认值', key: 'defaultValue', width: 150 },
  { title: '描述', key: 'comment' },
]
/** 编辑表结构时可编辑字段模型（现有字段的可编辑副本 + 改动标记） */
interface EditableField {
  name: string
  dataType: string        // 逻辑类型（前端下拉值）
  length: string          // 长度/精度字符串，如 64 或 10,2
  nullable: boolean
  defaultValue: string
  comment: string
  primaryKey: boolean
  autoIncrement: boolean
}

/** 编辑表结构：主键强制非空；取消非空则取消主键 */
function onEditPkChange(f: EditableField) {
  if (f.primaryKey) f.nullable = false
}
/** checked=true 表示勾选「非空」-> nullable=false */
function onEditNotNullChange(f: EditableField, checked: boolean) {
  f.nullable = !checked
  if (!checked && f.primaryKey) f.primaryKey = false
}
type FieldSnapshot = Omit<EditableField, 'primaryKey' | 'autoIncrement'>
const existingFields = ref<EditableField[]>([])
// 原始快照：提交时对比出真正变化的属性，无需在每次输入时打标记
const originalFields = ref<FieldSnapshot[]>([])
// 原始主键列集合：对比出主键是否被改动
const originalPrimaryKeys = ref<string[]>([])

// PG information_schema 原始类型 -> 前端逻辑类型
function normalizeDbType(raw: string): string {
  const t = (raw || '').toLowerCase()
  if (t.includes('character varying') || t === 'varchar') return 'varchar'
  if (t === 'character' || t === 'char') return 'char'
  if (t === 'text') return 'text'
  if (t === 'smallint') return 'int2'
  if (t === 'integer' || t === 'int') return 'int4'
  if (t === 'bigint') return 'int8'
  if (t === 'numeric' || t === 'decimal') return 'numeric'
  if (t === 'boolean' || t === 'bool') return 'bool'
  if (t === 'date') return 'date'
  if (t.includes('without time zone')) return 'timestamp'
  if (t.includes('with time zone')) return 'timestamptz'
  if (t === 'jsonb' || t === 'json') return 'jsonb'
  if (t === 'uuid') return 'uuid'
  return t
}

/** 编辑表结构时展示现有字段的列（可编辑类型/长度/非空/默认值/注释） */
const existingColumnColumns = [
  { title: '#', key: 'index', width: 40, customRender: ({ index }: { index: number }) => index + 1 },
  { title: '字段名', key: 'name', width: 130 },
  { title: '类型', key: 'dataType', width: 110 },
  { title: '长度/精度', key: 'length', width: 90 },
  { title: '非空', key: 'nullable', width: 56 },
  { title: '默认值', key: 'defaultValue', width: 110 },
  { title: '注释', key: 'comment', width: 150 },
  { title: '主键', key: 'primaryKey', width: 56 },
]
// 勾选是「待删除」的临时态，点删除按钮后才真正移入 dropColumns
const pendingDropSelection = ref<string[]>([])
function onDropColumnChange(keys: readonly (string | number)[]) {
  pendingDropSelection.value = keys.map(String)
}
// 已标记删除的字段禁用再次勾选
function onDropCheckboxProps(record: { name: string }) {
  return { disabled: tableForm.dropColumns.includes(record.name) }
}
function confirmDropColumns() {
  const set = new Set([...tableForm.dropColumns, ...pendingDropSelection.value])
  tableForm.dropColumns = [...set]
  pendingDropSelection.value = []
}

/** 现有字段进入编辑态：从详情字段复制一份可编辑副本 */
function initExistingFields() {
  const fields: EditableField[] = (detail.value?.columns || []).map((c: ColumnItem) => {
    const dtype = normalizeDbType(c.dataType)
    let length = ''
    if (dtype === 'numeric' && c.precision != null) {
      length = c.scale != null ? `${c.precision},${c.scale}` : String(c.precision)
    } else if (c.maxLength != null) {
      length = String(c.maxLength)
    }
    return {
      name: c.name, dataType: dtype, length,
      nullable: !!c.nullable, defaultValue: c.defaultValue || '', comment: c.comment || '',
      primaryKey: !!c.primaryKey, autoIncrement: !!c.autoIncrement,
    }
  })
  existingFields.value = fields
  originalFields.value = fields.map((f) => ({
    name: f.name, dataType: f.dataType, length: f.length,
    nullable: f.nullable, defaultValue: f.defaultValue, comment: f.comment,
  }))
  originalPrimaryKeys.value = fields.filter((f) => f.primaryKey).map((f) => f.name)
}

// ============ 改动高亮（编辑时直观看到改了什么） ============
const origFieldMap = computed(() => new Map(originalFields.value.map((o) => [o.name, o])))
/** 字段某属性是否相对原始值变化；prop 为 FieldSnapshot 的键 */
function fldChanged(name: string, prop: keyof FieldSnapshot): boolean {
  const o = origFieldMap.value.get(name)
  if (!o) return false
  const f = existingFields.value.find((x) => x.name === name)
  if (!f) return false
  return (f as unknown as Record<string, unknown>)[prop] !== (o as unknown as Record<string, unknown>)[prop]
}
/** 字段原始值（用于 tooltip 显示） */
function origFld(name: string, prop: keyof FieldSnapshot): string {
  const o = origFieldMap.value.get(name)
  if (!o) return ''
  const v = (o as unknown as Record<string, unknown>)[prop]
  return prop === 'nullable' ? (v ? '可空' : '非空') : (v === '' || v == null ? '（空）' : String(v))
}
/** 主键勾选是否变化 */
function pkChanged(name: string): boolean {
  const f = existingFields.value.find((x) => x.name === name)
  if (!f) return false
  return f.primaryKey !== originalPrimaryKeys.value.includes(name)
}
/** 主键变动才提交目标主键列；未变返回 undefined（后端不动主键） */
function buildPrimaryKeys(): string[] | undefined {
  const current = existingFields.value.filter((f) => f.primaryKey && !tableForm.dropColumns.includes(f.name)).map((f) => f.name)
  const orig = originalPrimaryKeys.value
  const changed = current.length !== orig.length || current.some((k) => !orig.includes(k))
  return changed ? current : undefined
}

/** 对比原始快照，只提交真正变化的属性（未变的属性省略，后端视为不改） */
function buildModifyColumns(): ModifyColumn[] {
  const origMap = new Map(originalFields.value.map((o) => [o.name, o]))
  const mods: ModifyColumn[] = []
  for (const f of existingFields.value) {
    if (tableForm.dropColumns.includes(f.name)) continue
    const o = origMap.get(f.name)
    if (!o) continue
    const m: ModifyColumn = { name: f.name }
    let changed = false
    // 类型 + 长度/精度视为一组变化
    if (f.dataType !== o.dataType || f.length !== o.length) {
      m.dataType = f.dataType
      if (f.dataType === 'numeric') {
        const parts = (f.length || '').split(',').map((x) => Number(x.trim())).filter((n) => !isNaN(n))
        m.precision = parts[0] ?? null
        m.scale = parts[1] ?? null
      } else {
        m.length = f.length ? Number(f.length) : null
      }
      changed = true
    }
    if (f.nullable !== o.nullable) { m.nullable = f.nullable; changed = true }
    if (f.defaultValue !== o.defaultValue) { m.defaultValue = f.defaultValue; changed = true }
    if (f.comment !== o.comment) { m.comment = f.comment; changed = true }
    if (changed) mods.push(m)
  }
  return mods
}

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
/** 编辑模式 Tab：columns=字段，indexes=索引，fk=外键 */
const editTab = ref('columns')
type FkFormItem = { name: string; columns: string; refSchema: string; refTable: string; refColumns: string; onDelete: string; onUpdate: string }
const fkRuleOptions = [
  { label: 'NO ACTION', value: 'NO ACTION' }, { label: 'RESTRICT', value: 'RESTRICT' },
  { label: 'CASCADE', value: 'CASCADE' }, { label: 'SET NULL', value: 'SET NULL' },
  { label: 'SET DEFAULT', value: 'SET DEFAULT' },
]
function newForeignKey(): FkFormItem {
  return { name: '', columns: '', refSchema: 'public', refTable: '', refColumns: 'id', onDelete: 'NO ACTION', onUpdate: 'NO ACTION' }
}
const tableForm = reactive({
  tableName: '',
  comment: '',
  columns: [] as ColumnDef[],
  indexes: [] as IndexDef[],
  foreignKeys: [] as FkFormItem[],
  dropColumns: [] as string[],
  dropIndexes: [] as string[],
  dropForeignKeys: [] as string[],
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

let columnUidSeq = 0
function nextColumnUid() {
  columnUidSeq += 1
  return `col-${Date.now()}-${columnUidSeq}`
}

function newColumn(): ColumnDef {
  return {
    __uid: nextColumnUid(),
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

/** 下拉挂到 body，避免被弹窗/表格的 overflow 裁剪导致显示不全 */
function popupToBody() { return document.body }

/** 默认值快捷选项：按字段类型给出常用值，仍可直接输入任意表达式 */
function defaultValueOptions(type: string): Array<{ value: string; label: string }> {
  const t = (type || '').toLowerCase()
  const opts: Array<{ value: string; label: string }> = [
    { value: "''", label: '空字符串  \'\'' },
    { value: "' '", label: '空格  \' \'' },
  ]
  if (['int2', 'int4', 'int8', 'smallint', 'integer', 'bigint', 'numeric'].includes(t)) {
    opts.push({ value: '0', label: '数字 0' })
  }
  if (t === 'bool') {
    opts.push({ value: 'false', label: 'false' }, { value: 'true', label: 'true' })
  }
  if (['date', 'timestamp', 'timestamptz'].includes(t)) {
    opts.push({ value: 'now()', label: '当前时间 now()' })
  }
  if (t === 'uuid') {
    opts.push({ value: 'gen_random_uuid()', label: 'UUID  gen_random_uuid()' })
  }
  return opts
}

/** PostgreSQL 只有整数类型支持自增（IDENTITY） */
const INTEGER_TYPES = ['int2', 'int4', 'int8', 'smallint', 'integer', 'bigint']
function supportsAutoIncrement(type: string) {
  return INTEGER_TYPES.includes((type || '').toLowerCase())
}

type PkStrategy = 'none' | 'identity' | 'uuid'

/** 从字段当前状态反推主键生成策略（不加冗余字段） */
function pkStrategyOf(col: ColumnDef): PkStrategy {
  if (col.autoIncrement) return 'identity'
  if ((col.defaultValue || '').toLowerCase().includes('gen_random_uuid')) return 'uuid'
  return 'none'
}

/** 选择主键生成策略：自动配好类型/默认值/自增/非空 */
function onPkStrategyChange(col: ColumnDef, strategy: string) {
  if (strategy === 'identity') {
    // 自增仅支持整数类型；非整数自动切 int8
    if (!supportsAutoIncrement(col.dataType)) col.dataType = 'int8'
    col.autoIncrement = true
    col.defaultValue = ''
    col.nullable = false
  } else if (strategy === 'uuid') {
    // UUID 用 PG 原生 uuid 类型 + gen_random_uuid()，最规范
    col.dataType = 'uuid'
    col.length = null
    col.precision = null
    col.scale = null
    col.autoIncrement = false
    col.defaultValue = 'gen_random_uuid()'
    col.nullable = false
  } else {
    col.autoIncrement = false
    if ((col.defaultValue || '').toLowerCase().includes('gen_random_uuid')) col.defaultValue = ''
  }
}

/** 勾选主键则强制非空；取消主键则清掉生成策略 */
function onPrimaryKeyChange(col: ColumnDef) {
  if (col.primaryKey) {
    col.nullable = false
  } else if (pkStrategyOf(col) !== 'none') {
    onPkStrategyChange(col, 'none')
  }
}

/** checked=true 表示勾选「非空」-> nullable=false；取消非空时若为主键则取消主键 */
function onNotNullChange(col: ColumnDef, checked: boolean) {
  col.nullable = !checked
  if (!checked && col.primaryKey) {
    col.primaryKey = false
    if (pkStrategyOf(col) !== 'none') onPkStrategyChange(col, 'none')
  }
}

/** 手动改类型时：自增列改成非整数则取消自增 */
function onColumnTypeChange(col: ColumnDef) {
  if (col.autoIncrement && !supportsAutoIncrement(col.dataType)) {
    col.autoIncrement = false
  }
}

function openCreateTable() {
  tableMode.value = 'create'
  tableForm.tableName = ''
  tableForm.comment = ''
  tableForm.columns = [newColumn()]
  tableForm.columns[0].primaryKey = true
  tableForm.columns[0].nullable = false
  tableForm.columns[0].name = 'id'
  tableForm.columns[0].dataType = 'int8'
  tableForm.columns[0].autoIncrement = true
  tableForm.indexes = []
  tableForm.dropColumns = []
  tableForm.dropIndexes = []
  tableForm.foreignKeys = []
  tableForm.dropForeignKeys = []
  pendingDropSelection.value = []
  Object.keys(idxColumnsModel).forEach((k) => delete idxColumnsModel[Number(k)])
  loadAuditPresets()
  tableModalVisible.value = true
}

function openEditTable() {
  if (!detail.value) return
  editTab.value = 'columns'
  tableMode.value = 'edit'
  originalTableName.value = detail.value.tableName
  tableForm.tableName = detail.value.tableName
  originalComment.value = detail.value.comment || ''
  tableForm.comment = detail.value.comment || ''
  tableForm.columns = []
  tableForm.indexes = []
  tableForm.dropColumns = []
  tableForm.dropIndexes = []
  tableForm.foreignKeys = []
  tableForm.dropForeignKeys = []
  pendingDropSelection.value = []
  initExistingFields()
  Object.keys(idxColumnsModel).forEach((k) => delete idxColumnsModel[Number(k)])
  tableModalVisible.value = true
}

function addColumn() {
  tableForm.columns.push(newColumn())
}
function removeColumn(idx: number) {
  tableForm.columns.splice(idx, 1)
}
function moveColumn(idx: number, delta: number) {
  const target = idx + delta
  if (target < 0 || target >= tableForm.columns.length) return
  const list = tableForm.columns
  ;[list[idx], list[target]] = [list[target], list[idx]]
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
function addForeignKey() { tableForm.foreignKeys.push(newForeignKey()) }
function removeForeignKey(i: number) { tableForm.foreignKeys.splice(i, 1) }

/** 组装新增外键：约束名为空时按表名+列生成默认值（PG 的 ADD CONSTRAINT 必须有名字） */
function buildForeignKeys() {
  return tableForm.foreignKeys.map((fk) => {
    const cols = fk.columns.trim()
    const name = fk.name.trim() || `fk_${tableForm.tableName}_${cols.replace(/[^A-Za-z0-9_]+/g, '_')}`
    return {
      name,
      columns: cols,
      refSchema: fk.refSchema.trim() || 'public',
      refTable: fk.refTable.trim(),
      refColumns: fk.refColumns.trim() || 'id',
      onDelete: fk.onDelete,
      onUpdate: fk.onUpdate,
    }
  })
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
        __uid: nextColumnUid(),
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
    const { __uid, ...rest } = c
    const col: ColumnDef = { ...rest }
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
      pendingAlter = null; pendingDrop = null
      applyPreview(data.result ?? data.data ?? null)
    } else {
      const payload: AlterTablePayload = {
        schema: currentSchema.value,
        tableName: originalTableName.value,
        newTableName: tableForm.tableName !== originalTableName.value ? tableForm.tableName : undefined,
        comment: tableForm.comment,
        commentChanged: tableForm.comment !== originalComment.value,
        addColumns: buildColumns(),
        modifyColumns: buildModifyColumns(),
        primaryKeys: buildPrimaryKeys(),
        dropColumns: [...tableForm.dropColumns],
        addIndexes: buildIndexes(),
        dropIndexes: [...tableForm.dropIndexes],
        addForeignKeys: buildForeignKeys(),
        dropForeignKeys: [...tableForm.dropForeignKeys],
      }
      const { data } = await previewAlterTable(payload)
      pendingAlter = payload
      pendingCreate = null; pendingDrop = null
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
let pendingDrop: TableOpPayload | null = null

/** 打开编辑弹窗时的原始表名，用于判断改名与提示 */
const originalTableName = ref('')
/** 打开编辑弹窗时的原始表注释，用于判断注释是否被改动（含清空） */
const originalComment = ref('')

// ---- 表注释编辑弹窗（支持多行） ----
const commentModalVisible = ref(false)
const commentDraft = ref('')
/** 表单里只读展示的注释摘要：换行显示为 ↵，多行为空则显示空提示 */
/** 把多行注释压成单行摘要（换行/制表替换为空格并折叠） */
function oneLine(text: string | null | undefined): string {
  return (text || '').replace(/[\r\n\t]+/g, ' ').trim()
}
const commentSummary = computed(() => {
  if (!tableForm.comment) return ''
  return tableForm.comment.replace(/\r/g, '').replace(/\n/g, ' ↵ ')
})
function openCommentModal() {
  commentDraft.value = tableForm.comment || ''
  commentModalVisible.value = true
}
function confirmComment() {
  tableForm.comment = commentDraft.value
  commentModalVisible.value = false
}

async function requestDrop(item: TableItem) {
  try {
    const payload: TableOpPayload = { schema: currentSchema.value, table: item.tableName }
    const { data } = await previewDropTable(payload)
    pendingDrop = payload
    pendingCreate = null; pendingAlter = null
    applyPreview(data.result ?? data.data ?? null)
  } catch (e) { message.error('预览失败：' + (e as Error).message) }
}

function applyPreview(data: SqlPreview | null) {
  if (!data) {
    message.error('预览返回为空')
    return
  }
  preview.value = data
  tableModalVisible.value = false
  previewVisible.value = true
}

/** 预览弹窗点「返回修改」：重新打开编辑弹窗，tableForm 保持用户上次的修改原样 */
function onBackToEdit() {
  previewVisible.value = false
  tableModalVisible.value = true
}

function confirmExecute() {
  const renamed = !!pendingAlter?.newTableName
  // 删除表 / 表改名 / 删字段索引 都视为危险操作，执行前弹醒目的红色警告
  const danger = (pendingAlter?.dropColumns?.length || 0) > 0
          || (pendingAlter?.dropIndexes?.length || 0) > 0
          || (pendingAlter?.dropForeignKeys?.length || 0) > 0
          || pendingAlter?.primaryKeys != null
          || renamed
          || !!pendingDrop
  const doIt = async () => {
    executing.value = true
    try {
      if (pendingCreate) {
        await createTable(pendingCreate)
        message.success('建表成功')
      } else if (pendingAlter) {
        await alterTable(pendingAlter)
        message.success(renamed ? '表结构与改名已保存' : '表结构更新成功')
      } else if (pendingDrop) {
        await dropTable(pendingDrop)
        message.success('表已删除')
        if (detail.value && detail.value.tableName === pendingDrop.table) clearDetail()
      }
      previewVisible.value = false
      // 建/删/改名都会改变表数量，需连同 schema 统计一起刷新
      await loadSchemas()
      if (detail.value && pendingAlter) {
        // 改名后用新表名重新定位
        const nextName = pendingAlter.newTableName || pendingAlter.tableName
        await selectTable({ tableName: nextName } as TableItem)
      }
    } catch (e) {
      message.error('执行失败：' + (e as Error).message)
    } finally {
      executing.value = false
    }
  }
  if (danger) {
    let title = '危险操作确认'
    let content = ''
    if (pendingDrop) {
      title = '⚠ 警告：删除数据表不可逆'
      content = `即将永久删除表「${pendingDrop.schema}.${pendingDrop.table}」及其全部数据，`
              + '依赖该表的视图/外键也会一并删除，操作不可撤销！请确认已备份。'
    } else if (renamed) {
      title = '⚠ 警告：表改名影响依赖对象'
      content = `即将把表「${pendingAlter?.schema}.${originalTableName.value}」改名为「${pendingAlter?.newTableName}」。`
              + '改名后，引用旧表名的视图、外键、逻辑菜单数据源可能失效，请确认已同步调整。其他结构变更将一并执行。'
    } else {
      title = '⚠ 警告：结构变更不可恢复'
      content = '该变更包含删除字段/索引/外键或主键重建，可能造成数据不可恢复。请确认已备份后再执行。'
    }
    Modal.confirm({
      title: () => h('span', { style: { color: '#dc2626', fontWeight: 700 } }, title),
      icon: () => h(ExclamationCircleFilled, { style: { color: '#dc2626' } }),
      content,
      okText: pendingDrop ? '确认删除' : (renamed ? '确认改名并保存' : '确认执行'),
      cancelText: '取消',
      okType: 'danger',
      width: 520,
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
.table-toolbar { display: flex; gap: 8px; margin-bottom: 8px; }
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
.field-toolbar { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 10px; }
.field-toolbar .sec-label { margin-bottom: 0; }
.line-through { text-decoration: line-through; opacity: 0.6; }
.comment-trigger { cursor: pointer; }
.comment-trigger input { cursor: pointer; }
/* 编辑时标记「已改动」的控件：淡黄底 + 橙框，悬浮 tooltip 显示原值 */
.changed-highlight {
  background: #fff7e6 !important;
  border-color: #ffa940 !important;
  box-shadow: 0 0 0 2px rgba(255, 169, 64, 0.15) !important;
}
.changed-highlight:focus,
.changed-highlight-focused { border-color: #ff7a45 !important; }
.inline-changed {
  display: inline-flex;
  align-items: center;
  padding: 2px 6px;
  border-radius: 4px;
  line-height: 1;
}
.check-col { display: flex; flex-direction: column; gap: 8px; max-height: 150px; overflow: auto; font-size: 14px; }
/* 内部表单区滚动，弹窗外层固定不滚（高度留给 :deep 版控制） */
.table-form { flex: 1; min-height: 0; overflow-y: auto; padding-right: 10px; font-size: 14px; }
.edit-tabs :deep(.ant-tabs-content-holder) { min-height: 320px; }
.edit-tabs :deep(.ant-tabs-bar), .edit-tabs :deep(.ant-tabs-nav) { margin-bottom: 12px; }
.table-form :deep(.ant-form-item-label > label) { font-size: 14px; }
.table-form :deep(.ant-input),
.table-form :deep(.ant-select-selection-item),
.table-form :deep(.ant-select-selection-placeholder) { font-size: 14px; }
.col-editor { border: 1px solid var(--app-line); border-radius: 8px; padding: 14px; }
.col-head, .col-row {
  display: grid;
  /* 手柄 | 字段名 | 类型 | 长度/精度 | 非空 | 主键 | 主键生成(下拉需较宽) | 默认值 | 描述 | 操作 */
  grid-template-columns: 20px 1.1fr 1fr 1fr 48px 48px 112px 1fr 1fr 88px;
  gap: 10px; align-items: center; margin-bottom: 10px;
}
.col-head { font-size: 13px; color: var(--app-muted); font-weight: 600; }
.idx-head, .idx-row { grid-template-columns: 1.2fr 1.6fr 72px 1fr 40px; }
.fk-editor-item { border: 1px solid var(--app-line); border-radius: 8px; padding: 10px; margin-bottom: 10px; }
.fk-row2 { margin-top: 8px; }
.drag-handle { cursor: grab; color: var(--app-muted); display: inline-flex; align-items: center; justify-content: center; font-size: 15px; user-select: none; }
.drag-handle:active { cursor: grabbing; }
.col-ghost { opacity: 0.4; background: var(--app-primary-soft); border-radius: 6px; }
.col-actions { display: inline-flex; align-items: center; gap: 0; white-space: nowrap; }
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
/* 默认值快捷下拉：挂到 body 后独立宽度，完整显示选项文字 */
.default-value-dropdown .ant-select-item-option-content {
  white-space: nowrap;
}
.default-value-dropdown.ant-select-dropdown {
  min-width: 180px;
}
</style>
