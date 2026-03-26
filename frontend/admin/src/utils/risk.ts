export type AlertStatus = 'PENDING' | 'UNDER_REVIEW' | 'APPROVED' | 'RESOLVED' | 'REJECTED' | 'CLOSED'
export type AlertAction = 'process' | 'close' | 'audit'

export const transitionAlertStatus = (status: AlertStatus, action: AlertAction): AlertStatus => {
  // 'close' 动作优先处理，直接关闭
  if (action === 'close') return 'CLOSED'
  // 已关闭或已审核状态不可再变化
  if (status === 'RESOLVED' || status === 'CLOSED') return status
  if (action === 'audit') return 'APPROVED'
  if (status === 'PENDING') return 'RESOLVED'  // 处理动作直接标记为已处理
  if (status === 'UNDER_REVIEW') return 'APPROVED'
  return status
}
