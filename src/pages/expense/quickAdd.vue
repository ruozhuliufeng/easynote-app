<template>
  <view class="quick-add-page">
    <view class="dialog-card">
      <view class="dialog-header">
        <text class="dialog-title">快速记账</text>
        <text class="close-btn" @click="handleClose">✕</text>
      </view>

      <view class="dialog-body">
        <!-- 金额 -->
        <view class="amount-section">
          <text class="amount-label">付款金额</text>
          <view class="amount-input">
            <text class="currency">¥</text>
            <input type="digit" v-model="form.amount" class="input" placeholder="0.00" />
          </view>
          <text class="source-tag">来自 {{ paymentSource }}</text>
        </view>

        <!-- 账本选择 -->
        <view class="form-item">
          <text class="label">账本</text>
          <picker :range="ledgers" range-key="name" @change="onLedgerChange">
            <view class="picker-value">
              {{ selectedLedger?.name || '请选择账本' }}
              <text class="arrow">›</text>
            </view>
          </picker>
        </view>

        <!-- 支付账户 -->
        <view class="form-item">
          <text class="label">支付账户（选填）</text>
          <picker :range="bankCardsWithEmpty" range-key="name" @change="onBankCardChange">
            <view class="picker-value">
              {{ selectedBankCard?.name || '不选择' }}
              <text class="arrow">›</text>
            </view>
          </picker>
        </view>

        <!-- 分类 -->
        <view class="form-item">
          <text class="label">支出分类</text>
          <view class="category-grid">
            <view
              v-for="cat in categories"
              :key="cat.id"
              class="category-item"
              :class="{ active: form.categoryId === cat.id }"
              @click="form.categoryId = cat.id"
            >
              <text class="cat-icon">{{ cat.icon || '类' }}</text>
              <text class="cat-name">{{ cat.name }}</text>
            </view>
          </view>
        </view>

        <!-- 备注 -->
        <view class="form-item">
          <text class="label">备注</text>
          <input class="remark-input" v-model="form.remark" placeholder="添加备注（选填）" />
        </view>
      </view>

      <view class="dialog-footer">
        <button class="btn-cancel" @click="handleClose">取消</button>
        <button class="btn-confirm" @click="handleSubmit" :disabled="submitting">
          {{ submitting ? '保存中...' : '保存' }}
        </button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getBankCards, type BankCard } from '@/api/bankcard'
import { getCategories, type Category } from '@/api/category'
import { getLedgers, type Ledger } from '@/api/ledger'
import { createExpense } from '@/api/expense'

// Page parameters
const paymentAmount = ref('')
const paymentSource = ref('未知来源')

// Data
const ledgers = ref<Ledger[]>([])
const bankCards = ref<BankCard[]>([])
const categories = ref<Category[]>([])
const submitting = ref(false)

// Selected items
const selectedLedger = ref<Ledger | null>(null)
const selectedBankCard = ref<{ id: number | null; name: string } | null>(null)

// Add empty option for bank cards
const bankCardsWithEmpty = computed(() => {
  return [
    { id: null, name: '不选择', cardNumber: '', bankName: '', cardType: 0, balance: 0 },
    ...bankCards.value.map(card => ({
      ...card,
      name: `${card.bankName} (${card.cardNumber.slice(-4)})`
    }))
  ]
})

// Form data
const form = reactive({
  amount: '',
  categoryId: null as number | null,
  bankCardId: null as number | null,
  remark: ''
})

// Get today's date in YYYY-MM-DD format
const getTodayDate = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// Load page parameters
onLoad((options) => {
  if (options?.amount) {
    paymentAmount.value = options.amount
    form.amount = options.amount
  }
  if (options?.source) {
    paymentSource.value = decodeURIComponent(options.source)
  }
})

// Fetch data
const fetchData = async () => {
  try {
    const [ledgersRes, bankCardsRes, categoriesRes] = await Promise.all([
      getLedgers(),
      getBankCards(),
      getCategories(2) // 2 = expense categories
    ])

    if (ledgersRes.code === 200) {
      ledgers.value = ledgersRes.data || []
      // Default to first ledger
      if (ledgers.value.length > 0) {
        selectedLedger.value = ledgers.value[0]
      }
    }

    if (bankCardsRes.code === 200) {
      bankCards.value = bankCardsRes.data || []
    }

    if (categoriesRes.code === 200) {
      categories.value = categoriesRes.data || []
    }
  } catch (e) {
    console.error('Error fetching data:', e)
  }
}

// Handlers
const onLedgerChange = (e: any) => {
  const index = e.detail.value
  selectedLedger.value = ledgers.value[index]
}

