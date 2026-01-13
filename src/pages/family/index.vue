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
        <view class="empty-icon">
          <uni-icons type="home" size="48" color="var(--text-tertiary)" />
        </view>
        <text class="empty-text">您还没有加入任何家庭</text>
        <text class="empty-hint">创建或加入一个家庭，开始共同记账吧~</text>
        <view class="action-btns">
          <button class="btn-primary" @click="openCreateDialog">
            <text>创建家庭</text>
          </button>
          <button class="btn-secondary" @click="openJoinDialog">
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
          <view class="family-icon">
            <uni-icons type="home-filled" size="32" color="var(--accent-cyan)" />
          </view>
          <view class="family-title">
            <text class="family-name">{{ family.name }}</text>
            <text class="family-desc">{{ family.description || '温馨的家' }}</text>
          </view>
          <view v-if="isOwner" class="edit-btn" @click="openEditDialog">
            <uni-icons type="compose" size="22" color="var(--accent-cyan)" />
          </view>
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
      <view class="dialog" :key="'create'+dialogKey" @click.stop>
        <view class="dialog-header">
          <text>创建家庭</text>
        </view>
        <view class="dialog-body" @click.stop>
          <view class="form-item">
            <text class="label">家庭名称</text>
            <input
              class="input"
              v-model="createForm.name"
              placeholder="给家庭起个温馨的名字~"
              :focus="showCreateDialog"
              :adjust-position="true"
              @click.stop
            />
          </view>
          <view class="form-item">
            <text class="label">家庭描述</text>
            <textarea
              class="textarea"
              v-model="createForm.description"
              placeholder="写点描述吧（选填）"
              :adjust-position="true"
              @click.stop
            />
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
      <view class="dialog" :key="'join'+dialogKey" @click.stop>
        <view class="dialog-header">
          <text>加入家庭</text>
        </view>
        <view class="dialog-body" @click.stop>
          <view class="form-item">
            <text class="label">邀请码</text>
            <input
              class="input"
              v-model="inviteCode"
              placeholder="请输入家庭邀请码"
              :focus="showJoinDialog"
              :adjust-position="true"
              @click.stop
            />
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
      <view class="dialog" :key="'edit'+dialogKey" @click.stop>
        <view class="dialog-header">
          <text>编辑家庭</text>
        </view>
        <view class="dialog-body" @click.stop>
          <view class="form-item">
            <text class="label">家庭名称</text>
            <input
              class="input"
              v-model="editForm.name"
              placeholder="请输入家庭名称"
              :focus="showEditDialog"
              :adjust-position="true"
              @click.stop
            />
          </view>
          <view class="form-item">
            <text class="label">家庭描述</text>
            <textarea
              class="textarea"
              v-model="editForm.description"
              placeholder="请输入家庭描述"
              :adjust-position="true"
              @click.stop
            />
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
const dialogKey = ref(0)

const createForm = reactive({ name: '', description: '' })
const editForm = reactive({ name: '', description: '' })
const inviteCode = ref('')

const openCreateDialog = () => {
  createForm.name = ''
  createForm.description = ''
  dialogKey.value++
  showCreateDialog.value = true
}

const openJoinDialog = () => {
  inviteCode.value = ''
  dialogKey.value++
  showJoinDialog.value = true
}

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
  dialogKey.value++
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
// 固定颜色（收支色不随主题变化）
$income-color: #7CB88F;
$expense-color: #E8A598;

.family-page {
  min-height: 100vh;
  background: var(--gradient-bg);
  padding: 24rpx;
  padding-bottom: 140rpx;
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

// 无家庭状态
.no-family {
  position: relative;
  z-index: 1;

  .empty-card {
    background: var(--bg-card);
    backdrop-filter: blur(20rpx);
    border-radius: 24rpx;
    padding: 60rpx 40rpx;
    text-align: center;
    border: 1rpx solid var(--border-color);

    .empty-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 20rpx;
    }

    .empty-text {
      display: block;
      font-size: 30rpx;
      color: var(--text-primary);
      font-weight: 500;
      margin-bottom: 10rpx;
    }

    .empty-hint {
      display: block;
      font-size: 26rpx;
      color: var(--text-tertiary);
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
        background: var(--gradient-primary);
        color: #fff;
        box-shadow: var(--shadow-glow);
      }

      .btn-secondary {
        background: var(--bg-card);
        color: var(--accent-cyan);
        border: 1rpx solid rgba(34, 211, 238, 0.3);
      }
    }
  }
}

