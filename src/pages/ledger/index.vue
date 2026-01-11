<template>
  <view class="ledger-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">账本管理</text>
      <text class="page-subtitle">管理您的记账本</text>
    </view>

    <!-- 添加按钮 -->
    <view class="add-section" @click="openDialog()">
      <view class="add-btn">
        <text class="add-icon">+</text>
        <text class="add-text">创建新账本</text>
      </view>
    </view>

    <!-- 账本列表 -->
    <view class="ledger-list">
      <view v-if="loading" class="loading-state">
        <text>正在加载...</text>
      </view>

      <view v-else-if="ledgers.length === 0" class="empty-state">
        <text class="empty-icon">--</text>
        <text class="empty-text">还没有创建账本</text>
        <text class="empty-hint">点击上方按钮创建您的第一个账本~</text>
      </view>

      <view v-else>
        <view v-for="ledger in ledgers" :key="ledger.id" class="ledger-card">
          <view class="ledger-header">
            <view class="ledger-icon">{{ ledger.isFamilyLedger ? '家' : '本' }}</view>
            <view class="ledger-title">
              <text class="name">{{ ledger.name }}</text>
              <text class="tag" :class="ledger.isFamilyLedger ? 'family' : 'personal'">
                {{ ledger.isFamilyLedger ? '家庭账本' : '个人账本' }}
              </text>
            </view>
          </view>

          <view class="ledger-stats">
            <view class="stat-row">
              <view class="stat">
                <text class="label">收入</text>
                <text class="value income">¥{{ formatMoney(ledger.totalIncome) }}</text>
              </view>
              <view class="stat">
                <text class="label">支出</text>
                <text class="value expense">¥{{ formatMoney(ledger.totalExpense) }}</text>
              </view>
              <view class="stat">
                <text class="label">结余</text>
                <text class="value" :class="ledger.balance >= 0 ? 'income' : 'expense'">
                  ¥{{ formatMoney(ledger.balance) }}
                </text>
              </view>
            </view>
          </view>

          <view class="ledger-actions">
            <view class="action-btn edit" @click="openDialog(ledger)">
              <text>编辑</text>
            </view>
            <view class="action-btn delete" @click="handleDelete(ledger)">
              <text>删除</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 创建/编辑弹窗 -->
    <view v-if="showDialog" class="dialog-mask" @click="showDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>{{ editId ? '编辑账本' : '创建账本' }}</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">账本名称</text>
            <input class="input" v-model="form.name" placeholder="给账本起个名字吧~" />
          </view>
          <view class="form-item">
            <text class="label">账本描述</text>
            <textarea class="textarea" v-model="form.description" placeholder="写点描述吧（选填）" />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showDialog = false">取消</button>
          <button class="btn-confirm" @click="handleSubmit">确定</button>
        </view>
      </view>
    </view>

    <!-- 自定义底部导航 -->
    <CustomTabBar :current="1" />
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getLedgers, createLedger, updateLedger, deleteLedger, type Ledger } from '@/api/ledger'
import CustomTabBar from '@/components/CustomTabBar.vue'

const ledgers = ref<Ledger[]>([])
const loading = ref(false)
const showDialog = ref(false)
const editId = ref<number | null>(null)

const form = reactive({
  name: '',
  description: ''
})

