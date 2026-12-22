export const ORDER_STATUSES = [
  'Em processamento',
  'Pronto para expedir',
  'Em distribuição',
  'Entregue ao cliente',
]

export function getStatusBadgeClass(status) {
  switch (status?.toLowerCase()) {
    case 'entregue ao cliente':
      return 'bg-emerald-50 text-emerald-700'
    case 'em distribuição':
      return 'bg-blue-50 text-blue-700'
    case 'pronto para expedir':
      return 'bg-amber-50 text-amber-700'
    case 'em processamento':
      return 'bg-slate-100 text-slate-700'
    default:
      return 'bg-slate-100 text-slate-600'
  }
}