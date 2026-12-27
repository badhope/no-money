<template>
  <div class="pib" aria-hidden="true">
    <canvas ref="canvasRef" class="pib-canvas"></canvas>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'

/**
 * 第一课动态纸墨背景：缓慢流动的墨晕 + 纸纤维浮尘，指针靠近会轻轻拨动浮尘。
 * 纯 Canvas 2D，不依赖 WebGL；系统开启「减少动态效果」时只画一帧静态。
 */
interface Fiber {
  x: number
  y: number
  vx: number
  vy: number
  len: number
  angle: number
  spin: number
  size: number
  alpha: number
  tone: 'gold' | 'ink' | 'seal'
}

const canvasRef = ref<HTMLCanvasElement | null>(null)
let raf = 0
let disposed = false
let ctx: CanvasRenderingContext2D | null = null
let w = 0
let h = 0
let dpr = 1
let fibers: Fiber[] = []
let pointerX = -9999
let pointerY = -9999
let pointerActive = false
let lastTime = 0
let time = 0
let reduced = false

const BLOBS = [
  { x: 0.14, y: 0.22, r: 0.46, color: '201, 162, 94', alpha: 0.18, sx: 0.00007, sy: 0.00005, px: 0.05, py: 0.035 },
  { x: 0.86, y: 0.34, r: 0.5, color: '178, 63, 42', alpha: 0.1, sx: 0.00006, sy: 0.00008, px: 0.06, py: 0.04 },
  { x: 0.52, y: 0.86, r: 0.56, color: '47, 111, 122', alpha: 0.12, sx: 0.00005, sy: 0.00006, px: 0.07, py: 0.05 },
  { x: 0.78, y: 0.74, r: 0.38, color: '201, 162, 94', alpha: 0.12, sx: 0.00009, sy: 0.00004, px: 0.04, py: 0.06 },
]

function rand(min: number, max: number): number {
  return min + Math.random() * (max - min)
}

function buildFibers() {
  const count = w < 720 ? 18 : 46
  fibers = Array.from({ length: count }, () => {
    const r = Math.random()
    return {
      x: rand(0, w),
      y: rand(0, h),
      vx: rand(-4, 4),
      vy: rand(-6, -1.5),
      len: rand(7, 24),
      angle: rand(0, Math.PI),
      spin: rand(-0.12, 0.12),
      size: rand(0.8, 2.0),
      alpha: rand(0.12, 0.34),
      tone: r < 0.5 ? 'gold' : r < 0.82 ? 'ink' : 'seal',
    }
  })
}

function resize() {
  const canvas = canvasRef.value
  if (!canvas) return
  w = window.innerWidth
  h = window.innerHeight
  dpr = Math.min(window.devicePixelRatio || 1, 1.5)
  canvas.width = Math.max(1, Math.round(w * dpr))
  canvas.height = Math.max(1, Math.round(h * dpr))
  canvas.style.width = `${w}px`
  canvas.style.height = `${h}px`
  ctx = canvas.getContext('2d')
  if (ctx) ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  buildFibers()
  draw(0)
}

function draw(dt: number) {
  if (!ctx) return
  const ctx2 = ctx
  ctx2.clearRect(0, 0, w, h)
  const t = time
  // 墨晕：像宣纸上的水色，缓慢漂移
  for (const b of BLOBS) {
    const cx = (b.x + Math.sin(t * b.sx * 1000 + b.px * 10) * b.px) * w
    const cy = (b.y + Math.cos(t * b.sy * 1000 + b.py * 10) * b.py) * h
    const rr = b.r * Math.min(w, h) * 1.15
    const grad = ctx2.createRadialGradient(cx, cy, rr * 0.05, cx, cy, rr)
    grad.addColorStop(0, `rgba(${b.color}, ${b.alpha})`)
    grad.addColorStop(0.55, `rgba(${b.color}, ${b.alpha * 0.45})`)
    grad.addColorStop(1, `rgba(${b.color}, 0)`)
    ctx2.fillStyle = grad
    ctx2.beginPath()
    ctx2.arc(cx, cy, rr, 0, Math.PI * 2)
    ctx2.fill()
  }

  // 纸纤维浮尘：向上飘，鼠标或手指靠近时被轻轻推开（真实的速度衰减）
  for (const f of fibers) {
    if (dt > 0) {
      if (pointerActive) {
        const dx = f.x - pointerX
        const dy = f.y - pointerY
        const dist = Math.hypot(dx, dy)
        if (dist < 130 && dist > 0.01) {
          const force = (1 - dist / 130) * 32
          f.vx += (dx / dist) * force * dt
          f.vy += (dy / dist) * force * dt
        }
      }
      f.vx += Math.sin(t * 0.5 + f.angle) * 1.8 * dt
      f.vy += (-2.2 - f.vy) * 0.18 * dt
      f.vx *= 0.985
      f.x += f.vx * dt
      f.y += f.vy * dt
      f.angle += f.spin * dt
      if (f.y < -30) { f.y = h + 20; f.x = rand(0, w); f.vx = 0 }
      if (f.x < -30) f.x = w + 20
      if (f.x > w + 30) f.x = -20
    }
    const color = f.tone === 'gold' ? '176, 128, 46' : f.tone === 'ink' ? '47, 111, 122' : '158, 47, 36'
    ctx2.strokeStyle = `rgba(${color}, ${f.alpha})`
    ctx2.lineWidth = f.size * 0.65
    ctx2.lineCap = 'round'
    ctx2.beginPath()
    ctx2.moveTo(f.x, f.y)
    ctx2.lineTo(f.x + Math.cos(f.angle) * f.len, f.y + Math.sin(f.angle) * f.len)
    ctx2.stroke()
  }
}

function frame(now: number) {
  raf = 0
  if (disposed) return
  const dt = Math.min(0.05, Math.max(0, (now - lastTime) / 1000))
  lastTime = now
  time += dt
  draw(dt)
  schedule()
}

function schedule() {
  if (disposed || reduced || document.hidden) return
  if (raf === 0) raf = requestAnimationFrame(frame)
}

function onPointerMove(e: PointerEvent) {
  pointerX = e.clientX
  pointerY = e.clientY
  pointerActive = true
}

function onPointerLeave() {
  pointerActive = false
}

function onVisibility() {
  if (!document.hidden) {
    lastTime = performance.now()
    schedule()
  } else if (raf) {
    cancelAnimationFrame(raf)
    raf = 0
  }
}

let ro: ResizeObserver | null = null

onMounted(() => {
  reduced = typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
  resize()
  ro = new ResizeObserver(() => resize())
  ro.observe(document.documentElement)
  window.addEventListener('pointermove', onPointerMove, { passive: true })
  window.addEventListener('pointerleave', onPointerLeave)
  document.addEventListener('visibilitychange', onVisibility)
  lastTime = performance.now()
  schedule()
})

onBeforeUnmount(() => {
  disposed = true
  if (raf) cancelAnimationFrame(raf)
  ro?.disconnect()
  window.removeEventListener('pointermove', onPointerMove)
  window.removeEventListener('pointerleave', onPointerLeave)
  document.removeEventListener('visibilitychange', onVisibility)
})
</script>

<style scoped>
.pib {
  position: fixed; inset: 0; z-index: 0; pointer-events: none; overflow: hidden;
  contain: strict;
}
.pib-canvas { display: block; width: 100%; height: 100%; }
</style>