// 家庭信息卡片
.family-card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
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

  .family-header {
    display: flex;
    align-items: center;
    margin-bottom: 24rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid var(--border-color);

    .family-icon {
      width: 56rpx;
      height: 56rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16rpx;
    }

    .family-title {
      flex: 1;

      .family-name {
        display: block;
        font-size: 32rpx;
        font-weight: 600;
        color: var(--text-primary);
        margin-bottom: 4rpx;
      }

      .family-desc {
        font-size: 24rpx;
        color: var(--text-tertiary);
      }
    }

    .edit-btn {
      padding: 10rpx;
      display: flex;
      align-items: center;
      justify-content: center;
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
        color: var(--accent-cyan);
        margin-bottom: 6rpx;

        &.invite-code {
          font-family: monospace;
          letter-spacing: 2rpx;
          font-size: 32rpx;
        }
      }

      .stat-label {
        font-size: 24rpx;
        color: var(--text-tertiary);
      }
    }

    .stat-divider {
      width: 1rpx;
      height: 60rpx;
      background: linear-gradient(180deg, transparent, var(--border-color), transparent);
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
      transition: all 0.3s;

      &.copy {
        background: rgba(74, 158, 255, 0.15);
        color: var(--accent-blue);

        &:active {
          background: rgba(74, 158, 255, 0.25);
        }
      }

      &.leave {
        background: var(--expense-bg);
        color: $expense-color;

        &:active {
          background: rgba(232, 165, 152, 0.25);
        }
      }
    }
  }
}

// 成员列表
.member-section {
  position: relative;
  z-index: 1;

  .section-title {
    display: flex;
    align-items: center;
    font-size: 30rpx;
    font-weight: 600;
    color: var(--text-primary);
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
    background: var(--bg-card);
    backdrop-filter: blur(20rpx);
    border-radius: 20rpx;
    padding: 24rpx;
    border: 1rpx solid var(--border-color);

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
        background: var(--gradient-primary);
        box-shadow: var(--shadow-glow);
      }

      &.admin {
        background: linear-gradient(135deg, var(--accent-purple) 0%, #9333ea 100%);
        box-shadow: 0 0 15rpx rgba(168, 85, 247, 0.4);
      }

      &.member {
        background: linear-gradient(135deg, #4a5568 0%, #2d3748 100%);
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
          color: var(--text-primary);
        }

        .member-role {
          font-size: 20rpx;
          padding: 4rpx 12rpx;
          border-radius: 12rpx;

          &.owner {
            background: rgba(74, 158, 255, 0.2);
            color: var(--accent-blue);
          }

          &.admin {
            background: rgba(168, 85, 247, 0.2);
            color: var(--accent-purple);
          }

          &.member {
            background: var(--bg-card);
            color: var(--text-secondary);
          }
        }
      }

      .member-join {
        font-size: 22rpx;
        color: var(--text-tertiary);
      }
    }

    .remove-btn {
      padding: 12rpx 20rpx;
      background: var(--expense-bg);
      border-radius: 10rpx;
      font-size: 24rpx;
      color: $expense-color;
    }
  }
}

// 加载状态
.loading-state {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 24rpx;
  padding: 60rpx;
  text-align: center;
  border: 1rpx solid var(--border-color);
  color: var(--text-tertiary);
  position: relative;
  z-index: 1;
}

// 弹窗样式
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.dialog {
  width: 85%;
  background: var(--bg-secondary);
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

    .form-item {
      margin-bottom: 20rpx;

      .label {
        display: block;
        font-size: 26rpx;
        color: var(--text-secondary);
        margin-bottom: 10rpx;
        font-weight: 500;
      }

      .input, .textarea {
        width: 100%;
        height: auto;
        min-height: 80rpx;
        background: var(--input-bg);
        border-radius: 14rpx;
        padding: 20rpx;
        font-size: 28rpx;
        color: var(--text-primary);
        box-sizing: border-box;
        border: 1rpx solid var(--border-color);
      }

      .textarea {
        min-height: 120rpx;
      }
    }

    .form-hint {
      display: block;
      font-size: 24rpx;
      color: var(--text-tertiary);
      text-align: center;
      margin-top: 10rpx;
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