const formatMoney = (value: number) => {
  return (value || 0).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const fetchLedgers = async () => {
  loading.value = true
  try {
    const res = await getLedgers()
    if (res.code === 200) {
      ledgers.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

const openDialog = (ledger?: Ledger) => {
  if (ledger) {
    editId.value = ledger.id
    form.name = ledger.name
    form.description = ledger.description || ''
  } else {
    editId.value = null
    form.name = ''
    form.description = ''
  }
  showDialog.value = true
}

const handleDelete = (ledger: Ledger) => {
  uni.showModal({
    title: '确认删除',
    content: `确定要删除账本"${ledger.name}"吗？删除后无法恢复~`,
    confirmColor: '#E8A598',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteLedger(ledger.id)
          uni.showToast({ title: '删除成功', icon: 'success' })
          fetchLedgers()
        } catch (e) {}
      }
    }
  })
}

const handleSubmit = async () => {
  if (!form.name) {
    uni.showToast({ title: '请输入账本名称', icon: 'none' })
    return
  }

  try {
    if (editId.value) {
      await updateLedger(editId.value, form)
      uni.showToast({ title: '更新成功', icon: 'success' })
    } else {
      await createLedger(form)
      uni.showToast({ title: '创建成功', icon: 'success' })
    }
    showDialog.value = false
    fetchLedgers()
  } catch (e) {}
}

onMounted(() => fetchLedgers())
onShow(() => fetchLedgers())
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

.ledger-page {
  padding: 24rpx;
  padding-bottom: 140rpx;
}

.page-header {
  margin-bottom: 24rpx;

  .page-title {
    display: block;
    font-size: 36rpx;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8rpx;
  }

  .page-subtitle {
    font-size: 26rpx;
    color: $text-light;
  }
}

.add-section {
  margin-bottom: 24rpx;

  .add-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 32rpx;
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border: 2rpx dashed rgba(212, 165, 116, 0.4);
    border-radius: 20rpx;
    transition: all 0.3s;

    &:active {
      background: rgba(212, 165, 116, 0.1);
    }

    .add-icon {
      width: 48rpx;
      height: 48rpx;
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      border-radius: 50%;
      color: #fff;
      font-size: 32rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16rpx;
    }

    .add-text {
      font-size: 28rpx;
      color: $primary;
      font-weight: 500;
    }
  }
}

.loading-state, .empty-state {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 80rpx 40rpx;
  text-align: center;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);

  .empty-icon {
    display: block;
    font-size: 72rpx;
    margin-bottom: 20rpx;
  }

  .empty-text {
    display: block;
    font-size: 28rpx;
    color: $text-secondary;
    margin-bottom: 8rpx;
  }

  .empty-hint {
    display: block;
    font-size: 24rpx;
    color: $text-light;
  }
}

.ledger-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  border: 1rpx solid rgba(212, 165, 116, 0.08);

  .ledger-header {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx dashed rgba(212, 165, 116, 0.2);

    .ledger-icon {
      font-size: 44rpx;
      margin-right: 16rpx;
    }

    .ledger-title {
      .name {
        display: block;
        font-size: 32rpx;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 6rpx;
      }

      .tag {
        font-size: 22rpx;
        padding: 4rpx 14rpx;
        border-radius: 16rpx;

        &.family {
          background: rgba(212, 165, 116, 0.15);
          color: $primary-dark;
        }

        &.personal {
          background: rgba(157, 181, 160, 0.15);
          color: #6B9B72;
        }
      }
    }
  }

  .ledger-stats {
    margin-bottom: 20rpx;

    .stat-row {
      display: flex;
      justify-content: space-between;

      .stat {
        text-align: center;

        .label {
          display: block;
          font-size: 24rpx;
          color: $text-light;
          margin-bottom: 6rpx;
        }

        .value {
          font-size: 30rpx;
          font-weight: 600;

          &.income { color: $income-color; }
          &.expense { color: $expense-color; }
        }
      }
    }
  }

  .ledger-actions {
    display: flex;
    gap: 16rpx;

    .action-btn {
      flex: 1;
      text-align: center;
      padding: 16rpx;
      border-radius: 12rpx;
      font-size: 26rpx;

      &.edit {
        background: rgba(212, 165, 116, 0.1);
        color: $primary-dark;
      }

      &.delete {
        background: rgba(232, 165, 152, 0.1);
        color: $expense-color;
      }
    }
  }
}

.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(92, 72, 66, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.dialog {
  width: 85%;
  background: linear-gradient(180deg, #FFFFFF 0%, $cream 100%);
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 20rpx 60rpx rgba(92, 72, 66, 0.25);

  .dialog-header {
    padding: 36rpx;
    text-align: center;
    font-size: 34rpx;
    font-weight: 600;
    color: $text-primary;
    border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3);
  }

  .dialog-body {
    padding: 32rpx;

    .form-item {
      margin-bottom: 24rpx;

      .label {
        display: block;
        font-size: 26rpx;
        color: $text-secondary;
        margin-bottom: 12rpx;
        font-weight: 500;
      }

      .input, .textarea {
        width: 100%;
        background: $beige;
        border-radius: 16rpx;
        padding: 24rpx;
        font-size: 28rpx;
        color: $text-primary;
        box-sizing: border-box;
      }

      .textarea {
        min-height: 140rpx;
      }
    }
  }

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
      }
    }
  }
}
</style>
