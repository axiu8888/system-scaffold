import type { ToolManifest } from '../core/types'

const G = {
  basic: '服务控制',
  config: '服务配置',
}

export const httpServerManifest: ToolManifest = {
  id: 'httpServer',
  name: '本地 HTTP 服务',
  description: '启停本地 HTTP 服务，把工具箱能力通过 HTTP 接口暴露出去；端口、路径前缀等由 config.json 配置',
  category: '服务',
  view: 'auto',
  params: [
    { key: 'action', label: '操作', type: 'select', default: 'status', options: [
      { label: '查看状态', value: 'status' },
      { label: '启动服务', value: 'start' },
      { label: '停止服务', value: 'stop' },
      { label: '重启服务', value: 'restart' },
      { label: '保存配置（运行中自动重启）', value: 'saveConfig' },
    ], group: G.basic },
    { key: 'enabled', label: '启动时自动启用', type: 'boolean', default: false, group: G.config, description: '对应 config.json 的 enabled，应用启动时是否自动开启服务' },
    { key: 'host', label: '监听地址', type: 'string', default: '0.0.0.0', group: G.config, description: '默认监听所有网卡' },
    { key: 'port', label: '监听端口', type: 'number', default: 18080, min: 1, max: 65535, group: G.config },
    { key: 'pathPrefix', label: '路径前缀', type: 'string', default: '/api', group: G.config, description: '所有接口挂载的前缀，如 /api；留空为根路径' },
  ],
}
