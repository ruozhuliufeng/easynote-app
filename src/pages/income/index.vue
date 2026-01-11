<template>
  <view class="income-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">收入记录</text>
      <text class="page-subtitle">记录每一笔进账</text>
    </view>

    <!-- 筛选器 -->
    <view class="filter-section">
      <picker mode="selector" :range="ledgerNames" @change="handleLedgerChange">
        <view class="filter-btn">
          <text class="filter-text">{{ selectedLedgerName || '全部账本' }}</text>
          <text class="filter-arrow">▼</text>
        </view>
      </picker>
    </view>

    <!-- 添加按钮 -->
    <view class="add-section" @click="openDialog()">
      <view class="add-btn">
        <text class="add-icon">+</text>
        <text class="add-text">记一笔收入</text>
      </view>
    </view>

    <!-- 收入列表 -->
    <view class="list-section">
      <view v-if="loading" class="loading-state">
        <text>正在加载...</text>
      </view>

      <view v-else-if="incomes.length === 0" class="empty-state">
        <text class="empty-icon">--</text>
        <text class="empty-text">还没有收入记录</text>
        <text class="empty-hint">点击上方按钮记录您的第一笔收入~</text>
      </view>

      <view v-else>
        <view v-for="item in incomes" :key="item.id" class="record-card">
          <view class="record-main">
            <view class="record-icon">+</view>
            <view class="record-info">
              <text class="record-source">{{ item.source || '未分类收入' }}</text>
              <text class="record-date">{{ item.incomeDate }}</text>
            </view>
            <text class="record-amount income">+¥{{ formatMoney(item.amount) }}</text>
          </view>
          <view class="record-actions">
            <view class="action-btn" @click="openDialog(item)">编辑</view>
            <view class="action-btn delete" @click="handleDelete(item)">删除</view>
          </view>
        </view>
      </view>
    </view>

    <!-- 记录弹窗 -->
    <view v-if="showDialog" class="dialog-mask" @click="showDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>{{ editId ? '编辑收入' : '记录收入' }}</text>
        </view>
        <scroll-view class="dialog-body" scroll-y>
          <view class="form-item">
            <text class="label">选择账本</text>
            <picker mode="selector" :range="ledgerNames" :value="formLedgerIndex" @change="handleFormLedgerChange">
              <view class="picker-input">{{ ledgerNames[formLedgerIndex] || '请选择账本' }}</view>
            </picker>
          </view>
          <view class="form-item">
            <text class="label">收入金额</text>
            <input class="input" type="digit" v-model="form.amount" placeholder="请输入金额" />
          </view>
          <view class="form-item">
            <text class="label">收入日期</text>
            <picker mode="date" :value="form.incomeDate" @change="handleDateChange">
              <view class="picker-input">{{ form.incomeDate || '请选择日期' }}</view>
            </picker>
          </view>
          <view class="form-item">
            <text class="label">收入来源</text>
            <input class="input" v-model="form.source" placeholder="如：工资、奖金等" />
          </view>
          <view class="form-item">
            <text class="label">备注</text>
            <textarea class="textarea" v-model="form.remark" placeholder="添加备注（选填）" />
          </view>
        </scroll-view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showDialog = false">取消</button>
          <button class="btn-confirm" @click="handleSubmit">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getIncomes, createIncome, updateIncome, deleteIncome, type Income } from '@/api/income'
import { getLedgers, type Ledger } from '@/api/ledger'

const incomes = ref<Income[]>([])
const ledgers = ref<Ledger[]>([])
const loading = ref(false)
const showDialog = ref(false)
const editId = ref<number | null>(null)
const selectedLedgerId = ref<number | undefined>(undefined)

const ledgerNames = computed(() => ['全部', ...ledgers.value.map(l => l.name)])
const selectedLedgerName = computed(() => {
  if (!selectedLedgerId.value) return ''
  return ledgers.value.find(l => l.id === selectedLedgerId.value)?.name || ''
})

