<template>
  <view class="bankcard-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">银行卡管理</text>
      <text class="page-subtitle">管理您的资产账户</text>
    </view>

    <!-- 添加按钮 -->
    <view class="add-section" @click="openDialog()">
      <view class="add-btn">
        <text class="add-icon">+</text>
        <text class="add-text">添加银行卡</text>
      </view>
    </view>

    <!-- 银行卡列表 -->
    <view class="card-section">
      <view v-if="loading" class="loading-state">
        <text>正在加载...</text>
      </view>

      <view v-else-if="bankCards.length === 0" class="empty-state">
        <text class="empty-icon">--</text>
        <text class="empty-text">还没有添加银行卡</text>
        <text class="empty-hint">添加银行卡，方便记录资产变动~</text>
      </view>

      <view v-else class="card-list">
        <view v-for="card in bankCards" :key="card.id" class="bank-card" :class="getCardStyle(card)">
          <view class="card-pattern"></view>
          <view class="card-content">
            <view class="card-header">
              <view class="bank-info">
                <text class="bank-icon">{{ getBankIcon(card.bankName) }}</text>
                <text class="bank-name">{{ card.bankName }}</text>
              </view>
              <view class="card-type-badge">
                {{ card.cardType === 1 ? '储蓄卡' : '信用卡' }}
              </view>
            </view>

            <view class="card-number">
              <text>****</text>
              <text>****</text>
              <text>****</text>
              <text>{{ card.cardNumber.slice(-4) }}</text>
            </view>

            <view class="card-info">
              <view class="balance-section">
                <view class="balance-item">
                  <text class="label">{{ card.cardType === 1 ? '余额' : '可用额度' }}</text>
                  <text class="value">¥{{ formatMoney(card.balance) }}</text>
                </view>
                <view v-if="card.cardType === 2 && card.creditLimit" class="balance-item">
                  <text class="label">总额度</text>
                  <text class="value">¥{{ formatMoney(card.creditLimit) }}</text>
                </view>
              </view>
            </view>

            <view class="card-actions">
              <view class="action-btn" @click.stop="openDialog(card)">
                <text>编辑</text>
              </view>
              <view class="action-btn delete" @click.stop="handleDelete(card)">
                <text>删除</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 资产统计 -->
    <view v-if="bankCards.length > 0" class="summary-card">
      <view class="summary-title">
        <text>资产统计</text>
      </view>
      <view class="summary-content">
        <view class="summary-item">
          <text class="label">储蓄卡余额</text>
          <text class="value income">¥{{ formatMoney(savingsTotal) }}</text>
        </view>
        <view class="summary-item">
          <text class="label">信用卡可用</text>
          <text class="value">¥{{ formatMoney(creditAvailable) }}</text>
        </view>
        <view class="summary-item total">
          <text class="label">资产总计</text>
          <text class="value primary">¥{{ formatMoney(totalAssets) }}</text>
        </view>
      </view>
    </view>

    <!-- 添加/编辑弹窗 -->
    <view v-if="showDialog" class="dialog-mask" @click="closeDialog">
      <view class="dialog" :key="dialogKey" @click.stop>
        <view class="dialog-header">
          <text>{{ editId ? '编辑银行卡' : '添加银行卡' }}</text>
        </view>
        <view class="dialog-body" @click.stop>
          <view class="form-item">
            <text class="label">银行名称</text>
            <picker mode="selector" :range="banks" :value="bankIndex" @change="handleBankChange">
              <view class="picker-input">
                <text>{{ form.bankName || '请选择银行' }}</text>
                <text class="picker-arrow">▼</text>
              </view>
            </picker>
          </view>
          <view class="form-item">
            <text class="label">卡号</text>
            <view class="input-with-scan">
              <textarea
                class="input"
                type="number"
                v-model="form.cardNumber"
                placeholder="请输入银行卡号"
                :adjust-position="true"
                @click.stop
                auto-height
              />
              <view class="scan-btn" @click="scanBankCard">
                <uni-icons type="scan" size="20" color="#4a9eff" />
              </view>
            </view>
          </view>
          <view class="form-item">
            <text class="label">卡片类型</text>
            <view class="type-selector">
              <view class="type-item" :class="{ active: form.cardType === 1 }" @click="form.cardType = 1">
                <text class="type-icon">储</text>
                <text class="type-text">储蓄卡</text>
              </view>
              <view class="type-item" :class="{ active: form.cardType === 2 }" @click="form.cardType = 2">
                <text class="type-icon">信</text>
                <text class="type-text">信用卡</text>
              </view>
            </view>
          </view>
          <view class="form-item">
            <text class="label">{{ form.cardType === 1 ? '当前余额' : '可用额度' }}</text>
            <textarea
              class="input"
              type="digit"
              v-model="form.balance"
              placeholder="请输入金额"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
          <view v-if="form.cardType === 2" class="form-item">
            <text class="label">信用额度</text>
            <textarea
              class="input"
              type="digit"
              v-model="form.creditLimit"
              placeholder="请输入信用额度"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="closeDialog">取消</button>
          <button class="btn-confirm" @click="handleSubmit">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getBankCards, createBankCard, updateBankCard, deleteBankCard, type BankCard } from '@/api/bankcard'

