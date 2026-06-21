/**
 * 对话 API：通过 Fetch 消费后端 SSE，实现打字机效果。
 *
 * 约定：后端返回 text/event-stream，每条 event 的 data 为纯文本增量。
 * 对应 starter-web 中的 POST /api/chat/stream（见项目文档）。
 */

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? ''
const MAX_PROMPT_CHARS = 8000
const MAX_CONTEXT_MESSAGES = 12
const ALLOWED_ROLES = new Set(['system', 'user', 'assistant'])

export interface ChatStreamPayload {
  /** 本次用户输入 */
  prompt: string
  /** 可选：会话 ID，便于后端落库 */
  conversationId?: string
  /** 可选：已确认的上下文消息，用于多轮对话 */
  messages?: Array<{
    role: 'system' | 'user' | 'assistant'
    content: string
  }>
}

export interface StreamChatHandlers {
  /** 每收到一段文本增量时回调（用于追加到气泡） */
  onChunk: (text: string) => void
  /** 流正常结束 */
  onDone?: () => void
  /** 发生错误 */
  onError?: (error: Error) => void
}

/**
 * 发起流式对话请求，逐块解析 SSE 并触发 onChunk。
 *
 * @example
 * ```ts
 * await streamChat(
 *   { prompt: '你好' },
 *   {
 *     onChunk: (t) => { reply.value += t },
 *     onDone: () => { loading.value = false },
 *   },
 *   abortController.signal,
 * )
 * ```
 */
export async function streamChat(
  payload: ChatStreamPayload,
  handlers: StreamChatHandlers,
  signal?: AbortSignal,
): Promise<void> {
  const { onChunk, onDone, onError } = handlers
  const normalizedPayload = normalizePayload(payload)

  let response: Response
  try {
    response = await fetch(`${API_BASE}/api/chat/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'text/event-stream',
      },
      body: JSON.stringify(normalizedPayload),
      signal,
    })
  } catch (err) {
    const error = err instanceof Error ? err : new Error(String(err))
    onError?.(error)
    throw error
  }

  if (!response.ok) {
    const error = new Error(`请求失败: ${response.status} ${response.statusText}`)
    onError?.(error)
    throw error
  }

  const reader = response.body?.getReader()
  if (!reader) {
    const error = new Error('浏览器不支持 ReadableStream')
    onError?.(error)
    throw error
  }

  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  try {
    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      buffer = consumeSseBuffer(buffer, onChunk)
    }

    // 处理末尾未换行结尾的残留
    if (buffer.trim()) {
      consumeSseBuffer(buffer + '\n\n', onChunk)
    }

    onDone?.()
  } catch (err) {
    if (signal?.aborted) return
    const error = err instanceof Error ? err : new Error(String(err))
    onError?.(error)
    throw error
  } finally {
    reader.releaseLock()
  }
}

function normalizePayload(payload: ChatStreamPayload): ChatStreamPayload {
  const prompt = payload.prompt.trim()
  if (!prompt) {
    throw new Error('Prompt cannot be empty')
  }
  if (prompt.length > MAX_PROMPT_CHARS) {
    throw new Error(`Prompt is too long. Maximum ${MAX_PROMPT_CHARS} characters are allowed.`)
  }

  return {
    prompt,
    conversationId: payload.conversationId,
    messages: (payload.messages ?? [])
      .filter((message) => ALLOWED_ROLES.has(message.role) && message.content.trim())
      .slice(-MAX_CONTEXT_MESSAGES)
      .map((message) => ({
        role: message.role,
        content: message.content.slice(0, MAX_PROMPT_CHARS),
      })),
  }
}

/**
 * 从缓冲区解析 SSE 帧（以空行分隔），提取 data 行内容。
 * 返回未消费完的剩余缓冲区。
 */
function consumeSseBuffer(
  buffer: string,
  onChunk: (text: string) => void,
): string {
  const events = buffer.split('\n\n')
  const remainder = events.pop() ?? ''

  for (const rawEvent of events) {
    const data = parseSseDataLines(rawEvent)
    if (data) onChunk(data)
  }

  return remainder
}

/** 合并一个 SSE event 内多行 data: 字段（规范允许换行拼接） */
function parseSseDataLines(rawEvent: string): string | null {
  const lines = rawEvent.split(/\r?\n/)
  const dataParts: string[] = []

  for (const line of lines) {
    if (line.startsWith('data:')) {
      dataParts.push(line.slice(5).trimStart())
    }
  }

  if (dataParts.length === 0) return null
  const joined = dataParts.join('\n')
  if (joined === '[DONE]') return null
  return joined
}
