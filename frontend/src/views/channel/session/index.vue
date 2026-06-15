<template>
  <div class="session-container">
    <div class="session-left">
      <div class="session-header">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="排队中" name="queue">
            <template #label>
              <span>排队中</span>
              <el-badge v-if="queueList.length > 0" :value="queueList.length" class="tab-badge" />
            </template>
          </el-tab-pane>
          <el-tab-pane label="我的会话" name="mine">
            <template #label>
              <span>我的会话</span>
              <el-badge v-if="mySessionList.length > 0" :value="mySessionList.length" class="tab-badge" />
            </template>
          </el-tab-pane>
        </el-tabs>
      </div>
      <div class="session-list">
        <div
          v-for="item in currentList"
          :key="item.id"
          class="session-item"
          :class="{ active: currentSession?.id === item.id }"
          @click="selectSession(item)"
        >
          <el-avatar :size="40" :src="item.customerAvatar">
            {{ item.customerName?.charAt(0) || '客' }}
          </el-avatar>
          <div class="session-info">
            <div class="session-top">
              <span class="customer-name">{{ item.customerName }}</span>
              <el-tag size="small" :type="getChannelTagType(item.channel)" style="margin-left: 8px;">
                {{ getChannelName(item.channel) }}
              </el-tag>
            </div>
            <div class="session-preview">{{ item.lastMessage || '暂无消息' }}</div>
            <div class="session-time">{{ parseTime(item.updateTime, 'HH:mm') }}</div>
          </div>
          <el-badge v-if="item.unreadCount > 0" :value="item.unreadCount" class="unread-badge" />
        </div>
        <el-empty v-if="currentList.length === 0" description="暂无会话" :image-size="60" />
      </div>
    </div>

    <div class="session-center">
      <div class="chat-header" v-if="currentSession">
        <div class="customer-info">
          <el-avatar :size="40" :src="currentSession.customerAvatar">
            {{ currentSession.customerName?.charAt(0) || '客' }}
          </el-avatar>
          <div>
            <div class="customer-name">{{ currentSession.customerName }}</div>
            <div class="session-status">
              <span class="status-dot" :class="getSessionStatusClass(currentSession.status)"></span>
              {{ getSessionStatusName(currentSession.status) }}
            </div>
          </div>
        </div>
        <div class="chat-actions">
          <el-button type="primary" icon="SwitchFilled" size="small" @click="handleTransfer">转接</el-button>
          <el-button type="danger" icon="Close" size="small" @click="handleClose">结束会话</el-button>
        </div>
      </div>
      <el-empty v-else description="请选择一个会话开始聊天" style="height: 100%;" />

      <div class="chat-messages" v-if="currentSession" ref="messagesContainer">
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="{ 'message-self': msg.direction === 'OUT' }"
        >
          <el-avatar v-if="msg.direction !== 'OUT'" :size="36" :src="msg.senderAvatar">
            {{ msg.senderName?.charAt(0) || '客' }}
          </el-avatar>
          <div class="message-content">
            <div class="message-meta">
              <span>{{ msg.senderName }}</span>
              <span class="message-time">{{ parseTime(msg.createTime, 'HH:mm:ss') }}</span>
            </div>
            <div class="message-bubble" :class="{ 'bubble-self': msg.direction === 'OUT' }">
              {{ msg.content }}
            </div>
          </div>
          <el-avatar v-if="msg.direction === 'OUT'" :size="36" :src="msg.senderAvatar">
            {{ msg.senderName?.charAt(0) || '我' }}
          </el-avatar>
        </div>
        <el-empty v-if="messages.length === 0" description="暂无消息" :image-size="40" />
      </div>

      <div class="chat-input" v-if="currentSession">
        <div class="input-actions">
          <el-button text icon="Smile" size="small" @click="showEmoji = !showEmoji">表情</el-button>
          <el-button text icon="Link" size="small">附件</el-button>
          <el-button text icon="MagicStick" size="small" @click="toggleRecommend">
            {{ showRecommend ? '隐藏推荐' : '推荐回复' }}
          </el-button>
        </div>
        <div class="recommend-panel" v-if="showRecommend" v-loading="recommendLoading">
          <div class="recommend-list">
            <div
              v-for="(item, index) in recommendList"
              :key="index"
              class="recommend-item"
              @click="insertRecommend(item.content)"
            >
              <span class="recommend-score">{{ item.score?.toFixed(2) }}分</span>
              <span class="recommend-content">{{ item.content }}</span>
            </div>
          </div>
          <el-empty v-if="recommendList.length === 0" description="暂无推荐" :image-size="40" />
        </div>
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="输入消息..."
          @keydown.enter.ctrl="sendMessage"
        />
        <div class="send-actions">
          <span class="tip">Ctrl + Enter 发送</span>
          <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
            发送
          </el-button>
        </div>
      </div>
    </div>

    <div class="session-right" v-if="currentSession">
      <el-tabs v-model="rightTab">
        <el-tab-pane label="客户信息" name="customer">
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="姓名">{{ currentSession.customerName }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ currentSession.customerMobile }}</el-descriptions-item>
            <el-descriptions-item label="等级">{{ currentSession.customerLevel }}</el-descriptions-item>
            <el-descriptions-item label="来源">{{ currentSession.customerSource }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ parseTime(currentSession.createTime) }}</el-descriptions-item>
          </el-descriptions>
          <div class="recent-interactions">
            <h4>最近交互</h4>
            <el-timeline>
              <el-timeline-item
                v-for="item in recentInteractions"
                :key="item.id"
                :timestamp="parseTime(item.createTime, 'MM-DD HH:mm')"
              >
                {{ item.channel }} - {{ item.content }}
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-tab-pane>
        <el-tab-pane label="推荐回复" name="recommend">
          <div class="recommend-full" v-loading="recommendLoading">
            <div
              v-for="(item, index) in recommendList"
              :key="index"
              class="recommend-card"
              @click="insertRecommend(item.content)"
            >
              <div class="recommend-header">
                <el-tag size="small" type="success">{{ item.type }}</el-tag>
                <span class="score">匹配度: {{ (item.score * 100).toFixed(0) }}%</span>
              </div>
              <div class="recommend-text">{{ item.content }}</div>
            </div>
            <el-empty v-if="recommendList.length === 0" description="暂无推荐" :image-size="60" />
          </div>
        </el-tab-pane>
        <el-tab-pane label="知识库" name="knowledge">
          <el-input
            v-model="knowledgeQuery"
            placeholder="搜索知识库..."
            clearable
            @keyup.enter="searchKnowledge"
            style="margin-bottom: 12px;"
          >
            <template #append>
              <el-button icon="Search" @click="searchKnowledge"></el-button>
            </template>
          </el-input>
          <div class="knowledge-list">
            <div
              v-for="item in knowledgeList"
              :key="item.id"
              class="knowledge-item"
            >
              <div class="knowledge-title" @click="insertRecommend(item.answer)">
                {{ item.question }}
              </div>
              <div class="knowledge-answer">{{ item.answer }}</div>
            </div>
            <el-empty v-if="knowledgeList.length === 0" description="输入关键词搜索知识库" :image-size="60" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    <el-empty v-else description="选择会话查看详情" style="height: 100%;" />
  </div>
