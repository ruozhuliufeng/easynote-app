<template>
  <view class="family-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">家庭管理</text>
      <text class="page-subtitle">温馨的家，共同记账</text>
    </view>

    <!-- 无家庭状态 -->
    <view v-if="!family && !loading" class="no-family">
      <view class="empty-card">
        <text class="empty-icon">家</text>
        <text class="empty-text">您还没有加入任何家庭</text>
        <text class="empty-hint">创建或加入一个家庭，开始共同记账吧~</text>
        <view class="action-btns">
          <button class="btn-primary" @click="showCreateDialog = true">
            <text>创建家庭</text>
          </button>
          <button class="btn-secondary" @click="showJoinDialog = true">
            <text>加入家庭</text>
          </button>
        </view>
      </view>
    </view>

    <!-- 有家庭状态 -->
    <template v-else-if="family">
      <!-- 家庭信息卡片 -->
      <view class="family-card">
        <view class="family-header">
          <view class="family-icon">家</view>
          <view class="family-title">
            <text class="family-name">{{ family.name }}</text>
            <text class="family-desc">{{ family.description || '温馨的家' }}</text>
          </view>
          <text v-if="isOwner" class="edit-btn" @click="openEditDialog">编</text>
        </view>

        <view class="family-stats">
          <view class="stat-item">
            <text class="stat-value">{{ members.length }}</text>
            <text class="stat-label">家庭成员</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value invite-code">{{ family.inviteCode }}</text>
            <text class="stat-label">邀请码</text>
          </view>
        </view>

        <view class="family-actions">
          <view class="action-btn copy" @click="copyInviteCode">
            <text>复制邀请码</text>
          </view>
          <view v-if="!isOwner" class="action-btn leave" @click="handleLeave">
            <text>退出家庭</text>
          </view>
        </view>
      </view>

      <!-- 成员列表 -->
      <view class="member-section">
        <view class="section-title">
          <text>家庭成员</text>
        </view>

        <view class="member-list">
          <view v-for="member in members" :key="member.id" class="member-card">
            <view class="member-avatar" :class="getRoleClass(member.role)">
              {{ (member.nickname || member.username).charAt(0) }}
            </view>
            <view class="member-info">
              <view class="member-name-row">
                <text class="member-name">{{ member.nickname || member.username }}</text>
                <text class="member-role" :class="getRoleClass(member.role)">
                  {{ getRoleName(member.role) }}
                </text>
              </view>
              <text class="member-join">加入于 {{ formatDate(member.joinTime) }}</text>
            </view>
            <view
              v-if="isOwner && member.role !== 1"
              class="remove-btn"
              @click="handleRemove(member)"
            >
              <text>移除</text>
            </view>
          </view>
        </view>
      </view>
    </template>

    <!-- 加载状态 -->
    <view v-if="loading" class="loading-state">
      <text>正在加载...</text>
    </view>

    <!-- 创建家庭弹窗 -->
    <view v-if="showCreateDialog" class="dialog-mask" @click="showCreateDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>创建家庭</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">家庭名称</text>
            <input class="input" v-model="createForm.name" placeholder="给家庭起个温馨的名字~" />
          </view>
          <view class="form-item">
            <text class="label">家庭描述</text>
            <textarea class="textarea" v-model="createForm.description" placeholder="写点描述吧（选填）" />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showCreateDialog = false">取消</button>
          <button class="btn-confirm" @click="handleCreate">创建</button>
        </view>
      </view>
    </view>

    <!-- 加入家庭弹窗 -->
    <view v-if="showJoinDialog" class="dialog-mask" @click="showJoinDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>加入家庭</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">邀请码</text>
            <input class="input" v-model="inviteCode" placeholder="请输入家庭邀请码" />
          </view>
          <text class="form-hint">向家庭创建者索取邀请码</text>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showJoinDialog = false">取消</button>
          <button class="btn-confirm" @click="handleJoin">加入</button>
        </view>
      </view>
    </view>

    <!-- 编辑家庭弹窗 -->
    <view v-if="showEditDialog" class="dialog-mask" @click="showEditDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>编辑家庭</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">家庭名称</text>
            <input class="input" v-model="editForm.name" placeholder="请输入家庭名称" />
          </view>
          <view class="form-item">
            <text class="label">家庭描述</text>
            <textarea class="textarea" v-model="editForm.description" placeholder="请输入家庭描述" />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showEditDialog = false">取消</button>
          <button class="btn-confirm" @click="handleEdit">保存</button>
        </view>
      </view>
    </view>

    <!-- 自定义底部导航 -->
    <CustomTabBar :current="2" />
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import CustomTabBar from '@/components/CustomTabBar.vue'
import {
  getCurrentFamily,
  createFamily,
  updateFamily,
  joinFamily,
  leaveFamily,
  getFamilyMembers,
  removeFamilyMember,
  type Family,
  type FamilyMember
} from '@/api/family'

