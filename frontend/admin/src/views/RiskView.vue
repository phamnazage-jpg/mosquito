<template>
  <section class="space-y-6">
    <header class="space-y-2">
      <h1 class="mos-title text-2xl font-semibold">风控与黑名单</h1>
      <p class="mos-muted text-sm">识别异常行为并管理黑名单。</p>
    </header>

    <ListSection>
      <template #title>风险告警处置</template>
      <template #subtitle>跟踪告警处理进度与闭环结果。</template>
      <template #default>
        <div v-if="alerts.length" class="space-y-3">
          <div v-for="alert in alerts" :key="alert.id" class="flex items-start justify-between rounded-xl border border-mosquito-line px-4 py-3">
            <div>
              <div class="text-sm font-semibold text-mosquito-ink">{{ alert.title }}</div>
              <div class="mos-muted text-xs">{{ alert.detail }}</div>
              <div class="mos-muted text-xs">更新时间：{{ formatDate(alert.updatedAt) }}</div>
            </div>
            <div class="flex flex-col items-end gap-2 text-xs text-mosquito-ink/70">
              <span class="rounded-full bg-mosquito-accent/10 px-2 py-1 text-[10px] font-semibold text-mosquito-brand">{{ statusDisplayMap[alert.status] || alert.status }}</span>
              <div class="flex items-center gap-2">
                <PermissionButton
                  permission="risk.alert.handle.ALL"
                  variant="secondary"
                  :disabled="alert.status !== 'PENDING'"
                  @click="updateAlert(alert, 'process')"
                >
                  <span class="!py-1 !px-2 !text-xs">处理</span>
                </PermissionButton>
                <PermissionButton
                  permission="risk.alert.handle.ALL"
                  variant="secondary"
                  :disabled="alert.status === 'RESOLVED' || alert.status === 'CLOSED'"
                  @click="updateAlert(alert, 'close')"
                >
                  <span class="!py-1 !px-2 !text-xs">关闭</span>
                </PermissionButton>
                <PermissionButton
                  permission="risk.index.audit.ALL"
                  variant="primary"
                  :disabled="alert.status !== 'UNDER_REVIEW'"
                  @click="auditAlert(alert)"
                >
                  <span class="!py-1 !px-2 !text-xs">审核</span>
                </PermissionButton>
              </div>
            </div>
          </div>
        </div>
      </template>
      <template #empty>
        <div v-if="!alerts.length" class="mt-4 text-sm text-mosquito-ink/60">暂无告警</div>
      </template>
    </ListSection>

    <ListSection :page="page" :total-pages="totalPages" @prev="page--" @next="page++">
      <template #title>风控规则与黑名单</template>
      <template #filters>
        <input class="mos-input !py-1 !px-2 !text-xs w-48" v-model="query" placeholder="搜索类型/目标" />
        <input class="mos-input !py-1 !px-2 !text-xs" type="date" v-model="startDate" />
        <input class="mos-input !py-1 !px-2 !text-xs" type="date" v-model="endDate" />
      </template>
      <template #actions>
        <button class="mos-btn mos-btn-secondary !py-1 !px-2 !text-xs" @click="selectAll">
          {{ allSelected ? '取消全选' : '全选' }}
        </button>
        <PermissionButton permission="risk.rule.manage.ALL" variant="secondary" :hide-when-no-permission="true" @click="batchEnable">
          批量启用
        </PermissionButton>
        <PermissionButton permission="risk.rule.manage.ALL" variant="secondary" :hide-when-no-permission="true" @click="batchPause">
          批量暂停
        </PermissionButton>
        <PermissionButton permission="risk.rule.manage.ALL" variant="secondary" :hide-when-no-permission="true" @click="addRule">
          新增规则
        </PermissionButton>
      </template>
      <template #default>
        <div class="space-y-3">
          <div v-for="item in pagedRisks" :key="item.id" class="flex items-center justify-between rounded-xl border border-mosquito-line px-4 py-3">
            <div class="flex items-center gap-3">
              <input
                type="checkbox"
                class="h-4 w-4"
                :checked="selectedIds.includes(item.id)"
                @click.stop
                @change.stop="toggleSelect(item.id)"
              />
              <div>
                <div class="text-sm font-semibold text-mosquito-ink">{{ item.type }}</div>
                <div class="mos-muted text-xs">{{ item.target }}</div>
              </div>
            </div>
            <div class="flex items-center gap-3 text-xs text-mosquito-ink/70">
              <span>{{ item.status }}</span>
              <span class="mos-muted">{{ formatDate(item.updatedAt) }}</span>
              <button class="mos-btn mos-btn-secondary !py-1 !px-2 !text-xs" @click="toggleRisk(item)">
                {{ item.status === '生效' ? '暂停' : '启用' }}
              </button>
            </div>
          </div>
        </div>
      </template>
    </ListSection>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useDataService } from '../services'
