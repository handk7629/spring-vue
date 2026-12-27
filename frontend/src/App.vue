<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'

const hello = ref(null)
const todos = ref([])
const newTitle = ref('')
const loading = ref(true)
const adding = ref(false)
const pendingIds = ref(new Set())
const error = ref('')
const apiOnline = ref(false)

const completedCount = computed(() => todos.value.filter((todo) => todo.completed).length)
const remainingCount = computed(() => todos.value.length - completedCount.value)
const progress = computed(() => {
  if (todos.value.length === 0) return 0
  return Math.round((completedCount.value / todos.value.length) * 100)
})

const timerPresets = [
  { label: '집중 25분', seconds: 25 * 60 },
  { label: '휴식 5분', seconds: 5 * 60 },
]
const timerTotal = ref(timerPresets[0].seconds)
const timerRemaining = ref(timerPresets[0].seconds)
const timerRunning = ref(false)
let timerHandle = null
let timerEndsAt = 0

const timerProgress = computed(() => {
  if (timerTotal.value === 0) return 0
  return Math.round(((timerTotal.value - timerRemaining.value) / timerTotal.value) * 100)
})
const timerDisplay = computed(() => {
  const minutes = String(Math.floor(timerRemaining.value / 60)).padStart(2, '0')
  const seconds = String(timerRemaining.value % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
})
const timerDone = computed(() => timerRemaining.value === 0)

function stopTicker() {
  if (timerHandle) {
    clearInterval(timerHandle)
    timerHandle = null
  }
}

function tickTimer() {
  const remainingMs = timerEndsAt - Date.now()
  if (remainingMs <= 0) {
    timerRemaining.value = 0
    timerRunning.value = false
    stopTicker()
    return
  }
  timerRemaining.value = Math.ceil(remainingMs / 1000)
}

function toggleTimer() {
  if (timerRunning.value) {
    timerRemaining.value = Math.max(0, Math.ceil((timerEndsAt - Date.now()) / 1000))
    timerRunning.value = false
    stopTicker()
    return
  }
  if (timerRemaining.value === 0) {
    timerRemaining.value = timerTotal.value
  }
  timerEndsAt = Date.now() + timerRemaining.value * 1000
  timerRunning.value = true
  stopTicker()
  timerHandle = setInterval(tickTimer, 250)
}

function resetTimer() {
  stopTicker()
  timerRunning.value = false
  timerRemaining.value = timerTotal.value
}

function selectPreset(seconds) {
  stopTicker()
  timerRunning.value = false
  timerTotal.value = seconds
  timerRemaining.value = seconds
}

async function request(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
  })

  if (!response.ok) {
    let message = `요청에 실패했습니다. (${response.status})`
    try {
      const body = await response.json()
      if (body?.message) message = body.message
    } catch {
      // 응답 본문이 JSON이 아니면 기본 메시지를 사용합니다.
    }
    throw new Error(message)
  }

  if (response.status === 204) return null
  return response.json()
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [helloData, todoData] = await Promise.all([
      request('/api/hello'),
      request('/api/todos'),
    ])
    hello.value = helloData
    todos.value = todoData
    apiOnline.value = true
  } catch (err) {
    apiOnline.value = false
    error.value = err.message || '서버에 연결할 수 없습니다.'
  } finally {
    loading.value = false
  }
}

async function addTodo() {
  const title = newTitle.value.trim()
  if (!title) {
    error.value = '할 일 내용을 입력해 주세요.'
    return
  }

  adding.value = true
  error.value = ''
  try {
    const created = await request('/api/todos', {
      method: 'POST',
      body: JSON.stringify({ title }),
    })
    todos.value = [...todos.value, created]
    newTitle.value = ''
    apiOnline.value = true
  } catch (err) {
    error.value = err.message
  } finally {
    adding.value = false
  }
}

function isPending(id) {
  return pendingIds.value.has(id)
}

function setPending(id, pending) {
  const next = new Set(pendingIds.value)
  if (pending) next.add(id)
  else next.delete(id)
  pendingIds.value = next
}

async function toggleTodo(todo) {
  if (isPending(todo.id)) return
  setPending(todo.id, true)
  error.value = ''
  try {
    const updated = await request(`/api/todos/${todo.id}`, {
      method: 'PATCH',
      body: JSON.stringify({ completed: !todo.completed }),
    })
    todos.value = todos.value.map((item) => (item.id === updated.id ? updated : item))
  } catch (err) {
    error.value = err.message
  } finally {
    setPending(todo.id, false)
  }
}

async function removeTodo(todo) {
  if (isPending(todo.id)) return
  setPending(todo.id, true)
  error.value = ''
  try {
    await request(`/api/todos/${todo.id}`, { method: 'DELETE' })
    todos.value = todos.value.filter((item) => item.id !== todo.id)
  } catch (err) {
    error.value = err.message
  } finally {
    setPending(todo.id, false)
  }
}

onMounted(load)
onUnmounted(stopTicker)
</script>

