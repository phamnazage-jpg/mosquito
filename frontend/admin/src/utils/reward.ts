export const normalizeRewardReason = (input: string, fallback = '未填写原因') => {
  const trimmed = input.trim()
  return trimmed || fallback
}
