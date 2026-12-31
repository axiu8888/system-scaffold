<template>
  <div class="cron-input">
    <a-input
      :value="modelValue"
      :placeholder="placeholder"
      allow-clear
      @update:value="emit('update:modelValue', $event)"
    >
      <template #addonAfter>
        <a class="picker-link" @click="open">选择</a>
      </template>
    </a-input>
    <div v-if="modelValue" class="outer-desc">{{ describeCron(modelValue) }}</div>

    <a-modal
      v-model:open="visible"
      title="Cron 表达式"
      width="720px"
      destroy-on-close
      @ok="confirm"
    >
      <a-tabs v-model:activeKey="tab">
        <a-tab-pane key="preset" tab="常用">
          <a-radio-group v-model:value="preset" class="preset-group" @change="applyPreset">
            <a-radio v-for="item in presets" :key="item.value" :value="item.value" class="preset-item">
              <span class="preset-label">{{ item.label }}</span>
              <span class="preset-cron">{{ item.value }}</span>
            </a-radio>
          </a-radio-group>
        </a-tab-pane>

        <a-tab-pane key="custom" tab="自定义">
          <a-form layout="vertical" class="custom-form">
            <a-form-item label="秒">
              <a-radio-group v-model:value="secMode" button-style="solid" size="small">
                <a-radio-button value="every">每秒</a-radio-button>
                <a-radio-button value="interval">间隔</a-radio-button>
                <a-radio-button value="point">指定</a-radio-button>
              </a-radio-group>
              <div v-if="secMode === 'interval'" class="row">
                从
                <a-input-number v-model:value="secStart" :min="0" :max="59" />
                秒开始，每
                <a-input-number v-model:value="secStep" :min="1" :max="59" />
                秒
              </div>
              <a-select
                v-else-if="secMode === 'point'"
                v-model:value="secPoints"
                mode="multiple"
                style="width: 100%; margin-top: 8px"
                :options="secOptions"
                placeholder="选择秒"
              />
            </a-form-item>

            <a-form-item label="分">
              <a-radio-group v-model:value="minMode" button-style="solid" size="small">
                <a-radio-button value="every">每分</a-radio-button>
                <a-radio-button value="interval">间隔</a-radio-button>
                <a-radio-button value="point">指定</a-radio-button>
              </a-radio-group>
              <div v-if="minMode === 'interval'" class="row">
                从
                <a-input-number v-model:value="minStart" :min="0" :max="59" />
                分开始，每
                <a-input-number v-model:value="minStep" :min="1" :max="59" />
                分
              </div>
              <a-select
                v-else-if="minMode === 'point'"
                v-model:value="minPoints"
                mode="multiple"
                style="width: 100%; margin-top: 8px"
                :options="minOptions"
                placeholder="选择分钟"
              />
            </a-form-item>

            <a-form-item label="时">
              <a-radio-group v-model:value="hourMode" button-style="solid" size="small">
                <a-radio-button value="every">每时</a-radio-button>
                <a-radio-button value="interval">间隔</a-radio-button>
                <a-radio-button value="point">指定</a-radio-button>
              </a-radio-group>
              <div v-if="hourMode === 'interval'" class="row">
                从
                <a-input-number v-model:value="hourStart" :min="0" :max="23" />
                时开始，每
                <a-input-number v-model:value="hourStep" :min="1" :max="23" />
                时
              </div>
              <a-select
                v-else-if="hourMode === 'point'"
                v-model:value="hourPoints"
                mode="multiple"
                style="width: 100%; margin-top: 8px"
                :options="hourOptions"
                placeholder="选择小时"
              />
            </a-form-item>

            <a-form-item label="日">
              <a-radio-group v-model:value="dayMode" button-style="solid" size="small">
                <a-radio-button value="every">每日</a-radio-button>
                <a-radio-button value="point">指定</a-radio-button>
                <a-radio-button value="unset">不指定(?)</a-radio-button>
              </a-radio-group>
              <a-select
                v-if="dayMode === 'point'"
                v-model:value="dayPoints"
                mode="multiple"
                style="width: 100%; margin-top: 8px"
                :options="dayOptions"
                placeholder="选择日期"
              />
            </a-form-item>

            <a-form-item label="月">
              <a-radio-group v-model:value="monthMode" button-style="solid" size="small">
                <a-radio-button value="every">每月</a-radio-button>
                <a-radio-button value="point">指定</a-radio-button>
              </a-radio-group>
              <a-select
                v-if="monthMode === 'point'"
                v-model:value="monthPoints"
                mode="multiple"
                style="width: 100%; margin-top: 8px"
                :options="monthOptions"
                placeholder="选择月份"
              />
            </a-form-item>

            <a-form-item label="周">
              <a-radio-group v-model:value="weekMode" button-style="solid" size="small">
                <a-radio-button value="unset">不指定(?)</a-radio-button>
                <a-radio-button value="point">指定</a-radio-button>
              </a-radio-group>
              <a-select
                v-if="weekMode === 'point'"
                v-model:value="weekPoints"
                mode="multiple"
                style="width: 100%; margin-top: 8px"
                :options="weekOptions"
                placeholder="选择星期"
              />
            </a-form-item>
          </a-form>
        </a-tab-pane>
      </a-tabs>

      <div class="result">
        <div>
          当前表达式：
          <code>{{ draft }}</code>
        </div>
        <div class="desc">{{ describeCron(draft) }}</div>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { describeCron } from '@/utils/cronDesc'