const formLedgerIndex = ref(0)
const form = reactive({
  ledgerId: undefined as number | undefined,
  amount: '',
  source: '',
  remark: '',
  incomeDate: new Date().toISOString().split('T')[0]
})

const formatMoney = (value: number) => (value || 0).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')

const fetchIncomes = async () => {
  loading.value = true
  try {
    const res = await getIncomes({ ledgerId: selectedLedgerId.value })
    if (res.code === 200) incomes.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

const fetchLedgers = async () => {
  const res = await getLedgers()
  if (res.code === 200) {
    ledgers.value = res.data || []
    if (ledgers.value.length > 0) {
      form.ledgerId = ledgers.value[0].id
      formLedgerIndex.value = 1
    }
  }
}

const handleLedgerChange = (e: any) => {
  const index = e.detail.value
  selectedLedgerId.value = index === 0 ? undefined : ledgers.value[index - 1]?.id
  fetchIncomes()
}

const handleFormLedgerChange = (e: any) => {
  const index = e.detail.value
  formLedgerIndex.value = index
  form.ledgerId = index === 0 ? undefined : ledgers.value[index - 1]?.id
}

const handleDateChange = (e: any) => {
  form.incomeDate = e.detail.value
}

const openDialog = (item?: Income) => {
  if (item) {
    editId.value = item.id
    form.ledgerId = item.ledgerId
    form.amount = String(item.amount)
    form.source = item.source || ''
    form.remark = item.remark || ''
    form.incomeDate = item.incomeDate
    const idx = ledgers.value.findIndex(l => l.id === item.ledgerId)
    formLedgerIndex.value = idx >= 0 ? idx + 1 : 0
  } else {
    editId.value = null
    form.amount = ''
    form.source = ''
    form.remark = ''
    form.incomeDate = new Date().toISOString().split('T')[0]
  }
  showDialog.value = true
}

const handleDelete = (item: Income) => {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除这条收入记录吗？',
    confirmColor: '#E8A598',
    success: async (res) => {
      if (res.confirm) {
        await deleteIncome(item.id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        fetchIncomes()
      }
    }
  })
}

const handleSubmit = async () => {
  if (!form.ledgerId) return uni.showToast({ title: '请选择账本', icon: 'none' })
  if (!form.amount || Number(form.amount) <= 0) return uni.showToast({ title: '请输入有效金额', icon: 'none' })

  const data = { ledgerId: form.ledgerId, amount: Number(form.amount), source: form.source, remark: form.remark, incomeDate: form.incomeDate }
  if (editId.value) {
    await updateIncome(editId.value, data)
    uni.showToast({ title: '更新成功', icon: 'success' })
  } else {
    await createIncome(data)
    uni.showToast({ title: '记录成功', icon: 'success' })
  }
  showDialog.value = false
  fetchIncomes()
}

onMounted(() => { fetchLedgers(); fetchIncomes() })
onShow(() => fetchIncomes())
</script>

<style lang="scss" scoped>
$primary: #D4A574;
$primary-dark: #C8956C;
$secondary: #9DB5A0;
$cream: #FFF8F0;
$beige: #F5EDE3;
$text-primary: #5C4842;
$text-secondary: #8B7355;
$text-light: #B5A08A;
$income-color: #7CB88F;
$expense-color: #E8A598;

.income-page { padding: 24rpx; padding-bottom: 40rpx; }

.page-header {
  margin-bottom: 24rpx;
  .page-title { display: block; font-size: 36rpx; font-weight: 700; color: $text-primary; margin-bottom: 8rpx; }
  .page-subtitle { font-size: 26rpx; color: $text-light; }
}

.filter-section {
  margin-bottom: 20rpx;
  .filter-btn {
    display: flex; align-items: center; padding: 20rpx 24rpx;
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border-radius: 16rpx; box-shadow: 0 4rpx 16rpx rgba(212, 165, 116, 0.1);
    .filter-icon { font-size: 28rpx; margin-right: 12rpx; }
    .filter-text { flex: 1; font-size: 28rpx; color: $text-secondary; }
    .filter-arrow { font-size: 20rpx; color: $text-light; }
  }
}

.add-section {
  margin-bottom: 24rpx;
  .add-btn {
    display: flex; align-items: center; justify-content: center; padding: 28rpx;
    background: linear-gradient(135deg, rgba(124, 184, 143, 0.1) 0%, rgba(124, 184, 143, 0.05) 100%);
    border: 2rpx dashed rgba(124, 184, 143, 0.4); border-radius: 20rpx;
    .add-icon { width: 44rpx; height: 44rpx; background: $income-color; border-radius: 50%; color: #fff; font-size: 28rpx; display: flex; align-items: center; justify-content: center; margin-right: 14rpx; }
    .add-text { font-size: 28rpx; color: $income-color; font-weight: 500; }
  }
}

.loading-state, .empty-state {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%); border-radius: 24rpx; padding: 80rpx 40rpx; text-align: center; box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  .empty-icon { display: block; font-size: 72rpx; margin-bottom: 20rpx; }
  .empty-text { display: block; font-size: 28rpx; color: $text-secondary; margin-bottom: 8rpx; }
  .empty-hint { display: block; font-size: 24rpx; color: $text-light; }
}

.record-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%); border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx;
  box-shadow: 0 6rpx 20rpx rgba(212, 165, 116, 0.1); border: 1rpx solid rgba(212, 165, 116, 0.08);
  .record-main { display: flex; align-items: center; margin-bottom: 16rpx; }
  .record-icon { font-size: 36rpx; margin-right: 16rpx; }
  .record-info { flex: 1;
    .record-source { display: block; font-size: 28rpx; font-weight: 500; color: $text-primary; margin-bottom: 4rpx; }
    .record-date { font-size: 24rpx; color: $text-light; }
  }
  .record-amount { font-size: 34rpx; font-weight: 600; &.income { color: $income-color; } }
  .record-actions { display: flex; gap: 16rpx;
    .action-btn { flex: 1; text-align: center; padding: 14rpx; border-radius: 12rpx; font-size: 24rpx; background: rgba(212, 165, 116, 0.08); color: $text-secondary;
      &.delete { background: rgba(232, 165, 152, 0.1); color: $expense-color; }
    }
  }
}

