const API_BASE = import.meta.env.VITE_API_BASE_URL ?? ''
const MAX_PROMPT_CHARS = 8000
const MAX_CONTEXT_MESSAGES = 12
const ALLOWED_ROLES = new Set(['system', 'user', 'assistant'])

export interface ChatStreamPayload {
  prompt: string
  conversationId?: string
  messages?: Array<{
    role: 'system' | 'user' | 'assistant'
    content: string
  }>
}

export interface StreamChatHandlers {
  onChunk: (text: string) => void
  onDone?: () => void
  onError?: (error: Error) => void
}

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
    const error = new Error(`Chat request failed: ${response.status} ${response.statusText}`)
    onError?.(error)
    throw error
  }

  const reader = response.body?.getReader()
  if (!reader) {
    const error = new Error('This browser does not support ReadableStream responses.')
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

    if (buffer.trim()) {
      consumeSseBuffer(`${buffer}\n\n`, onChunk)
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

export function normalizePayload(payload: ChatStreamPayload): ChatStreamPayload {
  const prompt = payload.prompt.trim()
  if (!prompt) {
    throw new Error('Prompt cannot be empty.')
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

function consumeSseBuffer(buffer: string, onChunk: (text: string) => void): string {
  const events = buffer.split('\n\n')
  const remainder = events.pop() ?? ''

  for (const rawEvent of events) {
    const data = parseSseDataLines(rawEvent)
    if (data) onChunk(data)
  }

  return remainder
}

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
