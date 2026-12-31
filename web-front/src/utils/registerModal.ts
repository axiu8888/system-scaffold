import { h, type App, type Component } from 'vue'
import { Modal } from 'ant-design-vue'

/**
 * 统一禁用「点击遮罩关闭弹窗」：
 * 添加/编辑弹窗填写过程中误点空白处容易丢失内容，所有弹窗只能由用户主动关闭
 * （右上角关闭、取消或确定按钮）。页面若显式传 maskClosable 仍可覆盖此默认值。
 */
export function registerModalDefaults(app: App) {
  const wrappedModal: Component = {
    name: 'AppModal',
    inheritAttrs: false,
    setup(_props, { attrs, slots }) {
      return () => h(Modal, { maskClosable: false, ...attrs }, slots)
    },
  }
  app.component('a-modal', wrappedModal)
}
