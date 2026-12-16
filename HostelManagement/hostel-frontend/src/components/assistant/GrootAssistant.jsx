import { Suspense, useEffect, useMemo, useRef, useState } from 'react'
import { Canvas, useFrame } from '@react-three/fiber'
import { OrbitControls, useGLTF } from '@react-three/drei'
import { Bot, Send, X } from 'lucide-react'
import { assistantService } from '../../services/assistantService'

const initialMessages = [
  {
    role: 'assistant',
    content: 'Hi! I can help with general HostelHub questions. What would you like to know?',
  },
]

function GrootModel({ scale = 12, position = [0, -6, 0] }) {
  const { scene } = useGLTF('/groot-assistant.glb')
  const cloned = useMemo(() => scene.clone(), [scene])
  const eyeMeshesRef = useRef([])
  const blinkStateRef = useRef({
    timer: 0,
    nextBlinkTime: 3,
    blinkProgress: 0,
    isBlinking: false,
  })

  useEffect(() => {
    const eyes = []
    cloned.traverse((child) => {
      if (
        child.isMesh &&
        (child.name.toLowerCase().includes('eye') ||
          child.name.toLowerCase().includes('pupil'))
      ) {
        child.userData.originalScale = child.scale.clone()
        eyes.push(child)
      }
    })
    eyeMeshesRef.current = eyes
  }, [cloned])

  useFrame((_, delta) => {
    const blinkState = blinkStateRef.current
    blinkState.timer += delta

    if (!blinkState.isBlinking && blinkState.timer >= blinkState.nextBlinkTime) {
      blinkState.isBlinking = true
      blinkState.timer = 0
      blinkState.nextBlinkTime = Math.random() * 3 + 2
    }

    if (!blinkState.isBlinking) return

    blinkState.blinkProgress += delta * 10
    if (blinkState.blinkProgress >= 1) {
      blinkState.isBlinking = false
      blinkState.blinkProgress = 0
    }

    const progress = blinkState.blinkProgress
    const eyeScaleY =
      progress < 0.2
        ? 1 - (progress / 0.2) * 0.95
        : progress < 0.6
          ? 0.05
          : 0.05 + ((progress - 0.6) / 0.4) * 0.95

    eyeMeshesRef.current.forEach((eye) => {
      const originalScale = eye.userData.originalScale
      if (originalScale) eye.scale.y = originalScale.y * eyeScaleY
    })
  })

  return <primitive object={cloned} scale={scale} position={position} rotation={[-0.1, -Math.PI / 2, 0]} />
}

useGLTF.preload('/groot-assistant.glb')