const bankCards = ref<BankCard[]>([])
const loading = ref(false)
const showDialog = ref(false)
const dialogKey = ref(0)
const editId = ref<number | null>(null)
const bankIndex = ref(-1)

const banks = [
  '中国工商银行', '中国建设银行', '中国农业银行', '中国银行',
  '交通银行', '招商银行', '中国邮政储蓄银行', '浦发银行',
  '中信银行', '光大银行', '华夏银行', '民生银行',
  '兴业银行', '平安银行', '广发银行', '其他'
]

const form = reactive({
  cardNumber: '',
  bankName: '',
  cardType: 1,
  balance: '',
  creditLimit: ''
})

const savingsTotal = computed(() =>
  bankCards.value.filter(c => c.cardType === 1).reduce((sum, c) => sum + (c.balance || 0), 0)
)

const creditAvailable = computed(() =>
  bankCards.value.filter(c => c.cardType === 2).reduce((sum, c) => sum + (c.balance || 0), 0)
)

const totalAssets = computed(() => savingsTotal.value + creditAvailable.value)

const formatMoney = (value: number) => {
  return (value || 0).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const getBankIcon = (bankName: string) => {
  const icons: Record<string, string> = {
    '中国工商银行': '工',
    '中国建设银行': '建',
    '中国农业银行': '农',
    '中国银行': '中',
    '交通银行': '交',
    '招商银行': '招',
    '中国邮政储蓄银行': '邮',
    '浦发银行': '浦',
    '中信银行': '信',
    '光大银行': '光',
    '华夏银行': '华',
    '民生银行': '民',
    '兴业银行': '兴',
    '平安银行': '平',
    '广发银行': '广'
  }
  return icons[bankName] || '银'
}

const getCardStyle = (card: BankCard) => {
  return card.cardType === 2 ? 'credit' : 'savings'
}

const fetchBankCards = async () => {
  loading.value = true
  try {
    const res = await getBankCards()
    if (res.code === 200) {
      bankCards.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

const openDialog = (card?: BankCard) => {
  if (card) {
    editId.value = card.id
    form.cardNumber = card.cardNumber
    form.bankName = card.bankName
    form.cardType = card.cardType
    form.balance = String(card.balance)
    form.creditLimit = card.creditLimit ? String(card.creditLimit) : ''
    bankIndex.value = banks.indexOf(card.bankName)
  } else {
    editId.value = null
    form.cardNumber = ''
    form.bankName = ''
    form.cardType = 1
    form.balance = ''
    form.creditLimit = ''
    bankIndex.value = -1
  }
  dialogKey.value++
  showDialog.value = true
}

const closeDialog = () => {
  showDialog.value = false
}

const scanBankCard = () => {
  // #ifdef APP-PLUS
  uni.scanCode({
    scanType: ['barCode'],
    success: (res) => {
      form.cardNumber = res.result
      uni.showToast({ title: '识别成功', icon: 'success' })
    },
    fail: () => {
      uni.showToast({ title: '识别失败', icon: 'none' })
    }
  })
  // #endif
  // #ifndef APP-PLUS
  uni.showToast({ title: '仅支持App端扫描', icon: 'none' })
  // #endif
}

const handleBankChange = (e: any) => {
  bankIndex.value = e.detail.value
  form.bankName = banks[e.detail.value]
}

const handleDelete = (card: BankCard) => {
  uni.showModal({
    title: '确认删除',
    content: `确定要删除"${card.bankName}"吗？`,
    confirmColor: '#E8A598',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteBankCard(card.id)
          uni.showToast({ title: '删除成功', icon: 'success' })
          fetchBankCards()
        } catch (e) {}
      }
    }
  })
}

const handleSubmit = async () => {
  if (!form.cardNumber) {
    uni.showToast({ title: '请输入卡号', icon: 'none' })
    return
  }
  if (!form.bankName) {
    uni.showToast({ title: '请选择银行', icon: 'none' })
    return
  }

  try {
    const data = {
      cardNumber: form.cardNumber,
      bankName: form.bankName,
      cardType: form.cardType,
      balance: Number(form.balance) || 0,
      creditLimit: form.cardType === 2 ? Number(form.creditLimit) || undefined : undefined
    }

    if (editId.value) {
      await updateBankCard(editId.value, data)
      uni.showToast({ title: '更新成功', icon: 'success' })
    } else {
      await createBankCard(data)
      uni.showToast({ title: '添加成功', icon: 'success' })
    }

    closeDialog()
    fetchBankCards()
  } catch (e) {}
}

onMounted(() => fetchBankCards())
onShow(() => fetchBankCards())
</script>

<style lang="scss" scoped>
// 固定颜色（收支色不随主题变化）
$income-color: #7CB88F;
$expense-color: #E8A598;

.bankcard-page {
  min-height: 100vh;
  background: var(--gradient-bg);
  padding: 24rpx;
  padding-bottom: 40rpx;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0; bottom: 0;
    background-image:
      linear-gradient(var(--grid-color) 1px, transparent 1px),
      linear-gradient(90deg, var(--grid-color) 1px, transparent 1px);
    background-size: 60rpx 60rpx;
    pointer-events: none;
    z-index: 0;
  }
}