<template>
  <div class="page">
    <main class="shell">
      <header class="hero">
        <span class="badge">
          <span class="status-dot" :class="{ online: apiOnline }"></span>
          Spring Boot + Vue 3
        </span>
        <h1>
          <span class="title-spring">Spring</span><span class="title-x">×</span><span class="title-vue">Vue</span>
        </h1>
        <p class="subtitle">
          Spring Boot API와 Vue 3가 한 페이지에서 만났습니다.<br />
          할 일을 추가하고, 완료하고, 지워 보세요. 옆 타이머로 집중 시간도 재보세요.
        </p>
      </header>

      <section class="api-strip" aria-live="polite">
        <span class="status-dot" :class="{ online: apiOnline }"></span>
        <p v-if="hello">{{ hello.message }}</p>
        <p v-else-if="loading">서버와 연결하는 중…</p>
        <p v-else>서버에 연결할 수 없습니다.</p>
        <span v-if="hello" class="server-time">SERVER TIME · {{ hello.serverTime }}</span>
      </section>

      <div class="workspace">
      <section class="card">
        <div class="card-head">
          <h2>오늘의 할 일</h2>
          <span class="progress-pill">{{ completedCount }} / {{ todos.length }} 완료</span>
        </div>

        <div class="progress-track" role="progressbar" :aria-valuenow="progress" aria-valuemin="0" aria-valuemax="100" aria-label="할 일 완료율">
          <div class="progress-fill" :style="{ width: `${progress}%` }"></div>
        </div>

        <form class="add-form" @submit.prevent="addTodo">
          <input
            v-model="newTitle"
            type="text"
            maxlength="100"
            placeholder="새로운 할 일을 입력하세요"
            aria-label="새로운 할 일"
            :disabled="adding"
          />
          <button class="add-btn" type="submit" :disabled="adding">
            <svg width="15" height="15" viewBox="0 0 16 16" fill="none" aria-hidden="true">
              <path d="M8 3v10M3 8h10" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
            </svg>
            {{ adding ? '추가 중…' : '추가' }}
          </button>
        </form>

        <p v-if="error" class="error-box" role="alert">{{ error }}</p>

        <div v-if="loading" class="skeleton-list" aria-label="불러오는 중">
          <div class="skeleton"></div>
          <div class="skeleton"></div>
          <div class="skeleton"></div>
        </div>

        <div v-else-if="todos.length === 0" class="empty">
          아직 할 일이 없어요.<br />
          위에서 첫 번째 할 일을 추가해 보세요.
        </div>

        <TransitionGroup v-else name="list" tag="ul" class="todo-list">
          <li
            v-for="todo in todos"
            :key="todo.id"
            class="todo-item"
            :class="{ completed: todo.completed, 'is-busy': isPending(todo.id) }"
          >
            <button
              class="check"
              :class="{ checked: todo.completed }"
              type="button"
              :aria-pressed="todo.completed"
              :aria-label="`${todo.title} 완료 상태 변경`"
              :disabled="isPending(todo.id)"
              @click="toggleTodo(todo)"
            >
              <svg width="13" height="13" viewBox="0 0 14 14" fill="none" aria-hidden="true">
                <path d="M2.5 7.5 5.5 10.5 11.5 4" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
            </button>
            <span class="todo-title">{{ todo.title }}</span>
            <button
              class="remove-btn"
              type="button"
              :aria-label="`${todo.title} 삭제`"
              :disabled="isPending(todo.id)"
              @click="removeTodo(todo)"
            >
              <svg width="15" height="15" viewBox="0 0 16 16" fill="none" aria-hidden="true">
                <path d="M3 4.5h10M6.5 4.5V3h3v1.5M4.5 4.5l.6 8h5.8l.6-8M6.7 7v3.2M9.3 7v3.2" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
            </button>
          </li>
        </TransitionGroup>

        <div class="card-foot">
          <span>남은 할 일 {{ remainingCount }}개</span>
          <button class="refresh-btn" type="button" :disabled="loading" @click="load">
            <svg width="13" height="13" viewBox="0 0 16 16" fill="none" aria-hidden="true">
              <path d="M13.2 8a5.2 5.2 0 1 1-1.6-3.75M13.2 2.8v2.6h-2.6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
            새로고침
          </button>
        </div>
      </section>

      <aside class="card timer-card" aria-label="타이머">
        <div class="timer-head">
          <h2>타이머</h2>
          <span class="timer-state" :class="{ running: timerRunning, done: timerDone }">
            {{ timerDone ? '완료' : timerRunning ? '진행 중' : '대기' }}
          </span>
        </div>

        <div class="timer-presets" role="group" aria-label="타이머 프리셋">
          <button
            v-for="preset in timerPresets"
            :key="preset.seconds"
            type="button"
            class="preset-btn"
            :class="{ active: timerTotal === preset.seconds }"
            :aria-pressed="timerTotal === preset.seconds"
            @click="selectPreset(preset.seconds)"
          >
            {{ preset.label }}
          </button>
        </div>

        <div class="timer-face" :class="{ running: timerRunning, done: timerDone }">
          <span class="timer-time" role="timer" :aria-label="`남은 시간 ${timerDisplay}`">{{ timerDisplay }}</span>
          <span class="timer-caption">
            {{ timerDone ? '시간이 다 됐어요!' : timerRunning ? '집중하는 중…' : '시작을 눌러 주세요' }}
          </span>
        </div>

        <div
          class="progress-track timer-track"
          role="progressbar"
          :aria-valuenow="timerProgress"
          aria-valuemin="0"
          aria-valuemax="100"
          aria-label="타이머 진행률"
        >
          <div class="progress-fill timer-fill" :style="{ width: `${timerProgress}%` }"></div>
        </div>

        <div class="timer-actions">
          <button class="add-btn timer-toggle" type="button" @click="toggleTimer">
            {{ timerRunning ? '일시정지' : timerDone ? '다시 시작' : '시작' }}
          </button>
          <button
            class="timer-reset"
            type="button"
            :disabled="!timerRunning && timerRemaining === timerTotal"
            @click="resetTimer"
          >
            초기화
          </button>
        </div>
      </aside>
      </div>

      <footer class="stack" aria-label="기술 스택">
        <span class="chip">Spring Boot 3.5</span>
        <span class="chip">Vue 3</span>
        <span class="chip">Vite</span>
        <span class="chip">localhost:8080</span>
      </footer>
    </main>
  </div>
</template>