const props = withDefaults(
  defineProps<{
    modelValue?: string
    placeholder?: string
  }>(),
  {
    modelValue: '',
    placeholder: '点击右侧选择，或直接输入',
  },
)

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const visible = ref(false)
const tab = ref('preset')
const preset = ref('')

const presets = [
  { label: '每分钟', value: '0 * * * * ?' },
  { label: '每5分钟', value: '0 */5 * * * ?' },
  { label: '每10分钟', value: '0 */10 * * * ?' },
  { label: '每30分钟', value: '0 */30 * * * ?' },
  { label: '每小时整点', value: '0 0 * * * ?' },
  { label: '每天 0 点', value: '0 0 0 * * ?' },
  { label: '每天 2 点', value: '0 0 2 * * ?' },
  { label: '每天 8 点', value: '0 0 8 * * ?' },
  { label: '每天 12 点', value: '0 0 12 * * ?' },
  { label: '每天 18 点', value: '0 0 18 * * ?' },
  { label: '每周一 9 点', value: '0 0 9 ? * MON' },
  { label: '每月 1 号 0 点', value: '0 0 0 1 * ?' },
]

type FieldMode = 'every' | 'interval' | 'point' | 'unset'

const secMode = ref<FieldMode>('point')
const secStart = ref(0)
const secStep = ref(1)
const secPoints = ref<number[]>([0])

const minMode = ref<FieldMode>('interval')
const minStart = ref(0)
const minStep = ref(10)
const minPoints = ref<number[]>([0])

const hourMode = ref<FieldMode>('every')
const hourStart = ref(0)
const hourStep = ref(1)
const hourPoints = ref<number[]>([0])

const dayMode = ref<FieldMode>('every')
const dayPoints = ref<number[]>([1])

const monthMode = ref<FieldMode>('every')
const monthPoints = ref<number[]>([1])

const weekMode = ref<FieldMode>('unset')
const weekPoints = ref<string[]>(['MON'])

const secOptions = Array.from({ length: 60 }, (_, i) => ({ label: String(i), value: i }))
const minOptions = Array.from({ length: 60 }, (_, i) => ({ label: String(i), value: i }))
const hourOptions = Array.from({ length: 24 }, (_, i) => ({ label: String(i), value: i }))
const dayOptions = Array.from({ length: 31 }, (_, i) => ({ label: String(i + 1), value: i + 1 }))
const monthOptions = Array.from({ length: 12 }, (_, i) => ({ label: `${i + 1}月`, value: i + 1 }))
const weekOptions = [
  { label: '周日', value: 'SUN' },
  { label: '周一', value: 'MON' },
  { label: '周二', value: 'TUE' },
  { label: '周三', value: 'WED' },
  { label: '周四', value: 'THU' },
  { label: '周五', value: 'FRI' },
  { label: '周六', value: 'SAT' },
]

function buildPart(
  mode: FieldMode,
  start: number,
  step: number,
  points: Array<string | number>,
): string {
  if (mode === 'every') return '*'
  if (mode === 'unset') return '?'
  if (mode === 'interval') return `${start}/${step}`
  if (!points.length) return '*'
  return [...points].sort((a, b) => String(a).localeCompare(String(b), undefined, { numeric: true })).join(',')
}

