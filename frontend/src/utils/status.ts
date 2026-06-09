export const STATUS_MAP: Record<string, { label: string; type: string }> = {
  // Purchase Order / Stock / Approval
  DRAFT: { label: '草稿', type: 'info' },
  SUBMITTED: { label: '已提交', type: 'warning' },
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已审批', type: 'primary' },
  CONFIRMED: { label: '已确认', type: 'success' },
  RECEIVED: { label: '已收货', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  CANCELLED: { label: '已取消', type: 'danger' },
  // Warehouse / Supplier
  ACTIVE: { label: '启用', type: 'success' },
  DISABLED: { label: '禁用', type: 'danger' },
  ENABLED: { label: '启用', type: 'success' },
  // Transfer
  IN_TRANSIT: { label: '在途', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  // Stock Out type
  SALE: { label: '销售出库', type: 'primary' },
  REQUISITION: { label: '领料出库', type: 'warning' },
  SCRAP: { label: '报废出库', type: 'danger' },
  RETURN: { label: '退货出库', type: 'info' },
}

export function statusLabel(status: string): string {
  return STATUS_MAP[status]?.label ?? status
}

export function statusType(status: string): string {
  return STATUS_MAP[status]?.type ?? 'info'
}

export const BIZ_TYPE_LABEL: Record<string, string> = {
  PURCHASE_ORDER: '采购订单',
  STOCK_IN: '入库单',
  STOCK_OUT: '出库单',
  TRANSFER: '调拨单',
}
