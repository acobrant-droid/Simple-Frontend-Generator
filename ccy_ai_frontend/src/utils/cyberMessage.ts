import { message as antMsg } from 'ant-design-vue'

export const message = {
  success(content: string) {
    antMsg.open({ type: 'success', content, class: 'cyber-msg-success' })
  },
  error(content: string) {
    antMsg.open({ type: 'error', content, class: 'cyber-msg-error' })
  },
  warning(content: string) {
    antMsg.open({ type: 'warning', content, class: 'cyber-msg-warning' })
  },
  info(content: string) {
    antMsg.open({ type: 'info', content, class: 'cyber-msg-info' })
  },
  loading(content: string, duration?: number) {
    antMsg.open({ type: 'loading', content, class: 'cyber-msg-loading', duration })
  },
  open: antMsg.open,
  config: antMsg.config,
  destroy: antMsg.destroy,
}
