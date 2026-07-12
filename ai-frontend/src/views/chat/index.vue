<template>
  <div class="chat-page">
    <header class="chat-header">
      <h1 class="chat-title">NextGen AI</h1>
      <p class="chat-subtitle">Streaming chat starter with session context and exportable transcripts.</p>
    </header>

    <main ref="messageListRef" class="chat-messages" role="log" aria-live="polite">
      <div v-if="messages.length === 0" class="chat-empty">
        <p class="chat-empty-title">Start a new conversation</p>
        <p class="chat-empty-hint">Ask a question, draft a prompt, or test your provider connection.</p>
      </div>

      <div
        v-for="msg in messages"
        :key="msg.id"
        class="message-row"
        :class="msg.role === 'user' ? 'message-row--user' : 'message-row--assistant'"
      >
        <div
          class="message-bubble"
          :class="msg.role === 'user' ? 'message-bubble--user' : 'message-bubble--assistant'"
        >
          <span v-if="msg.streaming && !msg.content" class="typing-indicator">
            <span /><span /><span />
          </span>
          <p v-else class="message-text">{{ msg.content }}</p>
        </div>
      </div>
    </main>

    <footer class="chat-input-bar">
      <form class="chat-form" @submit.prevent="handleSend">
        <textarea
          v-model="inputText"
          class="chat-textarea"
          placeholder="Type a message. Enter sends, Shift+Enter adds a new line."
          rows="1"
          :disabled="isStreaming"
          @keydown="onKeydown"
          @input="autoResize"
        />
        <button
          type="submit"
          class="chat-send-btn"
          :disabled="isStreaming || !canSend"
          :aria-busy="isStreaming"
        >
          <span v-if="isStreaming" class="send-loading" />
          <span v-else>Send</span>
        </button>
      </form>
      <div class="chat-actions">
        <span class="chat-meter">{{ inputText.length }}/{{ MAX_PROMPT_CHARS }}</span>
        <button type="button" :disabled="!isStreaming" @click="cancelStream">Stop</button>
        <button type="button" :disabled="messages.length === 0 || isStreaming" @click="exportTranscript">Export MD</button>
        <button type="button" :disabled="messages.length === 0 || isStreaming" @click="clearConversation">Clear</button>
      </div>
      <p v-if="errorMessage" class="chat-error" role="alert">{{ errorMessage }}</p>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { streamChat } from '@/api/chat'

type MessageRole = 'user' | 'assistant'

interface ChatMessage {
  id: string
  role: MessageRole
  content: string
  streaming?: boolean
}

const STORAGE_KEY = 'nextgen_conversation_id'
const MAX_PROMPT_CHARS = 8000

const messages = ref<ChatMessage[]>([])
const inputText = ref('')
const isStreaming = ref(false)
const errorMessage = ref('')
const messageListRef = ref<HTMLElement | null>(null)
const conversationId = ref('')
const abortController = ref<AbortController | null>(null)

const canSend = computed(() => {
  const trimmed = inputText.value.trim()
  return trimmed.length > 0 && trimmed.length <= MAX_PROMPT_CHARS
})

function createId(): string {
  return `${Date.now()}-${Math.random().toString(36).slice(2, 9)}`
}

function ensureConversationId(): string {
  if (conversationId.value) return conversationId.value
  const stored = sessionStorage.getItem(STORAGE_KEY)
  if (stored) {
    conversationId.value = stored
    return stored
  }
  const id = crypto.randomUUID()
  conversationId.value = id
  sessionStorage.setItem(STORAGE_KEY, id)
  return id
}