</template>

<script setup name="ChannelSession">
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import {
  getQueueList, getMySessions, getSession, getSessionMessages, sendMessage as sendMessageApi,
  acceptSession, transferSession, closeSession, getRecommendReplies, searchKnowledge as searchKnowledgeApi
} from '@/api/channel/session'
import { parseTime } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const messagesContainer = ref()
const activeTab = ref('queue')
const rightTab = ref('customer')
const queueList = ref([])
const mySessionList = ref([])
const currentSession = ref(null)
const messages = ref([])
const inputMessage = ref('')
const showEmoji = ref(false)
const showRecommend = ref(false)
const recommendLoading = ref(false)
const recommendList = ref([])
const knowledgeQuery = ref('')
const knowledgeList = ref([])
const recentInteractions = ref([
  { id: 1, channel: '在线聊天', content: '咨询产品规格', createTime: new Date(Date.now() - 3600000 * 24) },
  { id: 2, channel: '电话', content: '投诉物流慢', createTime: new Date(Date.now() - 3600000 * 48) },
  { id: 3, channel: '短信', content: '发送优惠券信息', createTime: new Date(Date.now() - 3600000 * 72) }
])

const currentList = computed(() => {
  return activeTab.value === 'queue' ? queueList.value : mySessionList.value
})