const userStore = useUserStore()
const family = ref<Family | null>(null)
const members = ref<FamilyMember[]>([])
const loading = ref(false)

const showCreateDialog = ref(false)
const showJoinDialog = ref(false)
const showEditDialog = ref(false)

const createForm = reactive({ name: '', description: '' })
const editForm = reactive({ name: '', description: '' })
const inviteCode = ref('')

const isOwner = computed(() => {
  if (!family.value) return false
  return family.value.createUser === userStore.userInfo?.id
})

const formatDate = (date: string) => {
  if (!date) return ''
  return date.split('T')[0]
}

const fetchFamily = async () => {
  loading.value = true
  try {
    const res = await getCurrentFamily()
    if (res.code === 200) {
      family.value = res.data
      if (res.data) {
        fetchMembers()
      }
    }
  } catch (e) {
    family.value = null
  } finally {
    loading.value = false
  }
}

const fetchMembers = async () => {
  if (!family.value) return
  try {
    const res = await getFamilyMembers(family.value.id)
    if (res.code === 200) {
      members.value = res.data || []
    }
  } catch (e) {
    members.value = []
  }
}

const handleCreate = async () => {
  if (!createForm.name) {
    uni.showToast({ title: '请输入家庭名称', icon: 'none' })
    return
  }
  try {
    await createFamily(createForm)
    uni.showToast({ title: '创建成功，欢迎回家~', icon: 'success' })
    showCreateDialog.value = false
    createForm.name = ''
    createForm.description = ''
    fetchFamily()
  } catch (e) {}
}

const handleJoin = async () => {
  if (!inviteCode.value) {
    uni.showToast({ title: '请输入邀请码', icon: 'none' })
    return
  }
  try {
    await joinFamily(inviteCode.value)
    uni.showToast({ title: '加入成功，欢迎回家~', icon: 'success' })
    showJoinDialog.value = false
    inviteCode.value = ''
    fetchFamily()
  } catch (e) {}
}

const openEditDialog = () => {
  if (family.value) {
    editForm.name = family.value.name
    editForm.description = family.value.description || ''
  }
  showEditDialog.value = true
}

const handleEdit = async () => {
  if (!family.value || !editForm.name) {
    uni.showToast({ title: '请输入家庭名称', icon: 'none' })
    return
  }
  try {
    await updateFamily(editForm)
    uni.showToast({ title: '更新成功', icon: 'success' })
    showEditDialog.value = false
    fetchFamily()
  } catch (e) {}
}

const handleLeave = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出当前家庭吗？',
    confirmColor: '#E8A598',
    success: async (res) => {
      if (res.confirm) {
        try {
          await leaveFamily()
          uni.showToast({ title: '已退出家庭', icon: 'success' })
          family.value = null
          members.value = []
        } catch (e) {}
      }
    }
  })
}

const handleRemove = (member: FamilyMember) => {
  if (!family.value) return
  uni.showModal({
    title: '确认移除',
    content: `确定要移除成员"${member.nickname || member.username}"吗？`,
    confirmColor: '#E8A598',
    success: async (res) => {
      if (res.confirm) {
        try {
          await removeFamilyMember(member.id)
          uni.showToast({ title: '移除成功', icon: 'success' })
          fetchMembers()
        } catch (e) {}
      }
    }
  })
}

const copyInviteCode = () => {
  if (!family.value?.inviteCode) return
  uni.setClipboardData({
    data: family.value.inviteCode,
    success: () => {
      uni.showToast({ title: '邀请码已复制', icon: 'success' })
    }
  })
}

const getRoleName = (role: number) => {
  switch (role) {
    case 1: return '创建者'
    case 2: return '管理员'
    default: return '成员'
  }
}

const getRoleClass = (role: number) => {
  switch (role) {
    case 1: return 'owner'
    case 2: return 'admin'
    default: return 'member'
  }
}

onMounted(() => fetchFamily())
onShow(() => fetchFamily())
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

.family-page {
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

// 无家庭状态
.no-family {
  .empty-card {
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border-radius: 24rpx;
    padding: 60rpx 40rpx;
    text-align: center;
    box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);

    .empty-icon {
      display: block;
      font-size: 80rpx;
      margin-bottom: 20rpx;
    }

    .empty-text {
      display: block;
      font-size: 30rpx;
      color: $text-primary;
      font-weight: 500;
      margin-bottom: 10rpx;
    }

    .empty-hint {
      display: block;
      font-size: 26rpx;
      color: $text-light;
      margin-bottom: 40rpx;
    }

    .action-btns {
      display: flex;
      gap: 20rpx;
      justify-content: center;

      button {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8rpx;
        padding: 24rpx 36rpx;
        border-radius: 16rpx;
        font-size: 28rpx;
        font-weight: 500;
        border: none;

        .btn-icon {
          font-size: 24rpx;
        }
      }

      .btn-primary {
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
        color: #FFFDF9;
        box-shadow: 0 8rpx 24rpx rgba(212, 165, 116, 0.3);
      }

      .btn-secondary {
        background: linear-gradient(135deg, rgba(157, 181, 160, 0.15) 0%, rgba(157, 181, 160, 0.1) 100%);
        color: $secondary;
        border: 2rpx solid rgba(157, 181, 160, 0.3);
      }
    }
  }
}

