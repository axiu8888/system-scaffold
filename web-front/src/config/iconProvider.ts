/**
 * 图标源可插拔配置。
 *
 * 全站图标风格由一个开关决定：改 provider 即可一键切换 Ant Design / Remix Icon。
 * - 数据库里存的图标名（如 user / setting / DatabaseOutlined / filedesk:xxx）保持兼容，
 *   切换后通过「语义短名」桥接到新图标库的对应图标。
 * - 自定义图片（http/data:/filedesk:/files/）与图标库无关，任何 provider 下都原样显示。
 */
import { brand } from './brand'

export type IconProviderName = 'ant' | 'remix'

export const iconProvider = {
  /** 当前图标库：统一在 src/config/brand.ts 的 iconProvider 字段切换 */
  get provider(): IconProviderName {
    return brand.iconProvider
  },
}

/**
 * 语义短名 → 各图标库的组件名。
 * key 即数据库里常见的短名（小写），也是 <IconPicker> 里可搜索的语义词。
 * - ant: 对应 @ant-design/icons-vue 的导出名
 * - remix: 对应 @remixicon/vue 的导出名（去掉 Ri 前缀亦可，这里写全名）
 *
 * 新增/调整图标映射只改这里；未列出的图标按「名字直连」兜底（见 icons.ts）。
 */
export const ICON_ALIASES: Record<string, { ant: string; remix: string }> = {
  dashboard: { ant: 'DashboardOutlined', remix: 'RiDashboardLine' },
  setting: { ant: 'SettingOutlined', remix: 'RiSettings3Line' },
  settings: { ant: 'SettingOutlined', remix: 'RiSettings3Line' },
  user: { ant: 'UserOutlined', remix: 'RiUserLine' },
  users: { ant: 'TeamOutlined', remix: 'RiGroupLine' },
  team: { ant: 'TeamOutlined', remix: 'RiGroupLine' },
  cluster: { ant: 'ClusterOutlined', remix: 'RiNodes3Line' },
  apartment: { ant: 'ApartmentOutlined', remix: 'RiBuilding2Line' },
  bank: { ant: 'BankOutlined', remix: 'RiBankLine' },
  home: { ant: 'HomeOutlined', remix: 'RiHome5Line' },
  menu: { ant: 'MenuOutlined', remix: 'RiMenuLine' },
  bars: { ant: 'BarsOutlined', remix: 'RiMenu2Line' },
  book: { ant: 'BookOutlined', remix: 'RiBookOpenLine' },
  file: { ant: 'FileOutlined', remix: 'RiFileLine' },
  'file-search': { ant: 'FileSearchOutlined', remix: 'RiFileSearchLine' },
  folder: { ant: 'FolderOpenOutlined', remix: 'RiFolderOpenLine' },
  form: { ant: 'FormOutlined', remix: 'RiFileList3Line' },
  shop: { ant: 'ShopOutlined', remix: 'RiStore2Line' },
  medicine: { ant: 'MedicineBoxOutlined', remix: 'RiMedicineBoxLine' },
  delete: { ant: 'DeleteOutlined', remix: 'RiDeleteBin6Line' },
  schedule: { ant: 'ScheduleOutlined', remix: 'RiCalendarScheduleLine' },
  clock: { ant: 'ClockCircleOutlined', remix: 'RiTimeLine' },
  database: { ant: 'DatabaseOutlined', remix: 'RiDatabase2Line' },
  log: { ant: 'FileTextOutlined', remix: 'RiFileListLine' },
  recycle: { ant: 'RecycleOutlined', remix: 'RiRecycleLine' },
  org: { ant: 'ApartmentOutlined', remix: 'RiOrganizationChart' },
  role: { ant: 'SafetyCertificateOutlined', remix: 'RiShieldLine' },
  permission: { ant: 'LockOutlined', remix: 'RiLockLine' },
  dict: { ant: 'BookOutlined', remix: 'RiBook2Line' },
  job: { ant: 'ClockCircleOutlined', remix: 'RiTimerLine' },
  search: { ant: 'SearchOutlined', remix: 'RiSearchLine' },
  plus: { ant: 'PlusOutlined', remix: 'RiAddLine' },
  edit: { ant: 'EditOutlined', remix: 'RiPencilLine' },
  // 逻辑菜单默认图标（后端 component=logic/LogicDataView 时的兜底）
  appstore: { ant: 'AppstoreOutlined', remix: 'RiApps2Line' },
}