import { useAuditStore } from '../stores/audit'
import ListSection from '../components/ListSection.vue'
import PermissionButton from '../components/PermissionButton.vue'
import { transitionAlertStatus, type AlertAction } from '../utils/risk'
import { riskService } from '../services/risk'

type RiskItem = {
  id: string
  type: string
  target: string
  status: string
  updatedAt: string
}

type RiskAlert = {
  id: string
  title: string
  detail: string
  status: 'PENDING' | 'UNDER_REVIEW' | 'APPROVED' | 'RESOLVED' | 'REJECTED' | 'CLOSED'
  updatedAt: string
}

// 后端状态到中文展示的映射
const statusDisplayMap: Record<RiskAlert['status'], string> = {
  'PENDING': '未处理',
  'UNDER_REVIEW': '待审核',
  'APPROVED': '已审核',
  'RESOLVED': '已处理',
  'REJECTED': '已拒绝',
  'CLOSED': '已关闭'
}

const risks = ref<RiskItem[]>([])
const alerts = ref<RiskAlert[]>([])
const service = useDataService()
const auditStore = useAuditStore()
const query = ref('')
const startDate = ref('')
const endDate = ref('')
const selectedIds = ref<string[]>([])
const page = ref(0)
const pageSize = 6
const total = ref(0)

const formatDate = (value: string) => new Date(value).toLocaleDateString('zh-CN')

const loadRisks = async () => {
  try {
    const result = await service.getRiskItems({ page: page.value, size: pageSize })
    // 支持多种返回格式
    if (result && typeof result === 'object' && 'items' in result) {
      risks.value = result.items as RiskItem[]
      total.value = (result as any).total || 0
    } else if (Array.isArray(result)) {
      // 兼容旧的数组返回格式
      risks.value = result as RiskItem[]
      total.value = risks.value.length
    }
  } catch (error) {
    console.error('加载风控规则失败:', error)
  }
}

onMounted(async () => {
  await loadRisks()
  alerts.value = await service.getRiskAlerts()
})

const addRule = async () => {
  try {
    const newRule = await service.createRiskRule({
      type: '新增规则',
      target: '待配置',
      status: '待核查'
    })
    risks.value.unshift({
      id: newRule.id || `risk-${Date.now()}`,
      type: '新增规则',
      target: '待配置',
      status: '待核查',
      updatedAt: new Date().toISOString()
    })
    auditStore.addLog('新增风控规则', '风控规则')
  } catch (error) {
    console.error('创建风控规则失败:', error)
    alert('创建失败: ' + (error as Error).message)
  }
}

const toggleRisk = async (item: RiskItem) => {
  try {
    // 根据当前状态计算目标状态：生效->暂停(enabled=false), 暂停->生效(enabled=true)
    const targetEnabled = item.status !== '生效'
    await service.toggleRiskRule(item.id, targetEnabled)
    item.status = targetEnabled ? '生效' : '暂停'
    item.updatedAt = new Date().toISOString()
    auditStore.addLog(targetEnabled ? '启用风控规则' : '暂停风控规则', item.type)
  } catch (error) {
    console.error('切换风控规则状态失败:', error)
    alert('操作失败: ' + (error as Error).message)
  }
}