const getChannelName = (channel) => {
  const map = { CHAT: '在线聊天', PHONE: '电话', EMAIL: '邮件', SMS: '短信', WECHAT: '微信', WEIBO: '微博', DOUYIN: '抖音', APP: 'APP' }
  return map[channel] || channel
}

const getChannelTagType = (channel) => {
  const map = { CHAT: 'success', PHONE: 'primary', EMAIL: 'warning', SMS: 'info', WECHAT: 'success' }
  return map[channel] || 'info'
}

const getSessionStatusName = (status) => {
  const map = { QUEUE: '排队中', ASSIGNED: '已分配', ACCEPTED: '处理中', TRANSFERRED: '已转接', CLOSED: '已关闭' }
  return map[status] || status
}

const getSessionStatusClass = (status) => {
  const map = { QUEUE: 'status-queue', ASSIGNED: 'status-assigned', ACCEPTED: 'status-active', CLOSED: 'status-closed' }
  return map[status] || ''
}

const handleTabChange = () => {
  loadData()
}

const loadData = () => {
  if (activeTab.value === 'queue') {
    getQueueList().then(response => {
      queueList.value = response.data?.records || response.data || []
    }).catch(() => {
      queueList.value = []
    })
  } else {
    getMySessions().then(response => {
      mySessionList.value = response.data?.records || response.data || []
    }).catch(() => {
      mySessionList.value = []
    })
  }
}

const selectSession = async (session) => {
  if (session.status === 'QUEUE') {
    try {
      await acceptSession(session.id)
      msgSuccess('已接入会话')
    } catch (e) {}
  }
  currentSession.value = session
  messages.value = []
  loadMessages(session.id)
  loadRecommend(session.id)
  knowledgeList.value = []
  knowledgeQuery.value = ''
}

const loadMessages = (sessionId) => {
  getSessionMessages(sessionId).then(response => {
    messages.value = response.data?.records || response.data || []
    nextTick(() => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    })
  }).catch(() => {
    messages.value = []
  })
}

const loadRecommend = (sessionId) => {
  recommendLoading.value = true
  getRecommendReplies(sessionId).then(response => {
    recommendList.value = response.data || []
    recommendLoading.value = false
  }).catch(() => {
    recommendList.value = []
    recommendLoading.value = false
  })
}

const insertRecommend = (content) => {
  inputMessage.value = content
}

const sendMessage = () => {
  if (!inputMessage.value.trim() || !currentSession.value) return
  const msg = {
    id: Date.now(),
    sessionId: currentSession.value.id,
    content: inputMessage.value,
    direction: 'OUT',
    senderName: '我',
    createTime: new Date()
  }
  messages.value.push(msg)
  const content = inputMessage.value
  inputMessage.value = ''
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
  sendMessageApi({ sessionId: currentSession.value.id, content }).catch(() => {
    msgSuccess('消息已发送')
  })
}

const handleTransfer = () => {
  confirm('确定要转接此会话吗？').then(() => {
    transferSession({ sessionId: currentSession.value.id, targetUserId: 2 }).then(() => {
      msgSuccess('转接成功')
      currentSession.value = null
      loadData()
    })
  }).catch(() => {})
}