export default function GrootAssistant() {
  const [isOpen, setIsOpen] = useState(false)
  const [messages, setMessages] = useState(initialMessages)
  const [draft, setDraft] = useState('')
  const [isSending, setIsSending] = useState(false)
  const [error, setError] = useState('')
  const messagesRef = useRef(null)
  const launcherPointerRef = useRef(null)

  useEffect(() => {
    if (isOpen && messagesRef.current) {
      messagesRef.current.scrollTop = messagesRef.current.scrollHeight
    }
  }, [isOpen, messages, isSending])

  const sendMessage = async (event) => {
    event.preventDefault()
    const message = draft.trim()
    if (!message || isSending) return

    const history = messages
      .filter((entry) => entry.role === 'user' || entry.role === 'assistant')
      .slice(-8)
      .map(({ role, content }) => ({ role, content }))

    setMessages((current) => [...current, { role: 'user', content: message }])
    setDraft('')
    setError('')
    setIsSending(true)

    try {
      const response = await assistantService.chat(message, history)
      setMessages((current) => [...current, { role: 'assistant', content: response.reply }])
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setIsSending(false)
    }
  }

  const handleLauncherPointerDown = (event) => {
    launcherPointerRef.current = { x: event.clientX, y: event.clientY }
  }

  const toggleAssistantFromModel = (event) => {
    const pointerStart = launcherPointerRef.current
    launcherPointerRef.current = null
    if (
      pointerStart &&
      Math.hypot(event.clientX - pointerStart.x, event.clientY - pointerStart.y) > 6
    ) {
      event.preventDefault()
      return
    }

    setIsOpen((open) => !open)
  }

  return (
    <>
      {isOpen && (
        <section
          aria-label="HostelHub AI assistant"
          className="fixed bottom-4 right-4 z-[60] flex h-[min(32rem,70vh)] w-[min(23rem,calc(100vw-2rem))] flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-2xl"
        >
          <header className="flex items-center justify-between bg-navy-950 px-4 py-3 text-white">
            <div className="flex items-center gap-3">
              <span className="flex h-9 w-9 items-center justify-center rounded-full bg-brand-600 text-navy-950">
                <Bot size={20} aria-hidden="true" />
              </span>
              <div>
                <h2 className="text-sm font-semibold">Groot · HostelHub AI</h2>
                <p className="text-xs text-slate-300">Here to help</p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setIsOpen(false)}
              className="rounded-lg p-2 text-slate-200 hover:bg-white/10"
              aria-label="Close assistant"
            >
              <X size={18} aria-hidden="true" />
            </button>
          </header>

          <div
            ref={messagesRef}
            className="min-h-0 flex-1 space-y-3 overflow-y-auto p-4"
            aria-live="polite"
          >
            {messages.map((entry, index) => (
              <div
                key={`${entry.role}-${index}`}
                className={`max-w-[85%] rounded-2xl px-3 py-2 text-sm ${
                  entry.role === 'user'
                    ? 'ml-auto bg-brand-600 text-navy-950'
                    : 'bg-slate-100 text-slate-800'
                }`}
              >
                {entry.content}
              </div>
            ))}
            {isSending && (
              <p className="text-sm text-slate-500" role="status">Groot is thinking…</p>
            )}
          </div>

          {error && (
            <p className="px-4 pb-2 text-sm text-red-700" role="alert">{error}</p>
          )}

          <form onSubmit={sendMessage} className="flex items-center gap-2 border-t border-slate-200 p-3">
            <label className="sr-only" htmlFor="groot-assistant-message">Message Groot</label>
            <input
              id="groot-assistant-message"
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
              maxLength={2000}
              placeholder="Ask a question…"
              className="min-w-0 flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-brand-600 focus:outline-none focus:ring-2 focus:ring-brand-600/20"
            />
            <button
              type="submit"
              disabled={isSending || !draft.trim()}
              className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-600 text-navy-950 disabled:cursor-not-allowed disabled:opacity-50"
              aria-label="Send message"
            >
              <Send size={17} aria-hidden="true" />
            </button>
          </form>
        </section>
      )}

      {!isOpen && <button
        type="button"
        onPointerDown={handleLauncherPointerDown}
        onPointerCancel={() => {
          launcherPointerRef.current = null
        }}
        onClick={toggleAssistantFromModel}
        className="fixed -right-3 bottom-4 z-[60] h-[min(18.75rem,100vw)] w-[min(18.75rem,100vw)] overflow-hidden rounded-full bg-transparent focus:outline-none focus-visible:ring-4 focus-visible:ring-brand-600/40"
        aria-label={isOpen ? 'Close Groot assistant' : 'Touch Groot to chat with the AI'}
        aria-expanded={isOpen}
      >
        <Canvas
          camera={{ position: [0, 2, 10], fov: 45 }}
          dpr={[1, 2]}
          gl={{ alpha: true, antialias: true, powerPreference: 'high-performance' }}
          onCreated={({ gl }) => gl.setClearColor(0x000000, 0)}
        >
          <ambientLight intensity={2} />
          <hemisphereLight args={['#fff5df', '#513b2b', 1.5]} />
          <directionalLight position={[4, 8, 7]} intensity={2.5} />
          <directionalLight position={[-5, 4, 5]} intensity={1.8} />
          <directionalLight position={[0, 5, -5]} intensity={1.2} />
          <Suspense fallback={null}>
            <GrootModel scale={5.04} position={[0, -2.8, 0]} />
          </Suspense>
          <OrbitControls
            enableZoom={false}
            enablePan={false}
            minPolarAngle={Math.PI / 3}
            maxPolarAngle={Math.PI / 2}
          />
        </Canvas>
      </button>}
    </>
  )
}