const updateAlert = async (alertItem: RiskAlert, action: AlertAction) => {
  try {
    // audit 动作由 auditAlert 函数处理
    if (action === 'audit') return
    // 转换 action: 'process' -> 'handle'
    const apiAction: 'handle' | 'close' = action === 'process' ? 'handle' : action
    await service.handleRiskAlert(alertItem.id, apiAction)
    const nextStatus = transitionAlertStatus(alertItem.status, action)
    if (nextStatus === alertItem.status) return
    alertItem.status = nextStatus
    alertItem.updatedAt = new Date().toISOString()
    auditStore.addLog(nextStatus === 'CLOSED' ? '关闭风险告警' : '处理风险告警', alertItem.title)
  } catch (error) {
    console.error('处理风险告警失败:', error)
    window.alert('操作失败: ' + (error as Error).message)
  }
}

const auditAlert = async (alertItem: RiskAlert) => {
  try {
    const result = window.confirm(`确认审核告警"${alertItem.title}"？`)
    if (!result) return

    await riskService.auditAlert(Number(alertItem.id), {
      result: 'APPROVED',
      comment: '审核通过'
    })

    alertItem.status = 'APPROVED'
    alertItem.updatedAt = new Date().toISOString()
    auditStore.addLog('审核风控告警', alertItem.title)
  } catch (error) {
    console.error('审核风控告警失败:', error)
    window.alert('操作失败: ' + (error as Error).message)
  }
}

const filteredRisks = computed(() => {
  return risks.value.filter((item) => {
    const keyword = query.value.trim()
    const matchesKeyword = keyword ? item.type.includes(keyword) || item.target.includes(keyword) : true
    const startOk = startDate.value ? new Date(item.updatedAt).getTime() >= new Date(startDate.value).getTime() : true
    const endOk = endDate.value ? new Date(item.updatedAt).getTime() <= new Date(endDate.value).getTime() : true
    return matchesKeyword && startOk && endOk
  })
})

const allSelected = computed(() => {
  return filteredRisks.value.length > 0 && filteredRisks.value.every((item) => selectedIds.value.includes(item.id))
})

const toggleSelect = (id: string) => {
  if (selectedIds.value.includes(id)) {
    selectedIds.value = selectedIds.value.filter((item) => item !== id)
  } else {
    selectedIds.value = [...selectedIds.value, id]
  }
}

const selectAll = () => {
  if (allSelected.value) {
    selectedIds.value = []
  } else {
    selectedIds.value = filteredRisks.value.map((item) => item.id)
  }
}

const batchEnable = async () => {
  const itemsToEnable = filteredRisks.value.filter(
    (item) => selectedIds.value.includes(item.id) && item.status !== '生效'
  )
  for (const item of itemsToEnable) {
    try {
      await toggleRisk(item)
    } catch (error) {
      console.error(`启用风控规则 ${item.type} 失败:`, error)
    }
  }
}

const batchPause = async () => {
  const itemsToPause = filteredRisks.value.filter(
    (item) => selectedIds.value.includes(item.id) && item.status === '生效'
  )
  for (const item of itemsToPause) {
    try {
      await toggleRisk(item)
    } catch (error) {
      console.error(`暂停风控规则 ${item.type} 失败:`, error)
    }
  }
}

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)))

// 后端分页模式下，risks 已经是当前页数据，无需前端再分页
const pagedRisks = computed(() => risks.value)

// 翻页时重新加载数据
watch(page, () => {
  loadRisks()
})

watch([query, startDate, endDate], () => {
  page.value = 0
  loadRisks()
})
</script>