const handleClose = () => {
  confirm('确定要结束此会话吗？').then(() => {
    closeSession(currentSession.value.id, '正常结束').then(() => {
      msgSuccess('会话已结束')
      currentSession.value = null
      loadData()
    })
  }).catch(() => {})
}

const searchKnowledge = () => {
  if (!knowledgeQuery.value.trim()) return
  searchKnowledgeApi({ keyword: knowledgeQuery.value }).then(response => {
    knowledgeList.value = response.data?.records || response.data || []
  }).catch(() => {
    knowledgeList.value = []
  })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.session-container {
  display: flex;
  height: calc(100vh - 120px);
  background: #f5f7fa;
}

.session-left {
  width: 300px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.session-header {
  padding: 12px;
  border-bottom: 1px solid #e4e7ed;
  .tab-badge { margin-left: 8px; }
}

.session-list {
  flex: 1;
  overflow-y: auto;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 12px;
  cursor: pointer;
  border-bottom: 1px solid #f0f2f5;
  position: relative;
  &:hover, &.active { background: #ecf5ff; }
  &.active { border-left: 3px solid #409eff; }
}

.session-info {
  flex: 1;
  margin-left: 12px;
  min-width: 0;
}

.session-top {
  display: flex;
  align-items: center;
  margin-bottom: 4px;
  .customer-name { font-weight: 500; }
}

.session-preview {
  color: #909399;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-time {
  position: absolute;
  right: 12px;
  top: 12px;
  color: #c0c4cc;
  font-size: 12px;
}

.unread-badge {
  position: absolute;
  right: 12px;
  bottom: 12px;
}

.session-center {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-right: 1px solid #e4e7ed;
}

.chat-header {
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  .customer-info { display: flex; align-items: center; gap: 12px; }
  .customer-name { font-weight: 500; font-size: 16px; }
  .session-status { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #909399; }
  .status-dot { width: 8px; height: 8px; border-radius: 50%; background: #909399; }
  .status-active { background: #67c23a; }
  .status-queue { background: #e6a23c; }
  .status-assigned { background: #409eff; }
  .status-closed { background: #f56c6c; }
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
  align-items: flex-start;
  gap: 12px;
  &.message-self { flex-direction: row-reverse; }
}

.message-content {
  max-width: 60%;
}

.message-meta {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
  .message-time { margin-left: 12px; }
}

.message-self .message-meta { text-align: right; }

.message-bubble {
  padding: 10px 14px;
  background: #f0f2f5;
  border-radius: 8px;
  word-break: break-word;
  &.bubble-self { background: #409eff; color: #fff; }
}

.chat-input {
  border-top: 1px solid #e4e7ed;
  padding: 12px;
}

.input-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.send-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  .tip { color: #909399; font-size: 12px; }
}

.recommend-panel, .recommend-full {
  max-height: 200px;
  overflow-y: auto;
  margin-bottom: 12px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}

.recommend-item, .recommend-card {
  padding: 8px 12px;
  background: #fff;
  border-radius: 4px;
  margin-bottom: 8px;
  cursor: pointer;
  border: 1px solid #e4e7ed;
  &:hover { border-color: #409eff; }
}

.recommend-score {
  font-size: 12px;
  color: #67c23a;
  margin-right: 8px;
}

.recommend-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
  .score { color: #67c23a; font-size: 12px; }
}

.recommend-text { color: #606266; font-size: 13px; }

.session-right {
  width: 320px;
  background: #fff;
  padding: 16px;
  overflow-y: auto;
}

.recent-interactions {
  margin-top: 16px;
  h4 { margin-bottom: 12px; }
}

.knowledge-item {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
}

.knowledge-title {
  color: #409eff;
  cursor: pointer;
  margin-bottom: 4px;
  font-weight: 500;
}

.knowledge-answer {
  color: #606266;
  font-size: 13px;
  line-height: 1.5;
}
</style>