const onBankCardChange = (e: any) => {
  const index = e.detail.value
  const item = bankCardsWithEmpty.value[index]
  if (item.id === null) {
    selectedBankCard.value = null
    form.bankCardId = null
  } else {
    selectedBankCard.value = { id: item.id, name: item.name }
    form.bankCardId = item.id
  }
}

const handleClose = () => {
  uni.navigateBack()
}

const handleSubmit = async () => {
  // Validation
  if (!form.amount || parseFloat(form.amount) <= 0) {
    uni.showToast({ title: '请输入金额', icon: 'none' })
    return
  }
  if (!selectedLedger.value) {
    uni.showToast({ title: '请选择账本', icon: 'none' })
    return
  }
  if (!form.categoryId) {
    uni.showToast({ title: '请选择分类', icon: 'none' })
    return
  }

  submitting.value = true

  try {
    const res = await createExpense({
      ledgerId: selectedLedger.value.id,
      categoryId: form.categoryId,
      bankCardId: form.bankCardId || undefined,
      amount: parseFloat(form.amount),
      remark: form.remark || `${paymentSource.value}付款`,
      expenseDate: getTodayDate()
    })

    if (res.code === 200) {
      uni.showToast({ title: '记账成功', icon: 'success' })
      setTimeout(() => {
        handleClose()
      }, 1500)
    } else {
      uni.showToast({ title: '保存失败', icon: 'none' })
    }
  } catch (e) {
    console.error('Error creating expense:', e)
    uni.showToast({ title: '保存失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

onMounted(fetchData)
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

.quick-add-page {
  min-height: 100vh;
  background: rgba(92, 72, 66, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24rpx;
}

.dialog-card {
  width: 100%;
  max-width: 700rpx;
  background: linear-gradient(180deg, #FFFFFF 0%, $cream 100%);
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 20rpx 60rpx rgba(92, 72, 66, 0.25);
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3);

  .dialog-title {
    font-size: 34rpx;
    font-weight: 600;
    color: $text-primary;
  }

  .close-btn {
    width: 48rpx;
    height: 48rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32rpx;
    color: $text-light;
  }
}

.dialog-body {
  padding: 28rpx;
  max-height: 70vh;
  overflow-y: auto;
}

// 金额区域
.amount-section {
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  text-align: center;

  .amount-label {
    display: block;
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
    margin-bottom: 12rpx;
  }

  .amount-input {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 12rpx;

    .currency {
      font-size: 40rpx;
      color: #fff;
      margin-right: 8rpx;
    }

    .input {
      font-size: 56rpx;
      font-weight: 700;
      color: #fff;
      background: transparent;
      border: none;
      text-align: center;
      width: 300rpx;
    }
  }

  .source-tag {
    display: inline-block;
    font-size: 22rpx;
    color: rgba(255, 255, 255, 0.9);
    background: rgba(255, 255, 255, 0.2);
    padding: 6rpx 16rpx;
    border-radius: 20rpx;
  }
}

// 表单项
.form-item {
  margin-bottom: 24rpx;

  .label {
    display: block;
    font-size: 26rpx;
    color: $text-secondary;
    margin-bottom: 12rpx;
    font-weight: 500;
  }

  .picker-value {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: $beige;
    border-radius: 14rpx;
    padding: 20rpx;
    font-size: 28rpx;
    color: $text-primary;

    .arrow {
      color: $text-light;
      font-size: 28rpx;
    }
  }

  .remark-input {
    width: 100%;
    background: $beige;
    border-radius: 14rpx;
    padding: 20rpx;
    font-size: 28rpx;
    color: $text-primary;
    box-sizing: border-box;
  }
}

// 分类网格
.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;

  .category-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 20rpx 12rpx;
    background: $beige;
    border-radius: 14rpx;
    border: 2rpx solid transparent;
    transition: all 0.2s;

    &.active {
      background: rgba(212, 165, 116, 0.15);
      border-color: $primary;
    }

    .cat-icon {
      font-size: 32rpx;
      margin-bottom: 6rpx;
    }

    .cat-name {
      font-size: 22rpx;
      color: $text-secondary;
      text-align: center;
    }
  }
}

// 底部按钮
.dialog-footer {
  display: flex;
  border-top: 2rpx dashed rgba(212, 165, 116, 0.3);

  button {
    flex: 1;
    border: none;
    border-radius: 0;
    font-size: 30rpx;
    padding: 28rpx 0;
    margin: 0;

    &.btn-cancel {
      background: $cream;
      color: $text-secondary;
    }

    &.btn-confirm {
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      color: #FFFDF9;

      &[disabled] {
        opacity: 0.6;
      }
    }
  }
}
</style>