function scrollToBottom(): void {
  nextTick(() => {
    const el = messageListRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

watch(messages, scrollToBottom, { deep: true })

onMounted(() => {
  ensureConversationId()
})

function autoResize(event: Event): void {
  const target = event.target as HTMLTextAreaElement
  target.style.height = 'auto'
  target.style.height = `${Math.min(target.scrollHeight, 160)}px`
}

function onKeydown(event: KeyboardEvent): void {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    handleSend()
  }
}

function cancelStream(): void {
  abortController.value?.abort()
  isStreaming.value = false
  const last = messages.value[messages.value.length - 1]
  if (last?.role === 'assistant') {
    last.streaming = false
    if (!last.content) last.content = 'Generation stopped.'
  }
}

function clearConversation(): void {
  messages.value = []
  errorMessage.value = ''
  const id = crypto.randomUUID()
  conversationId.value = id
  sessionStorage.setItem(STORAGE_KEY, id)
}

function exportTranscript(): void {
  const exportedAt = new Date().toISOString()
  const body = messages.value
    .filter((message) => message.content.trim())
    .map((message) => `## ${message.role === 'user' ? 'User' : 'Assistant'}\n\n${message.content.trim()}`)
    .join('\n\n')
  const transcript = [
    '# NextGen AI Transcript',
    '',
    `Conversation ID: ${conversationId.value || ensureConversationId()}`,
    `Exported: ${exportedAt}`,
    '',
    body || '_No messages yet._',
    ''
  ].join('\n')

  const blob = new Blob([transcript], { type: 'text/markdown;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `nextgen-transcript-${exportedAt.slice(0, 10)}.md`
  link.click()
  URL.revokeObjectURL(url)
}

async function handleSend(): Promise<void> {
  const prompt = inputText.value.trim()
  if (!prompt || isStreaming.value) return
  if (prompt.length > MAX_PROMPT_CHARS) {
    errorMessage.value = `Message is too long. Maximum ${MAX_PROMPT_CHARS} characters are allowed.`
    return
  }

  errorMessage.value = ''
  inputText.value = ''
  const contextMessages = messages.value
    .filter((message) => !message.streaming && message.content.trim())
    .slice(-8)
    .map((message) => ({ role: message.role, content: message.content }))

  messages.value.push({
    id: createId(),
    role: 'user',
    content: prompt
  })

  messages.value.push({
    id: createId(),
    role: 'assistant',
    content: '',
    streaming: true
  })
  const assistantIndex = messages.value.length - 1

  isStreaming.value = true
  abortController.value = new AbortController()

  try {
    await streamChat(
      {
        prompt,
        conversationId: ensureConversationId(),
        messages: contextMessages
      },
      {
        onChunk: (text) => {
          messages.value[assistantIndex].content += text
        },
        onDone: () => {
          messages.value[assistantIndex].streaming = false
        },
        onError: (err) => {
          errorMessage.value = err.message
          if (!messages.value[assistantIndex].content) {
            messages.value[assistantIndex].content = 'Response generation failed. Please retry after checking the backend service.'
          }
          messages.value[assistantIndex].streaming = false
        }
      },
      abortController.value.signal
    )
  } catch {
    if (!messages.value[assistantIndex].content) {
      messages.value[assistantIndex].content = 'Request failed. Check the network connection or backend service.'
    }
    messages.value[assistantIndex].streaming = false
  } finally {
    isStreaming.value = false
    abortController.value = null
    scrollToBottom()
  }
}
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-width: 820px;
  margin: 0 auto;
  background: #f7f7f8;
}

.chat-header {
  flex-shrink: 0;
  padding: 16px 20px 12px;
  border-bottom: 1px solid #e5e5e5;
  background: #fff;
}

.chat-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: #0d0d0d;
}

.chat-subtitle {
  margin-top: 2px;
  font-size: 0.8125rem;
  color: #6e6e80;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px 16px 16px;
  scroll-behavior: smooth;
}

.chat-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 240px;
  color: #6e6e80;
  text-align: center;
}

.chat-empty-title {
  font-size: 1.25rem;
  font-weight: 500;
  color: #353740;
}

.chat-empty-hint {
  margin-top: 8px;
  font-size: 0.875rem;
}

.message-row {
  display: flex;
  margin-bottom: 16px;
}

.message-row--user {
  justify-content: flex-end;
}

.message-row--assistant {
  justify-content: flex-start;
}

.message-bubble {
  max-width: min(85%, 640px);
  padding: 12px 16px;
  border-radius: 18px;
  line-height: 1.55;
  word-break: break-word;
  white-space: pre-wrap;
}

.message-bubble--user {
  background: #10a37f;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message-bubble--assistant {
  background: #ececf1;
  color: #0d0d0d;
  border-bottom-left-radius: 4px;
}

.message-text {
  margin: 0;
  font-size: 0.9375rem;
}

.typing-indicator {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  height: 20px;
}

.typing-indicator span {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #8e8ea0;
  animation: bounce 1.2s infinite ease-in-out;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.15s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.3s;
}

@keyframes bounce {
  0%,
  80%,
  100% {
    transform: translateY(0);
    opacity: 0.5;
  }
  40% {
    transform: translateY(-5px);
    opacity: 1;
  }
}

.chat-input-bar {
  flex-shrink: 0;
  padding: 12px 16px 20px;
  background: linear-gradient(180deg, transparent 0%, #f7f7f8 24%);
}

.chat-form {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  padding: 10px 12px;
  background: #fff;
  border: 1px solid #d9d9e3;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgb(0 0 0 / 6%);
}

.chat-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.chat-actions button {
  border: 1px solid #d9d9e3;
  border-radius: 999px;
  background: #fff;
  color: #4b5563;
  padding: 5px 10px;
  font-size: 0.75rem;
}

.chat-actions button:disabled {
  opacity: 0.45;
}

.chat-meter {
  align-self: center;
  color: #6b7280;
  font-size: 0.75rem;
}

.chat-textarea {
  flex: 1;
  min-height: 24px;
  max-height: 160px;
  padding: 4px 0;
  border: none;
  outline: none;
  resize: none;
  background: transparent;
  color: #0d0d0d;
  line-height: 1.5;
}

.chat-textarea:disabled {
  opacity: 0.6;
}

.chat-textarea::placeholder {
  color: #8e8ea0;
}

.chat-send-btn {
  flex-shrink: 0;
  min-width: 72px;
  height: 36px;
  padding: 0 16px;
  border: none;
  border-radius: 10px;
  background: #10a37f;
  color: #fff;
  font-size: 0.875rem;
  font-weight: 500;
  transition: background 0.15s ease;
}

.chat-send-btn:hover:not(:disabled) {
  background: #0d8c6d;
}

.chat-send-btn:disabled {
  background: #a8d5c8;
  color: #fff;
}

.send-loading {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 2px solid rgb(255 255 255 / 35%);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.chat-error {
  margin-top: 8px;
  padding-left: 4px;
  font-size: 0.8125rem;
  color: #d92d20;
}
</style>