.dialog-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(92, 72, 66, 0.5); display: flex; align-items: center; justify-content: center; z-index: 999; }
.dialog { width: 85%; max-height: 80vh; background: linear-gradient(180deg, #FFFFFF 0%, $cream 100%); border-radius: 32rpx; overflow: hidden; box-shadow: 0 20rpx 60rpx rgba(92, 72, 66, 0.25);
  .dialog-header { padding: 32rpx; text-align: center; font-size: 32rpx; font-weight: 600; color: $text-primary; border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3); }
  .dialog-body { padding: 28rpx; max-height: 50vh;
    .form-item { margin-bottom: 20rpx;
      .label { display: block; font-size: 26rpx; color: $text-secondary; margin-bottom: 10rpx; font-weight: 500; }
      .input, .picker-input, .textarea { width: 100%; background: $beige; border-radius: 14rpx; padding: 20rpx; font-size: 28rpx; color: $text-primary; box-sizing: border-box; }
      .textarea { min-height: 100rpx; }
    }
  }
  .dialog-footer { display: flex; border-top: 2rpx dashed rgba(212, 165, 116, 0.3);
    button { flex: 1; border: none; border-radius: 0; font-size: 30rpx; padding: 26rpx 0; margin: 0;
      &.btn-cancel { background: $cream; color: $text-secondary; }
      &.btn-confirm { background: linear-gradient(135deg, $income-color 0%, #5EA87A 100%); color: #FFFDF9; }
    }
  }
}
</style>