const draft = computed(() => {
  if (tab.value === 'preset' && preset.value) return preset.value

  // Quartz: 日和周不能同时为 *
  let day = buildPart(dayMode.value, 1, 1, dayPoints.value)
  let week = buildPart(weekMode.value, 1, 1, weekPoints.value)
  if (day !== '?' && week !== '?') {
    if (weekMode.value === 'point') day = '?'
    else week = '?'
  }
  if (day === '?' && week === '?') {
    day = '*'
  }

  return [
    buildPart(secMode.value, secStart.value, secStep.value, secPoints.value),
    buildPart(minMode.value, minStart.value, minStep.value, minPoints.value),
    buildPart(hourMode.value, hourStart.value, hourStep.value, hourPoints.value),
    day,
    buildPart(monthMode.value, 1, 1, monthPoints.value),
    week,
  ].join(' ')
})

watch([dayMode, weekMode], () => {
  if (dayMode.value !== 'unset' && weekMode.value === 'point') {
    // keep both, draft will force day=?
  } else if (weekMode.value !== 'unset' && dayMode.value === 'point') {
    // keep both, draft will force day=? when week is point
  }
})

function applyPreset() {
  tab.value = 'preset'
}

function open() {
  const current = (props.modelValue || '').trim()
  const hit = presets.find((p) => p.value === current)
  if (hit) {
    tab.value = 'preset'
    preset.value = hit.value
  } else {
    tab.value = 'custom'
    preset.value = ''
    parseIntoCustom(current || '0 */10 * * * ?')
  }
  visible.value = true
}

function parseIntoCustom(cron: string) {
  const parts = cron.trim().split(/\s+/)
  if (parts.length < 6) return
  const [s, m, h, d, mo, w] = parts

  const apply = (
    part: string,
    setMode: (v: FieldMode) => void,
    setStart: (v: number) => void,
    setStep: (v: number) => void,
    setPoints: (v: any) => void,
    asNumber = true,
  ) => {
    if (part === '*') {
      setMode('every')
      return
    }
    if (part === '?') {
      setMode('unset')
      return
    }
    if (part.includes('/')) {
      const [a, b] = part.split('/')
      setMode('interval')
      setStart(Number(a === '*' ? 0 : a) || 0)
      setStep(Number(b) || 1)
      return
    }
    setMode('point')
    setPoints(
      part.split(',').map((x) => (asNumber && /^\d+$/.test(x) ? Number(x) : x)),
    )
  }

  apply(s, (v) => (secMode.value = v), (v) => (secStart.value = v), (v) => (secStep.value = v), (v) => (secPoints.value = v))
  apply(m, (v) => (minMode.value = v), (v) => (minStart.value = v), (v) => (minStep.value = v), (v) => (minPoints.value = v))
  apply(h, (v) => (hourMode.value = v), (v) => (hourStart.value = v), (v) => (hourStep.value = v), (v) => (hourPoints.value = v))
  apply(d, (v) => (dayMode.value = v), () => undefined, () => undefined, (v) => (dayPoints.value = v))
  apply(mo, (v) => (monthMode.value = v), () => undefined, () => undefined, (v) => (monthPoints.value = v))
  apply(w, (v) => (weekMode.value = v), () => undefined, () => undefined, (v) => (weekPoints.value = v), false)
}

function confirm() {
  emit('update:modelValue', draft.value)
  visible.value = false
}
</script>

<style scoped>
.cron-input {
  width: 100%;
}
.picker-link {
  white-space: nowrap;
}
.preset-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}
.preset-item {
  display: flex !important;
  align-items: center;
  margin-right: 0 !important;
  width: 100%;
  padding: 6px 8px;
  border-radius: 6px;
}
.preset-item:hover {
  background: #f5f8fc;
}
.preset-label {
  min-width: 120px;
}
.preset-cron {
  color: rgba(0, 0, 0, 0.45);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 12px;
}
.custom-form :deep(.ant-form-item) {
  margin-bottom: 12px;
}
.row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}
.result {
  margin-top: 12px;
  padding: 10px 12px;
  background: #f7f9fc;
  border-radius: 6px;
}
.result code {
  margin-left: 6px;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  color: var(--app-primary, #2563eb);
}
.desc,
.outer-desc {
  margin-top: 6px;
  color: rgba(0, 0, 0, 0.55);
  font-size: 13px;
  line-height: 1.5;
}
.outer-desc {
  margin-top: 6px;
}
</style>