.page-header {
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;

  .page-title {
    display: block;
    font-size: 36rpx;
    font-weight: 700;
    color: var(--text-primary);
    margin-bottom: 8rpx;
  }

  .page-subtitle {
    font-size: 26rpx;
    color: var(--text-tertiary);
  }
}

// 添加按钮
.add-section {
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;

  .add-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 28rpx;
    background: var(--bg-card);
    backdrop-filter: blur(20rpx);
    border: 1rpx dashed var(--accent-blue);
    border-radius: 20rpx;
    transition: all 0.3s;

    &:active {
      background: var(--bg-card-hover);
      box-shadow: var(--shadow-glow);
    }

    .add-icon {
      width: 44rpx;
      height: 44rpx;
      background: var(--gradient-primary);
      border-radius: 50%;
      color: #fff;
      font-size: 28rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 14rpx;
      box-shadow: var(--shadow-glow);
    }

    .add-text {
      font-size: 28rpx;
      color: var(--accent-cyan);
      font-weight: 500;
    }
  }
}

// 加载和空状态
.loading-state, .empty-state {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 24rpx;
  padding: 80rpx 40rpx;
  text-align: center;
  border: 1rpx solid var(--border-color);
  position: relative;
  z-index: 1;

  .empty-icon {
    display: block;
    font-size: 72rpx;
    margin-bottom: 20rpx;
    color: var(--text-tertiary);
  }

  .empty-text {
    display: block;
    font-size: 28rpx;
    color: var(--text-secondary);
    margin-bottom: 8rpx;
  }

  .empty-hint {
    display: block;
    font-size: 24rpx;
    color: var(--text-tertiary);
  }
}

// 银行卡列表
.card-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  position: relative;
  z-index: 1;
}

.bank-card {
  position: relative;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 12rpx 40rpx rgba(0, 0, 0, 0.3);

  &.savings {
    background: linear-gradient(135deg, var(--accent-blue) 0%, #3a7bd5 50%, var(--accent-purple) 100%);
  }

  &.credit {
    background: linear-gradient(135deg, var(--accent-purple) 0%, #9333ea 50%, #7c3aed 100%);
  }

  .card-pattern {
    position: absolute;
    top: 0;
    right: 0;
    width: 200rpx;
    height: 200rpx;
    background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
    transform: translate(30%, -30%);
  }

  .card-content {
    position: relative;
    z-index: 1;
    padding: 28rpx;
    color: #fff;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24rpx;

    .bank-info {
      display: flex;
      align-items: center;

      .bank-icon {
        font-size: 32rpx;
        margin-right: 12rpx;
      }

      .bank-name {
        font-size: 30rpx;
        font-weight: 600;
      }
    }

    .card-type-badge {
      font-size: 22rpx;
      padding: 6rpx 16rpx;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 20rpx;
    }
  }

  .card-number {
    display: flex;
    gap: 24rpx;
    font-size: 36rpx;
    font-family: 'Courier New', monospace;
    letter-spacing: 4rpx;
    margin-bottom: 24rpx;
    opacity: 0.9;
  }

  .card-info {
    margin-bottom: 20rpx;

    .balance-section {
      display: flex;
      gap: 40rpx;

      .balance-item {
        .label {
          display: block;
          font-size: 22rpx;
          opacity: 0.8;
          margin-bottom: 4rpx;
        }

        .value {
          font-size: 32rpx;
          font-weight: 600;
        }
      }
    }
  }

  .card-actions {
    display: flex;
    gap: 16rpx;

    .action-btn {
      padding: 12rpx 24rpx;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 12rpx;
      font-size: 24rpx;
      transition: all 0.3s;

      &:active {
        background: rgba(255, 255, 255, 0.3);
      }

      &.delete {
        background: rgba(255, 255, 255, 0.15);
      }
    }
  }
}

// 资产统计
.summary-card {
  margin-top: 24rpx;
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 24rpx;
  padding: 28rpx;
  border: 1rpx solid var(--border-color);
  position: relative;
  z-index: 1;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 40rpx;
    right: 40rpx;
    height: 2rpx;
    background: var(--gradient-primary);
  }

  .summary-title {
    display: flex;
    align-items: center;
    font-size: 28rpx;
    font-weight: 600;
    color: var(--text-primary);
    margin-bottom: 20rpx;
    padding-bottom: 16rpx;
    border-bottom: 1rpx solid var(--border-color);
  }

  .summary-content {
    .summary-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 14rpx 0;

      .label {
        font-size: 26rpx;
        color: var(--text-secondary);
      }

      .value {
        font-size: 28rpx;
        font-weight: 600;
        color: var(--text-primary);

        &.income {
          color: $income-color;
        }

        &.primary {
          color: var(--accent-cyan);
        }
      }

      &.total {
        margin-top: 10rpx;
        padding-top: 16rpx;
        border-top: 1rpx solid var(--border-color);

        .label {
          font-weight: 600;
          color: var(--text-secondary);
        }

        .value {
          font-size: 32rpx;
        }
      }
    }
  }
}