// 家庭信息卡片
.family-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  border: 1rpx solid rgba(212, 165, 116, 0.1);

  .family-header {
    display: flex;
    align-items: center;
    margin-bottom: 24rpx;
    padding-bottom: 20rpx;
    border-bottom: 2rpx dashed rgba(212, 165, 116, 0.2);

    .family-icon {
      font-size: 48rpx;
      margin-right: 16rpx;
    }

    .family-title {
      flex: 1;

      .family-name {
        display: block;
        font-size: 32rpx;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 4rpx;
      }

      .family-desc {
        font-size: 24rpx;
        color: $text-light;
      }
    }

    .edit-btn {
      font-size: 28rpx;
      padding: 10rpx;
    }
  }

  .family-stats {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;

    .stat-item {
      flex: 1;
      text-align: center;

      .stat-value {
        display: block;
        font-size: 36rpx;
        font-weight: 600;
        color: $primary;
        margin-bottom: 6rpx;

        &.invite-code {
          font-family: monospace;
          letter-spacing: 2rpx;
          font-size: 32rpx;
        }
      }

      .stat-label {
        font-size: 24rpx;
        color: $text-light;
      }
    }

    .stat-divider {
      width: 1rpx;
      height: 60rpx;
      background: linear-gradient(180deg, transparent, rgba(212, 165, 116, 0.3), transparent);
    }
  }

  .family-actions {
    display: flex;
    gap: 16rpx;

    .action-btn {
      flex: 1;
      text-align: center;
      padding: 18rpx;
      border-radius: 14rpx;
      font-size: 26rpx;

      &.copy {
        background: rgba(212, 165, 116, 0.1);
        color: $primary-dark;
      }

      &.leave {
        background: rgba(232, 165, 152, 0.1);
        color: $expense-color;
      }
    }
  }
}

// 成员列表
.member-section {
  .section-title {
    display: flex;
    align-items: center;
    font-size: 30rpx;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 20rpx;

    .icon {
      margin-right: 10rpx;
    }
  }

  .member-list {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
  }

  .member-card {
    display: flex;
    align-items: center;
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border-radius: 20rpx;
    padding: 24rpx;
    box-shadow: 0 6rpx 20rpx rgba(212, 165, 116, 0.1);
    border: 1rpx solid rgba(212, 165, 116, 0.08);

    .member-avatar {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32rpx;
      color: #fff;
      margin-right: 20rpx;

      &.owner {
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      }

      &.admin {
        background: linear-gradient(135deg, $secondary 0%, #7CA880 100%);
      }

      &.member {
        background: linear-gradient(135deg, #B5A08A 0%, #9A8775 100%);
      }
    }

    .member-info {
      flex: 1;

      .member-name-row {
        display: flex;
        align-items: center;
        gap: 12rpx;
        margin-bottom: 6rpx;

        .member-name {
          font-size: 28rpx;
          font-weight: 500;
          color: $text-primary;
        }

        .member-role {
          font-size: 20rpx;
          padding: 4rpx 12rpx;
          border-radius: 12rpx;

          &.owner {
            background: rgba(212, 165, 116, 0.15);
            color: $primary-dark;
          }

          &.admin {
            background: rgba(157, 181, 160, 0.15);
            color: #6B9B72;
          }

          &.member {
            background: rgba(181, 160, 138, 0.15);
            color: $text-secondary;
          }
        }
      }

      .member-join {
        font-size: 22rpx;
        color: $text-light;
      }
    }

    .remove-btn {
      padding: 12rpx 20rpx;
      background: rgba(232, 165, 152, 0.1);
      border-radius: 10rpx;
      font-size: 24rpx;
      color: $expense-color;
    }
  }
}

// 加载状态
.loading-state {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 60rpx;
  text-align: center;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  color: $text-light;
}

// 弹窗样式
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
    padding: 32rpx;
    text-align: center;
    font-size: 32rpx;
    font-weight: 600;
    color: $text-primary;
    border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3);
  }

  .dialog-body {
    padding: 28rpx;

    .form-item {
      margin-bottom: 20rpx;

      .label {
        display: block;
        font-size: 26rpx;
        color: $text-secondary;
        margin-bottom: 10rpx;
        font-weight: 500;
      }

      .input, .textarea {
        width: 100%;
        background: $beige;
        border-radius: 14rpx;
        padding: 20rpx;
        font-size: 28rpx;
        color: $text-primary;
        box-sizing: border-box;
      }

      .textarea {
        min-height: 120rpx;
      }
    }

    .form-hint {
      display: block;
      font-size: 24rpx;
      color: $text-light;
      text-align: center;
      margin-top: 10rpx;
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
      padding: 26rpx 0;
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
