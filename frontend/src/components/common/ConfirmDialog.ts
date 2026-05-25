import { ElMessageBox } from 'element-plus'

export function showConfirm(
  message: string,
  title = '提示',
  options: Record<string, unknown> = {}
): Promise<void> {
  return ElMessageBox.confirm(message, title, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    ...options
  }).then(() => {
    // resolved with void
  })
}