// 弹窗样式
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--mask-bg);
  backdrop-filter: blur(10rpx);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.dialog {
  width: 85%;
  max-height: 80vh;
  background: var(--bg-secondary);
  backdrop-filter: blur(20rpx);
  border-radius: 32rpx;
  overflow: hidden;
  border: 1rpx solid var(--border-color);
  box-shadow: var(--shadow-card);

  .dialog-header {
    padding: 32rpx;
    text-align: center;
    font-size: 32rpx;
    font-weight: 600;
    color: var(--text-primary);
    border-bottom: 1rpx solid var(--border-color);
  }

  .dialog-body {
    padding: 28rpx;
    max-height: 50vh;

    .form-item {
      margin-bottom: 20rpx;

      .label {
        display: block;
        font-size: 26rpx;
        color: var(--text-secondary);
        margin-bottom: 10rpx;
        font-weight: 500;
      }

      .input, .picker-input {
        width: 100%;
        background: var(--input-bg);
        border-radius: 14rpx;
        padding: 20rpx;
        font-size: 28rpx;
        color: var(--text-primary);
        box-sizing: border-box;
        border: 1rpx solid var(--border-color);
        transition: all 0.3s;
        outline: none;
        -webkit-appearance: none;

        &::placeholder {
          color: var(--text-placeholder);
        }

        &:focus {
          border-color: var(--input-focus-border);
          background: var(--input-focus-bg);
          box-shadow: var(--shadow-glow);
        }
      }

      .input-with-scan {
        display: flex;
        align-items: center;
        gap: 12rpx;

        .input {
          flex: 1;
        }

        .scan-btn {
          width: 80rpx;
          height: 80rpx;
          background: rgba(74, 158, 255, 0.1);
          border-radius: 14rpx;
          display: flex;
          align-items: center;
          justify-content: center;
          border: 1rpx solid rgba(74, 158, 255, 0.3);
          transition: all 0.3s;

          &:active {
            background: rgba(74, 158, 255, 0.2);
          }
        }
      }

      .picker-input {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .picker-arrow {
          font-size: 20rpx;
          color: var(--text-tertiary);
        }
      }

      .type-selector {
        display: flex;
        gap: 20rpx;

        .type-item {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 24rpx;
          background: var(--bg-card);
          border-radius: 16rpx;
          border: 1rpx solid var(--border-color);
          transition: all 0.3s;

          .type-icon {
            font-size: 36rpx;
            margin-bottom: 8rpx;
          }

          .type-text {
            font-size: 26rpx;
            color: var(--text-secondary);
          }

          &.active {
            background: rgba(74, 158, 255, 0.15);
            border-color: var(--accent-blue);
            box-shadow: var(--shadow-glow);

            .type-text {
              color: var(--accent-cyan);
              font-weight: 500;
            }
          }
        }
      }
    }
  }

  .dialog-footer {
    display: flex;
    border-top: 1rpx solid var(--border-color);

    button {
      flex: 1;
      border: none;
      border-radius: 0;
      font-size: 30rpx;
      padding: 26rpx 0;
      margin: 0;

      &.btn-cancel {
        background: var(--bg-card);
        color: var(--text-secondary);
      }

      &.btn-confirm {
        background: var(--gradient-primary);
        color: #fff;
      }
    }
  }
}
</style>
