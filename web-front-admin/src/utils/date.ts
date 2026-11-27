import dayjs from 'dayjs'

const PATTERN = 'YYYY-MM-DD HH:mm:ss'

/** 统一展示时间：yyyy-MM-dd HH:mm:ss */
export function formatDateTime(value?: string | number | Date | null): string {
  if (value === undefined || value === null || value === '') return ''
  const d = dayjs(value)
  return d.isValid() ? d.format(PATTERN) : String(value)
}
