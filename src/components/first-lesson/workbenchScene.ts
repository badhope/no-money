import * as THREE from 'three'
import { RoundedBoxGeometry } from 'three/examples/jsm/geometries/RoundedBoxGeometry.js'
import { RoomEnvironment } from 'three/examples/jsm/environments/RoomEnvironment.js'

export type WorkbenchPropKey = 'card' | 'contract' | 'payslip' | 'folder' | 'handbook'

export interface WorkbenchItem {
  key: WorkbenchPropKey
  tag: string
  title: string
  understood: boolean
}

export interface WorkbenchState {
  items: WorkbenchItem[]
  activeKey: WorkbenchPropKey | null
  done: number
  total: number
}

export interface WorkbenchCallbacks {
  onSelect: (key: WorkbenchPropKey) => void
  onStamp: (key: WorkbenchPropKey) => void
  onDragChange?: (key: WorkbenchPropKey | 'seal' | null) => void
  onImpact?: (key: WorkbenchPropKey) => void
}

export interface WorkbenchOptions {
  texturesBase: string
  state: WorkbenchState
  callbacks: WorkbenchCallbacks
  compact?: boolean
  reducedMotion?: boolean
}

export interface WorkbenchController {
  update: (state: WorkbenchState) => void
  playStamp: (key: WorkbenchPropKey) => void
  setActive: (active: boolean) => void
  resize: () => void
  dispose: () => void
}

interface PropRuntime {
  key: WorkbenchPropKey
  group: THREE.Group
  pick: THREE.Mesh
  home: THREE.Vector3
  homeRotY: number
  topY: number
  restoreY: number
  labelCanvas: HTMLCanvasElement
  labelTexture: THREE.CanvasTexture | null
  labelMaterial: THREE.MeshStandardMaterial
  stamp: THREE.Mesh
  stampMaterial: THREE.MeshBasicMaterial
  stampScale: number
  stampVel: number
  stampVisible: boolean
  understood: boolean
  stampOffset: THREE.Vector2
  width: number
  depth: number
  labelSig: string
  vel: THREE.Vector3
  angVel: THREE.Vector2
  dragTarget: THREE.Vector3 | null
  hovered: boolean
  dragging: boolean
  dragMoved: boolean
}

interface SealAnim {
  kind: 'stamp' | 'return'
  key?: WorkbenchPropKey
  start: THREE.Vector3
  target: THREE.Vector3
  t: number
  hitFired: boolean
  lift: number
  startedAt: number
  duration: number
}

const FONT_STACK = '"Noto Serif CJK SC", "Noto Serif SC", "Songti SC", "SimSun", "STSong", serif'
const INITIAL_STATE: WorkbenchState = { items: [], activeKey: null, done: 0, total: 0 }

/** 软件光栅化（SwiftShader / llvmpipe 等）不跑常驻动画，只在交互时按需出帧，避免拖慢整页。 */
function detectSoftwareRenderer(): boolean {
  try {
    const probe = document.createElement('canvas').getContext('webgl2')
    if (!probe) return true
    const ext = probe.getExtension('WEBGL_debug_renderer_info')
    const name = ext ? String(probe.getParameter(ext.UNMASKED_RENDERER_WEBGL)) : String(probe.getParameter(probe.RENDERER))
    return /swiftshader|llvmpipe|softpipe|software|basic render/i.test(name)
  } catch {
    return false
  }
}

function easeInOut(t: number): number {
  const x = Math.min(1, Math.max(0, t))
  return x * x * (3 - 2 * x)
}

function makeCanvas(w: number, h: number): HTMLCanvasElement {
  const c = document.createElement('canvas')
  c.width = w
  c.height = h
  return c
}

function roundRect(ctx: CanvasRenderingContext2D, x: number, y: number, w: number, h: number, r: number) {
  const rr = Math.min(r, w / 2, h / 2)
  ctx.beginPath()
  ctx.moveTo(x + rr, y)
  ctx.lineTo(x + w - rr, y)
  ctx.quadraticCurveTo(x + w, y, x + w, y + rr)
  ctx.lineTo(x + w, y + h - rr)
  ctx.quadraticCurveTo(x + w, y + h, x + w - rr, y + h)
  ctx.lineTo(x + rr, y + h)
  ctx.quadraticCurveTo(x, y + h, x, y + h - rr)
  ctx.lineTo(x, y + rr)
  ctx.quadraticCurveTo(x, y, x + rr, y)
  ctx.closePath()
}

function wrapText(ctx: CanvasRenderingContext2D, text: string, maxWidth: number, maxLines: number): string[] {
  const lines: string[] = []
  let line = ''
  for (const ch of Array.from(text)) {
    const next = line + ch
    if (ctx.measureText(next).width > maxWidth && line) {
      lines.push(line)
      line = ch
      if (lines.length === maxLines) break
    } else {
      line = next
    }
  }
  if (lines.length < maxLines && line) lines.push(line)
  else if (lines.length === maxLines && line) {
    // 超出行数：最后一行收尾加省略号
    let last = lines[maxLines - 1]
    while (ctx.measureText(last + '…').width > maxWidth && last.length > 1) last = last.slice(0, -1)
    lines[maxLines - 1] = last + '…'
  }
  return lines
}

function drawTitle(ctx: CanvasRenderingContext2D, title: string, x: number, y: number, maxWidth: number, size: number, maxLines: number, color = '#2a241d', align: CanvasTextAlign = 'left'): number {
  ctx.font = `700 ${size}px ${FONT_STACK}`
  ctx.textAlign = align
  ctx.textBaseline = 'top'
  ctx.fillStyle = color
  const lines = wrapText(ctx, title, maxWidth, maxLines)
  const lh = Math.round(size * 1.28)
  lines.forEach((line, i) => ctx.fillText(line, x, y + i * lh))
  return y + lines.length * lh
}

function drawTag(ctx: CanvasRenderingContext2D, tag: string, x: number, y: number, size = 30, align: 'left' | 'center' | 'right' = 'left') {
  ctx.font = `700 ${size}px ${FONT_STACK}`
  ctx.textBaseline = 'middle'
  const w = ctx.measureText(tag).width + size * 1.0
  const h = size * 1.55
  const left = align === 'center' ? x - w / 2 : align === 'right' ? x - w : x
  ctx.fillStyle = '#9e2f24'
  roundRect(ctx, left, y, w, h, h / 2)
  ctx.fill()
  ctx.fillStyle = '#f8f1e3'
  ctx.textAlign = 'center'
  ctx.fillText(tag, left + w / 2, y + h / 2 + 1)
  return w
}

function drawWrappedInkTitle(ctx: CanvasRenderingContext2D, title: string, cx: number, y: number, maxWidth: number, size: number, maxLines: number, color: string, align: CanvasTextAlign = 'left'): number {
  return drawTitle(ctx, title, cx, y, maxWidth, size, maxLines, color, align)
}

function drawLabelFor(item: WorkbenchItem): HTMLCanvasElement {
  const key = item.key
  if (key === 'card') {
    const c = makeCanvas(1024, 640)
    const ctx = c.getContext('2d')!
    ctx.fillStyle = '#f3ebd9'
    ctx.fillRect(0, 0, 1024, 640)
    // 底纹：卡片防伪弧线
    ctx.strokeStyle = 'rgba(158,47,36,.10)'
    ctx.lineWidth = 3
    for (let i = 0; i < 9; i++) {
      ctx.beginPath()
      ctx.arc(880, 40, 160 + i * 34, 0.25, 2.2)
      ctx.stroke()
    }
    ctx.strokeStyle = 'rgba(42,36,29,.25)'
    ctx.lineWidth = 5
    roundRect(ctx, 26, 26, 972, 588, 34)
    ctx.stroke()
    ctx.fillStyle = '#9e2f24'
    ctx.fillRect(64, 70, 10, 118)
    drawTag(ctx, item.tag, 96, 76, 34)
    drawWrappedInkTitle(ctx, item.title, 96, 150, 830, 70, 2, '#2a241d')
    // 芯片与卡号占位
    ctx.fillStyle = '#d7b878'
    roundRect(ctx, 78, 430, 122, 92, 14)
    ctx.fill()
    ctx.strokeStyle = '#a6803f'
    ctx.lineWidth = 4
    roundRect(ctx, 78, 430, 122, 92, 14)
    ctx.stroke()
    ctx.beginPath(); ctx.moveTo(78, 476); ctx.lineTo(200, 476); ctx.moveTo(139, 430); ctx.lineTo(139, 522); ctx.stroke()
    ctx.fillStyle = 'rgba(42,36,29,.34)'
    for (let i = 0; i < 4; i++) ctx.fillRect(250 + i * 138, 466, 96, 18)
    ctx.fillStyle = 'rgba(42,36,29,.42)'
    ctx.font = `600 28px ${FONT_STACK}`
    ctx.textAlign = 'right'
    ctx.fillText('第一课 · 随身卡', 948, 574)
    return c
  }

  if (key === 'contract') {
    const c = makeCanvas(1024, 1280)
    const ctx = c.getContext('2d')!
    ctx.fillStyle = '#f6efdf'
    ctx.fillRect(0, 0, 1024, 1280)
    ctx.strokeStyle = 'rgba(158,47,36,.55)'
    ctx.lineWidth = 4
    ctx.strokeRect(42, 42, 940, 1196)
    drawTag(ctx, item.tag, 512, 86, 34, 'center')
    drawWrappedInkTitle(ctx, item.title, 512, 156, 820, 76, 2, '#262019', 'center')
    ctx.strokeStyle = 'rgba(42,36,29,.28)'
    ctx.lineWidth = 3
    ctx.beginPath(); ctx.moveTo(110, 388); ctx.lineTo(914, 388); ctx.stroke()
    ctx.strokeStyle = 'rgba(42,36,29,.22)'
    ctx.lineWidth = 5
    for (let i = 0; i < 7; i++) {
      ctx.beginPath()
      ctx.moveTo(120, 470 + i * 86)
      ctx.lineTo(i === 6 ? 600 : 900, 470 + i * 86)
      ctx.stroke()
    }
    ctx.strokeStyle = 'rgba(42,36,29,.35)'
    ctx.lineWidth = 3
    ctx.beginPath(); ctx.moveTo(120, 1090); ctx.lineTo(450, 1090); ctx.moveTo(620, 1090); ctx.lineTo(900, 1090); ctx.stroke()
    ctx.fillStyle = 'rgba(42,36,29,.45)'
    ctx.font = `600 26px ${FONT_STACK}`
    ctx.textAlign = 'left'
    ctx.fillText('签字前，逐条看一遍', 120, 1130)
    ctx.textAlign = 'right'
    ctx.fillText('第一课 · 合同纸', 900, 1130)
    return c
  }

  if (key === 'payslip') {
    const c = makeCanvas(512, 1280)
    const ctx = c.getContext('2d')!
    ctx.fillStyle = '#faf5e9'
    ctx.fillRect(0, 0, 512, 1280)
    drawTag(ctx, item.tag, 44, 52, 28)
    drawWrappedInkTitle(ctx, item.title, 44, 122, 424, 50, 3, '#262019')
    ctx.strokeStyle = 'rgba(42,36,29,.3)'
    ctx.lineWidth = 3
    ctx.beginPath(); ctx.moveTo(44, 360); ctx.lineTo(468, 360); ctx.stroke()
    ctx.fillStyle = 'rgba(42,36,29,.16)'
    for (let i = 0; i < 8; i++) {
      const y = 410 + i * 84
      if (i % 2 === 0) ctx.fillRect(44, y, 424, 42)
      ctx.fillStyle = 'rgba(42,36,29,.34)'
      ctx.fillRect(56, y + 18, 150 + (i % 3) * 36, 8)
      ctx.fillStyle = 'rgba(42,36,29,.26)'
      ctx.fillRect(340, y + 18, 104, 8)
      ctx.fillStyle = 'rgba(42,36,29,.16)'
    }
    ctx.fillStyle = '#315f50'
    roundRect(ctx, 44, 1118, 424, 74, 12)
    ctx.fill()
    ctx.fillStyle = '#f8f1e3'
    ctx.font = `700 30px ${FONT_STACK}`
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.fillText('应发 − 扣款 = 到手', 256, 1156)
    return c
  }

  if (key === 'folder') {
    const c = makeCanvas(1024, 640)
    const ctx = c.getContext('2d')!
    ctx.fillStyle = '#efe4ce'
    ctx.fillRect(0, 0, 1024, 640)
    ctx.strokeStyle = '#9e2f24'
    ctx.lineWidth = 10
    roundRect(ctx, 20, 20, 984, 600, 18)
    ctx.stroke()
    ctx.strokeStyle = 'rgba(158,47,36,.35)'
    ctx.lineWidth = 3
    roundRect(ctx, 44, 44, 936, 552, 10)
    ctx.stroke()
    drawTag(ctx, item.tag, 76, 70, 36)
    drawWrappedInkTitle(ctx, item.title, 76, 154, 860, 72, 2, '#2a241d')
    ctx.strokeStyle = 'rgba(42,36,29,.25)'
    ctx.lineWidth = 4
    ctx.beginPath(); ctx.moveTo(76, 388); ctx.lineTo(760, 388); ctx.stroke()
    ctx.fillStyle = 'rgba(42,36,29,.5)'
    ctx.font = `600 30px ${FONT_STACK}`
    ctx.textAlign = 'left'
    ctx.fillText('档案袋 · 别自己拆封', 78, 446)
    ctx.fillStyle = 'rgba(158,47,36,.75)'
    ctx.beginPath(); ctx.arc(884, 500, 74, 0, Math.PI * 2); ctx.strokeStyle = 'rgba(158,47,36,.7)'; ctx.lineWidth = 8; ctx.stroke()
    ctx.font = `700 48px ${FONT_STACK}`; ctx.textAlign = 'center'; ctx.textBaseline = 'middle'; ctx.fillStyle = 'rgba(158,47,36,.8)'; ctx.fillText('档', 884, 502)
    return c
  }

  // handbook cover
  const c = makeCanvas(768, 1024)
  const ctx = c.getContext('2d')!
  ctx.fillStyle = '#21453a'
  ctx.fillRect(0, 0, 768, 1024)
  ctx.strokeStyle = '#c9a25e'
  ctx.lineWidth = 7
  ctx.strokeRect(34, 34, 700, 956)
  ctx.lineWidth = 2
  ctx.strokeRect(52, 52, 664, 920)
  ctx.fillStyle = '#c9a25e'
  ctx.font = `600 28px ${FONT_STACK}`
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.fillText('第 一 课 · 办 事 手 册', 384, 128)
  ctx.strokeStyle = 'rgba(201,162,94,.7)'
  ctx.lineWidth = 3
  ctx.beginPath(); ctx.moveTo(178, 176); ctx.lineTo(590, 176); ctx.stroke()
  drawTag(ctx, item.tag, 384, 246, 34, 'center')
  drawWrappedInkTitle(ctx, item.title, 384, 338, 590, 68, 4, '#f3e7cf', 'center')
  ctx.fillStyle = 'rgba(201,162,94,.9)'
  ctx.beginPath(); ctx.arc(384, 870, 38, 0, Math.PI * 2); ctx.strokeStyle = '#c9a25e'; ctx.lineWidth = 4; ctx.stroke()
  ctx.font = `700 30px ${FONT_STACK}`
  ctx.fillText('没', 384, 872)
  return c
}

function drawStampTexture(): HTMLCanvasElement {
  const c = makeCanvas(512, 512)
  const ctx = c.getContext('2d')!
  const red = '#a62f25'
  ctx.clearRect(0, 0, 512, 512)
  ctx.strokeStyle = red
  ctx.lineWidth = 16
  ctx.beginPath(); ctx.arc(256, 256, 214, 0, Math.PI * 2); ctx.stroke()
  ctx.lineWidth = 5
  ctx.beginPath(); ctx.arc(256, 256, 186, 0, Math.PI * 2); ctx.stroke()
  ctx.fillStyle = red
  ctx.font = `700 158px ${FONT_STACK}`
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.fillText('已懂', 256, 262)
  ctx.font = `600 30px ${FONT_STACK}`
  ctx.fillText('第 一 课', 256, 76)
  ctx.fillText('看 明 白 了', 256, 448)
  return c
}

function drawPlaqueTexture(state: WorkbenchState): HTMLCanvasElement {
  const c = makeCanvas(1024, 256)
  const ctx = c.getContext('2d')!
  ctx.fillStyle = '#1f2c26'
  ctx.fillRect(0, 0, 1024, 256)
  ctx.strokeStyle = '#c9a25e'
  ctx.lineWidth = 6
  ctx.strokeRect(18, 18, 988, 220)
  ctx.fillStyle = '#f3e7cf'
  ctx.textBaseline = 'middle'
  ctx.font = `700 68px ${FONT_STACK}`
  ctx.textAlign = 'left'
  ctx.fillText('第一课 · 办事桌', 62, 92)
  ctx.fillStyle = '#e4c689'
  ctx.font = `700 58px ${FONT_STACK}`
  ctx.fillText(`已懂 ${state.items.filter((i) => i.understood).length}/${state.items.length}  ·  已办 ${state.done}/${state.total}`, 62, 180)
  ctx.fillStyle = '#a83a2c'
  roundRect(ctx, 836, 72, 128, 128, 18)
  ctx.fill()
  ctx.fillStyle = '#f8f1e3'
  ctx.font = `700 64px ${FONT_STACK}`
  ctx.textAlign = 'center'
  ctx.fillText('办', 900, 140)
  return c
}

/**
 * 创建第一课 3D 办事桌。调用方负责懒加载本模块；失败时显示 2D 回退插画。
 */
export async function createWorkbenchScene(
  container: HTMLElement,
  options: WorkbenchOptions,
): Promise<WorkbenchController> {
  const { callbacks, compact = false, reducedMotion = false } = options
  const software = detectSoftwareRenderer()
  const idleStatic = reducedMotion || software
  const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false, powerPreference: 'high-performance' })
  const highDpr = Math.min(window.devicePixelRatio || 1, compact ? 1.25 : 1.5)
  let currentPixelRatio = highDpr
  renderer.setPixelRatio(currentPixelRatio)
  renderer.setSize(container.clientWidth || 800, container.clientHeight || 420)
  renderer.outputColorSpace = THREE.SRGBColorSpace
  renderer.toneMapping = THREE.ACESFilmicToneMapping
  renderer.toneMappingExposure = 1.08
  renderer.shadowMap.enabled = true
  renderer.shadowMap.type = THREE.PCFShadowMap
  renderer.shadowMap.autoUpdate = false
  renderer.domElement.className = 'flw-canvas'
  container.appendChild(renderer.domElement)

  const applyPixelRatio = (ratio: number) => {
    if (Math.abs(ratio - currentPixelRatio) < 0.01) return
    currentPixelRatio = ratio
    renderer.setPixelRatio(ratio)
    renderer.setSize(container.clientWidth || 800, container.clientHeight || 420, false)
  }
  let highResTimer = 0
  let softwareLowRes = false

  const scene = new THREE.Scene()
  scene.background = new THREE.Color(0x1c1510)

  const camera = new THREE.PerspectiveCamera(30, 2, 0.1, 60)
  const lookAt = new THREE.Vector3(0, 0.05, 0.55)
  const baseOffset = new THREE.Vector3(0, 8.3, 7.6)
  const cameraBase = new THREE.Vector3()
  let cameraParallax = new THREE.Vector2()
  let parallaxTarget = new THREE.Vector2()
  let shake = 0

  const fitCamera = () => {
    const w = container.clientWidth || 800
    const h = container.clientHeight || 420
    const aspect = Math.max(0.55, w / h)
    camera.aspect = aspect
    const needed = 1.85
    const k = aspect >= needed ? 1 : Math.pow(needed / aspect, 0.85)
    cameraBase.copy(lookAt).addScaledVector(baseOffset, k)
    camera.position.copy(cameraBase)
    camera.lookAt(lookAt)
    camera.updateProjectionMatrix()
  }
  fitCamera()

  // ---------- 光照：暖色主光 + 环境反射 ----------
  const hemi = new THREE.HemisphereLight(0xfff3df, 0x3a2b20, 0.72)
  scene.add(hemi)
  const keyLight = new THREE.DirectionalLight(0xffe1b5, 2.35)
  keyLight.position.set(-4.8, 9.5, 5.8)
  keyLight.castShadow = true
  const shadowSize = compact ? 512 : 1024
  keyLight.shadow.mapSize.set(shadowSize, shadowSize)
  keyLight.shadow.camera.left = -7.5
  keyLight.shadow.camera.right = 7.5
  keyLight.shadow.camera.top = 6.5
  keyLight.shadow.camera.bottom = -6.5
  keyLight.shadow.camera.near = 1
  keyLight.shadow.camera.far = 26
  keyLight.shadow.bias = -0.0006
  keyLight.shadow.normalBias = 0.03
  scene.add(keyLight)
  const rimLight = new THREE.PointLight(0xffb46b, 28, 16, 2)
  rimLight.position.set(5.2, 3.8, -2.6)
  scene.add(rimLight)
  const fillLight = new THREE.PointLight(0xbfd8ff, 8, 14, 2)
  fillLight.position.set(-5, 2.6, 3.5)
  scene.add(fillLight)

  let pmrem: THREE.PMREMGenerator | null = null
  let envTexture: THREE.Texture | null = null
  try {
    pmrem = new THREE.PMREMGenerator(renderer)
    envTexture = pmrem.fromScene(new RoomEnvironment(), 0.04).texture
    scene.environment = envTexture
    scene.environmentIntensity = 0.45
  } catch {
    // 环境反射非必需；失败时保留基础灯光
  }

  // ---------- 高清贴图 ----------
  const loader = new THREE.TextureLoader()
  const texBase = options.texturesBase
  async function loadTex(name: string, srgb: boolean, repeatX = 1, repeatY = 1): Promise<THREE.Texture | null> {
    try {
      const t = await loader.loadAsync(`${texBase}${name}`)
      t.wrapS = THREE.RepeatWrapping
      t.wrapT = THREE.RepeatWrapping
      t.repeat.set(repeatX, repeatY)
      if (srgb) t.colorSpace = THREE.SRGBColorSpace
      t.anisotropy = Math.min(4, renderer.capabilities.getMaxAnisotropy())
      return t
    } catch {
      return null
    }
  }
  const [paperTex, paperBump, woodTex, woodBump, clothTex, brassTex, kraftTex] = await Promise.all([
    loadTex('paper.jpg', true),
    loadTex('paper-bump.jpg', false),
    loadTex('wood.jpg', true, 1.8, 1.25),
    loadTex('wood-bump.jpg', false, 1.8, 1.25),
    loadTex('cloth.jpg', true, 5, 3),
    loadTex('brass.jpg', true, 1, 1),
    loadTex('kraft.jpg', true, 2, 2),
  ])

  const woodMat = new THREE.MeshStandardMaterial({
    color: woodTex ? 0xffffff : 0x6b4b33,
    map: woodTex ?? undefined,
    bumpMap: woodBump ?? undefined,
    bumpScale: 0.08,
    roughness: 0.52,
    metalness: 0.03,
  })
  const clothMat = new THREE.MeshStandardMaterial({
    color: clothTex ? 0xffffff : 0x24473a,
    map: clothTex ?? undefined,
    roughness: 0.94,
    metalness: 0,
  })
  const paperMat = new THREE.MeshStandardMaterial({
    color: paperTex ? 0xffffff : 0xf1e8d6,
    map: paperTex ?? undefined,
    bumpMap: paperBump ?? undefined,
    bumpScale: 0.045,
    roughness: 0.88,
  })
  const kraftMat = new THREE.MeshStandardMaterial({
    color: kraftTex ? 0xffffff : 0xb18859,
    map: kraftTex ?? undefined,
    roughness: 0.9,
  })
  const brassMat = new THREE.MeshStandardMaterial({
    color: brassTex ? 0xffffff : 0xc49a54,
    map: brassTex ?? undefined,
    metalness: 1,
    roughness: 0.3,
    envMapIntensity: 1.2,
  })
  const darkWoodMat = new THREE.MeshStandardMaterial({
    color: woodTex ? 0x8a6a4c : 0x4b3524,
    map: woodTex ?? undefined,
    roughness: 0.58,
    metalness: 0.02,
  })
  const inkRedMat = new THREE.MeshStandardMaterial({ color: 0x9e2f24, roughness: 0.78, metalness: 0.05 })
  const inkDarkMat = new THREE.MeshStandardMaterial({ color: 0x1d2a25, roughness: 0.7 })

  // ---------- 书桌与墨绿桌垫 ----------
  const desk = new THREE.Mesh(new THREE.BoxGeometry(24, 0.55, 16), woodMat)
  desk.position.set(0, -0.275, 0)
  desk.receiveShadow = true
  scene.add(desk)

  const mat = new THREE.Mesh(new RoundedBoxGeometry(9.6, 0.055, 5.75, 3, 0.045), clothMat)
  mat.position.set(0, 0.028, 0.15)
  mat.receiveShadow = true
  scene.add(mat)

  // 桌垫包边
  const matBorder = new THREE.Mesh(new THREE.BoxGeometry(9.76, 0.03, 5.91), inkDarkMat)
  matBorder.position.set(0, 0.014, 0.15)
  matBorder.receiveShadow = true
  scene.add(matBorder)

  // ---------- 桌面小物件 ----------
  // 印泥
  const inkpad = new THREE.Group()
  const padBase = new THREE.Mesh(new THREE.CylinderGeometry(0.56, 0.58, 0.16, 36), darkWoodMat)
  padBase.position.y = 0.08
  padBase.castShadow = true; padBase.receiveShadow = true
  inkpad.add(padBase)
  const padInk = new THREE.Mesh(new THREE.CylinderGeometry(0.45, 0.45, 0.06, 36), inkRedMat)
  padInk.position.y = 0.18
  padInk.receiveShadow = true
  inkpad.add(padInk)
  const padRim = new THREE.Mesh(new THREE.TorusGeometry(0.49, 0.035, 12, 40), brassMat)
  padRim.rotation.x = Math.PI / 2
  padRim.position.y = 0.19
  padRim.castShadow = true
  inkpad.add(padRim)
  inkpad.position.set(4.15, 0, 0.3)
  scene.add(inkpad)

  // 钢笔
  const pen = new THREE.Group()
  const penBody = new THREE.Mesh(new THREE.CylinderGeometry(0.07, 0.075, 2.1, 20), darkWoodMat)
  penBody.rotation.z = Math.PI / 2
  penBody.castShadow = true
  pen.add(penBody)
  const penCap = new THREE.Mesh(new THREE.CylinderGeometry(0.08, 0.08, 0.46, 20), brassMat)
  penCap.rotation.z = Math.PI / 2
  penCap.position.x = 0.72
  penCap.castShadow = true
  pen.add(penCap)
  const penClip = new THREE.Mesh(new THREE.BoxGeometry(0.46, 0.025, 0.04), brassMat)
  penClip.position.set(0.78, 0.09, 0)
  pen.add(penClip)
  const penTip = new THREE.Mesh(new THREE.ConeGeometry(0.065, 0.26, 16), brassMat)
  penTip.rotation.z = -Math.PI / 2
  penTip.position.x = -1.16
  pen.add(penTip)
  pen.position.set(-3.75, 0.1, 2.52)
  pen.rotation.y = 0.32
  scene.add(pen)

  // 黄铜硬币
  const coins = new THREE.Group()
  for (let i = 0; i < 3; i++) {
    const coin = new THREE.Mesh(new THREE.CylinderGeometry(0.3, 0.3, 0.075, 32), brassMat)
    coin.position.set(i === 2 ? 0.16 : 0, 0.04 + i * 0.08, i === 2 ? 0.2 : 0)
    coin.rotation.y = i * 0.8
    coin.castShadow = true
    coins.add(coin)
  }
  coins.position.set(2.55, 0, 2.28)
  scene.add(coins)

  // ---------- 可交互物件 ----------
  const props = new Map<WorkbenchPropKey, PropRuntime>()
  const pickables: THREE.Object3D[] = []

  function makePickMesh(w: number, h: number, d: number, key: WorkbenchPropKey, y = 0): THREE.Mesh {
    const m = new THREE.Mesh(
      new THREE.BoxGeometry(w, h, d),
      new THREE.MeshBasicMaterial({ transparent: true, opacity: 0, depthWrite: false, colorWrite: false }),
    )
    m.position.y = y
    m.userData.propKey = key
    return m
  }

  const stampMarkTex = new THREE.CanvasTexture(drawStampTexture())
  stampMarkTex.colorSpace = THREE.SRGBColorSpace
  const stampMarkMat = new THREE.MeshBasicMaterial({ map: stampMarkTex, transparent: true, depthWrite: false, opacity: 0.9, toneMapped: false })

  function addProp(config: {
    key: WorkbenchPropKey
    group: THREE.Group
    home: [number, number, number]
    rotY: number
    width: number
    depth: number
    topY: number
    pickHeight: number
    stampOffset: [number, number]
    stampSize: number
  }): PropRuntime {
    const group = config.group
    group.position.set(...config.home)
    group.rotation.y = config.rotY
    group.traverse((o) => {
      const m = o as THREE.Mesh
      if (m.isMesh) {
        m.castShadow = true
        m.receiveShadow = true
      }
    })
    scene.add(group)
    const pick = makePickMesh(config.width + 0.18, config.pickHeight, config.depth + 0.18, config.key, config.pickHeight / 2)
    group.add(pick)
    pickables.push(pick)

    const labelCanvas = makeCanvas(16, 16)
    const labelMaterial = new THREE.MeshStandardMaterial({ color: 0xf2e9d8, roughness: 0.8, metalness: 0.02 })
    // 标签面放在 addProp 调用后由 buildLabelMesh 注入，这里只建材料占位
    const stamp = new THREE.Mesh(new THREE.PlaneGeometry(config.stampSize, config.stampSize), stampMarkMat.clone())
    stamp.rotation.x = -Math.PI / 2
    stamp.position.set(config.stampOffset[0], config.topY + 0.015, config.stampOffset[1])
    stamp.visible = false
    group.add(stamp)

    const rt: PropRuntime = {
      key: config.key,
      group,
      pick,
      home: new THREE.Vector3(...config.home),
      homeRotY: config.rotY,
      topY: config.topY,
      restoreY: config.home[1],
      labelCanvas,
      labelTexture: null,
      labelMaterial,
      stamp,
      stampMaterial: stamp.material as THREE.MeshBasicMaterial,
      stampScale: 1,
      stampVel: 0,
      stampVisible: false,
      understood: false,
      stampOffset: new THREE.Vector2(config.stampOffset[0], config.stampOffset[1]),
      width: config.width,
      depth: config.depth,
      labelSig: '',
      vel: new THREE.Vector3(),
      angVel: new THREE.Vector2(),
      dragTarget: null,
      hovered: false,
      dragging: false,
      dragMoved: false,
    }
    props.set(config.key, rt)
    return rt
  }

  // 1) 社保卡/随身卡
  {
    const g = new THREE.Group()
    const cardMat = new THREE.MeshStandardMaterial({ color: 0xe9dfc9, roughness: 0.58, metalness: 0.04 })
    const base = new THREE.Mesh(new RoundedBoxGeometry(2.68, 0.085, 1.68, 4, 0.055), cardMat)
    base.position.y = 0.0425
    g.add(base)
    const labelGeo = new THREE.PlaneGeometry(2.54, 1.54)
    labelGeo.rotateX(-Math.PI / 2)
    const labelMesh = new THREE.Mesh(labelGeo, new THREE.MeshStandardMaterial({ color: 0xf3ebd9, roughness: 0.62 }))
    labelMesh.position.y = 0.091
    labelMesh.receiveShadow = true
    g.add(labelMesh)
    const rt = addProp({ key: 'card', group: g, home: [-3.2, 0.0, 1.5], rotY: 0.16, width: 2.68, depth: 1.68, topY: 0.09, pickHeight: 0.28, stampOffset: [0.78, 0.18], stampSize: 0.62 })
    rt.labelMaterial = labelMesh.material as THREE.MeshStandardMaterial
    // 保存标签 mesh 以便设置贴图
    ;(rt as PropRuntime & { labelMesh?: THREE.Mesh }).labelMesh = labelMesh
  }

  // 2) 劳动合同/协议纸张（三张叠放 + 卷角）
  {
    const g = new THREE.Group()
    for (let i = 0; i < 3; i++) {
      const sheet = new THREE.Mesh(new RoundedBoxGeometry(2.5, 0.03, 3.28, 2, 0.02), paperMat)
      sheet.position.set((i - 1) * 0.06, 0.016 + i * 0.032, (i - 1) * 0.06)
      sheet.rotation.y = (i - 1) * 0.025
      g.add(sheet)
    }
    const sheetGeo = new THREE.PlaneGeometry(2.36, 3.14, 14, 18)
    sheetGeo.rotateX(-Math.PI / 2)
    const pos = sheetGeo.attributes.position
    for (let i = 0; i < pos.count; i++) {
      const x = pos.getX(i)
      const z = pos.getZ(i)
      const corner = Math.pow(Math.max(0, (x + 0.9) / 1.18), 2) * Math.pow(Math.max(0, 1 - (z + 1.57) / 0.5), 2)
      pos.setY(i, 0.012 + corner * 0.28)
    }
    sheetGeo.computeVertexNormals()
    const labelMesh = new THREE.Mesh(sheetGeo, new THREE.MeshStandardMaterial({ color: 0xf6efdf, roughness: 0.82 }))
    labelMesh.position.set(0, 0.115, 0)
    labelMesh.castShadow = true
    labelMesh.receiveShadow = true
    g.add(labelMesh)
    const rt = addProp({ key: 'contract', group: g, home: [-0.5, 0.0, -0.72], rotY: 0.07, width: 2.5, depth: 3.3, topY: 0.115, pickHeight: 0.36, stampOffset: [0.62, 0.45], stampSize: 0.68 })
    rt.labelMaterial = labelMesh.material as THREE.MeshStandardMaterial
    ;(rt as PropRuntime & { labelMesh?: THREE.Mesh }).labelMesh = labelMesh
  }

  // 3) 工资条（长条纸）
  {
    const g = new THREE.Group()
    const base = new THREE.Mesh(new RoundedBoxGeometry(1.24, 0.032, 3.22, 2, 0.015), paperMat)
    base.position.y = 0.016
    g.add(base)
    const geo = new THREE.PlaneGeometry(1.12, 3.04, 4, 16)
    geo.rotateX(-Math.PI / 2)
    const pos = geo.attributes.position
    for (let i = 0; i < pos.count; i++) {
      const x = pos.getX(i)
      const z = pos.getZ(i)
      const corner = Math.pow(Math.max(0, (x + 0.4) / 0.56), 2) * Math.pow(Math.max(0, 1 - Math.abs(z - 1.52) / 0.42), 2)
      pos.setY(i, 0.008 + corner * 0.17)
    }
    geo.computeVertexNormals()
    const labelMesh = new THREE.Mesh(geo, new THREE.MeshStandardMaterial({ color: 0xfaf5e9, roughness: 0.84 }))
    labelMesh.position.y = 0.036
    labelMesh.castShadow = true
    labelMesh.receiveShadow = true
    g.add(labelMesh)
    const rt = addProp({ key: 'payslip', group: g, home: [1.38, 0.0, 0.92], rotY: -0.1, width: 1.24, depth: 3.22, topY: 0.04, pickHeight: 0.26, stampOffset: [0.12, 0.62], stampSize: 0.56 })
    rt.labelMaterial = labelMesh.material as THREE.MeshStandardMaterial
    ;(rt as PropRuntime & { labelMesh?: THREE.Mesh }).labelMesh = labelMesh
  }

  // 4) 牛皮纸档案袋
  {
    const g = new THREE.Group()
    const body = new THREE.Mesh(new RoundedBoxGeometry(2.55, 0.16, 3.15, 3, 0.045), kraftMat)
    body.position.y = 0.08
    g.add(body)
    const tab = new THREE.Mesh(new RoundedBoxGeometry(1.0, 0.14, 0.42, 3, 0.04), kraftMat)
    tab.position.set(-0.7, 0.1, -1.72)
    g.add(tab)
    const flap = new THREE.Mesh(new RoundedBoxGeometry(2.5, 0.035, 1.0, 2, 0.02), kraftMat)
    flap.position.set(0, 0.175, 1.14)
    flap.rotation.x = -0.07
    g.add(flap)
    const labelGeo = new THREE.PlaneGeometry(1.94, 1.2)
    labelGeo.rotateX(-Math.PI / 2)
    const labelMesh = new THREE.Mesh(labelGeo, new THREE.MeshStandardMaterial({ color: 0xefe4ce, roughness: 0.85 }))
    labelMesh.position.set(0, 0.176, -0.28)
    labelMesh.castShadow = true
    labelMesh.receiveShadow = true
    g.add(labelMesh)
    // 绕线扣
    const button = new THREE.Mesh(new THREE.CylinderGeometry(0.15, 0.15, 0.045, 24), brassMat)
    button.position.set(0.2, 0.205, 1.12)
    button.castShadow = true
    g.add(button)
    const string = new THREE.Mesh(new THREE.TorusGeometry(0.44, 0.022, 8, 30, Math.PI * 1.25), brassMat)
    string.rotation.x = Math.PI / 2
    string.position.set(0.2, 0.202, 1.12)
    string.rotation.z = 0.4
    g.add(string)
    const rt = addProp({ key: 'folder', group: g, home: [-3.05, 0.0, -1.08], rotY: 0.14, width: 2.56, depth: 3.3, topY: 0.19, pickHeight: 0.36, stampOffset: [0.55, -0.3], stampSize: 0.68 })
    rt.labelMaterial = labelMesh.material as THREE.MeshStandardMaterial
    ;(rt as PropRuntime & { labelMesh?: THREE.Mesh }).labelMesh = labelMesh
  }

  // 5) 墨绿布面手册
  {
    const g = new THREE.Group()
    const cover = new THREE.Mesh(new RoundedBoxGeometry(2.16, 0.26, 2.9, 4, 0.06), clothMat)
    cover.position.y = 0.13
    g.add(cover)
    const pages = new THREE.Mesh(new THREE.BoxGeometry(2.02, 0.19, 2.74), paperMat)
    pages.position.set(0.075, 0.13, 0)
    g.add(pages)
    const bookmark = new THREE.Mesh(new THREE.BoxGeometry(0.12, 0.025, 0.92), inkRedMat)
    bookmark.position.set(0.3, 0.263, 1.8)
    bookmark.castShadow = true
    g.add(bookmark)
    const labelGeo = new THREE.PlaneGeometry(1.74, 2.34)
    labelGeo.rotateX(-Math.PI / 2)
    const labelMesh = new THREE.Mesh(labelGeo, new THREE.MeshStandardMaterial({ color: 0x21453a, roughness: 0.9 }))
    labelMesh.position.y = 0.263
    labelMesh.castShadow = true
    labelMesh.receiveShadow = true
    g.add(labelMesh)
    const rt = addProp({ key: 'handbook', group: g, home: [3.12, 0.0, -1.22], rotY: -0.18, width: 2.16, depth: 2.9, topY: 0.263, pickHeight: 0.36, stampOffset: [0.45, 0.55], stampSize: 0.72 })
    rt.labelMaterial = labelMesh.material as THREE.MeshStandardMaterial
    ;(rt as PropRuntime & { labelMesh?: THREE.Mesh }).labelMesh = labelMesh
  }

  function setPropLabel(rt: PropRuntime, item: WorkbenchItem) {
    const sig = `${item.tag}|${item.title}`
    if (rt.labelSig === sig) return
    rt.labelSig = sig
    const canvas = drawLabelFor(item)
    rt.labelCanvas = canvas
    const tex = new THREE.CanvasTexture(canvas)
    tex.colorSpace = THREE.SRGBColorSpace
    tex.anisotropy = Math.min(4, renderer.capabilities.getMaxAnisotropy())
    if (rt.labelTexture) rt.labelTexture.dispose()
    rt.labelTexture = tex
    rt.labelMaterial.map = tex
    rt.labelMaterial.color.set(0xffffff)
    rt.labelMaterial.needsUpdate = true
  }

  // 印章
  const seal = new THREE.Group()
  {
    const base = new THREE.Mesh(new THREE.CylinderGeometry(0.5, 0.52, 0.18, 40), brassMat)
    base.position.y = 0.09
    base.castShadow = true; base.receiveShadow = true
    seal.add(base)
    const collar = new THREE.Mesh(new THREE.CylinderGeometry(0.37, 0.42, 0.14, 32), brassMat)
    collar.position.y = 0.25
    collar.castShadow = true
    seal.add(collar)
    // 车削木柄
    const pts: THREE.Vector2[] = [
      new THREE.Vector2(0.17, 0.3), new THREE.Vector2(0.27, 0.36), new THREE.Vector2(0.26, 0.5),
      new THREE.Vector2(0.19, 0.68), new THREE.Vector2(0.2, 0.86), new THREE.Vector2(0.28, 1.02),
      new THREE.Vector2(0.29, 1.14), new THREE.Vector2(0.22, 1.3), new THREE.Vector2(0, 1.36),
    ]
    const handle = new THREE.Mesh(new THREE.LatheGeometry(pts, 36), darkWoodMat)
    handle.castShadow = true; handle.receiveShadow = true
    seal.add(handle)
    const knob = new THREE.Mesh(new THREE.SphereGeometry(0.1, 20, 16), brassMat)
    knob.position.y = 1.37
    knob.castShadow = true
    seal.add(knob)
    const sealPick = new THREE.Mesh(new THREE.CylinderGeometry(0.62, 0.62, 1.55, 12), new THREE.MeshBasicMaterial({ transparent: true, opacity: 0, depthWrite: false, colorWrite: false }))
    sealPick.position.y = 0.75
    sealPick.userData.propKey = 'seal'
    seal.add(sealPick)
    pickables.push(sealPick)
  }
  const sealHome = new THREE.Vector3(4.22, 0, 1.62)
  seal.position.copy(sealHome)
  seal.rotation.y = 0.25
  const sealRestQuat = seal.quaternion.clone()
  scene.add(seal)

  // 桌面状态牌
  const plaqueCanvas = makeCanvas(1024, 256)
  const plaqueTex = new THREE.CanvasTexture(plaqueCanvas)
  plaqueTex.colorSpace = THREE.SRGBColorSpace
  const plaque = new THREE.Group()
  const plaqueStand = new THREE.Mesh(new THREE.BoxGeometry(2.16, 0.08, 0.62), darkWoodMat)
  plaqueStand.position.y = 0.04
  plaqueStand.castShadow = true; plaqueStand.receiveShadow = true
  plaque.add(plaqueStand)
  const plaqueFace = new THREE.Mesh(new THREE.PlaneGeometry(2.04, 0.51), new THREE.MeshStandardMaterial({ map: plaqueTex, roughness: 0.6, metalness: 0.05 }))
  plaqueFace.rotation.x = -Math.PI / 2 + 0.48
  plaqueFace.position.set(0, 0.2, 0)
  plaque.add(plaqueFace)
  const plaqueLeg = new THREE.Mesh(new THREE.BoxGeometry(2.0, 0.24, 0.06), brassMat)
  plaqueLeg.position.set(0, 0.15, -0.22)
  plaqueLeg.rotation.x = 0.2
  plaque.add(plaqueLeg)
  plaque.position.set(2.7, 0, 3.45)
  plaque.rotation.y = -0.08
  scene.add(plaque)

  // 活动高亮环 + 盖章墨晕
  const activeRing = new THREE.Mesh(
    new THREE.RingGeometry(1.02, 1.14, 72),
    new THREE.MeshBasicMaterial({ color: 0xe6bd77, transparent: true, opacity: 0.72, depthWrite: false, side: THREE.DoubleSide, toneMapped: false }),
  )
  activeRing.rotation.x = -Math.PI / 2
  activeRing.position.y = 0.07
  activeRing.visible = false
  scene.add(activeRing)

  const ripple = new THREE.Mesh(
    new THREE.RingGeometry(0.4, 0.52, 64),
    new THREE.MeshBasicMaterial({ color: 0xb63a2c, transparent: true, opacity: 0, depthWrite: false, side: THREE.DoubleSide, toneMapped: false }),
  )
  ripple.rotation.x = -Math.PI / 2
  ripple.visible = false
  scene.add(ripple)
  let rippleT = 1
  let ripplePos = new THREE.Vector3()

  // ---------- 浮尘粒子 ----------
  const count = compact ? 20 : 48
  const dustGeo = new THREE.BufferGeometry()
  const dustPositions = new Float32Array(count * 3)
  const dustSeeds: Array<{ x: number; y: number; z: number; phase: number; speed: number; amp: number }> = []
  for (let i = 0; i < count; i++) {
    const d = {
      x: (Math.random() - 0.5) * 11,
      y: 0.5 + Math.random() * 4.2,
      z: -2.8 + Math.random() * 7.5,
      phase: Math.random() * Math.PI * 2,
      speed: 0.15 + Math.random() * 0.35,
      amp: 0.2 + Math.random() * 0.5,
    }
    dustSeeds.push(d)
    dustPositions[i * 3] = d.x; dustPositions[i * 3 + 1] = d.y; dustPositions[i * 3 + 2] = d.z
  }
  dustGeo.setAttribute('position', new THREE.BufferAttribute(dustPositions, 3))
  const dustSprite = makeCanvas(64, 64)
  {
    const ctx = dustSprite.getContext('2d')!
    const gr = ctx.createRadialGradient(32, 32, 0, 32, 32, 32)
    gr.addColorStop(0, 'rgba(255,236,200,.95)')
    gr.addColorStop(0.35, 'rgba(255,220,170,.45)')
    gr.addColorStop(1, 'rgba(255,220,170,0)')
    ctx.fillStyle = gr
    ctx.fillRect(0, 0, 64, 64)
  }
  const dustMat = new THREE.PointsMaterial({
    map: new THREE.CanvasTexture(dustSprite), size: compact ? 0.12 : 0.1, transparent: true, opacity: 0.5,
    depthWrite: false, blending: THREE.AdditiveBlending, sizeAttenuation: true, toneMapped: false,
  })
  const dust = new THREE.Points(dustGeo, dustMat)
  scene.add(dust)

  // ---------- 状态与交互 ----------
  const clock = new THREE.Clock()
  let raf = 0
  let active = true
  let disposed = false
  let reduced = reducedMotion
  let shadowDirty = true
  let readyForRender = false
  let renderCostEma = 16
  let interactionUntil = 0
  let lastStepAt = performance.now()
  let forceRender = false
  let lastRenderAt = 0
  let currentState: WorkbenchState = options.state ?? INITIAL_STATE
  let activePropKey: WorkbenchPropKey | null = currentState.activeKey
  let hoverKey: WorkbenchPropKey | 'seal' | null = null
  let sealAnim: SealAnim | null = null
  let stamping = false

  function updatePlaque(state: WorkbenchState) {
    const canvas = drawPlaqueTexture(state)
    plaqueCanvas.getContext('2d')!.drawImage(canvas, 0, 0)
    plaqueTex.needsUpdate = true
  }

  function applyState(state: WorkbenchState) {
    currentState = state
    activePropKey = state.activeKey
    for (const item of state.items) {
      const rt = props.get(item.key)
      if (!rt) continue
      setPropLabel(rt, item)
      const was = rt.understood
      rt.understood = item.understood
      rt.stampVisible = item.understood
      if (item.understood && !was) {
        rt.stamp.visible = true
        rt.stampScale = 0.15
        rt.stampVel = 2.6
      } else if (!item.understood) {
        rt.stamp.visible = false
        rt.stampScale = 1
        rt.stampVel = 0
      } else {
        rt.stamp.visible = true
        rt.stampScale = 1
      }
      const sm = rt.stamp.material as THREE.MeshBasicMaterial
      sm.opacity = 0.9
      rt.stamp.scale.setScalar(rt.stampScale)
    }
    updatePlaque(state)
    shadowDirty = true
    if (readyForRender) requestRender()
  }
  applyState(currentState)

  // ---------- 指针交互 ----------
  const raycaster = new THREE.Raycaster()
  const pointer = new THREE.Vector2(0, 0)
  const dragPlane = new THREE.Plane(new THREE.Vector3(0, 1, 0), 0)
  const hitPoint = new THREE.Vector3()
  let draggingProp: PropRuntime | null = null
  let draggingSeal = false
  let dragOffset = new THREE.Vector2()
  let lastDragPos = new THREE.Vector2()
  let lastPointerTime = 0
  let pointerMovedWhileDown = 0
  let pointerDownSealStart = new THREE.Vector2()

  const canvas = renderer.domElement

  function setPointer(e: PointerEvent) {
    const rect = canvas.getBoundingClientRect()
    pointer.x = ((e.clientX - rect.left) / rect.width) * 2 - 1
    pointer.y = -((e.clientY - rect.top) / rect.height) * 2 + 1
  }

  function pick(e: PointerEvent): WorkbenchPropKey | 'seal' | null {
    setPointer(e)
    raycaster.setFromCamera(pointer, camera)
    const hits = raycaster.intersectObjects(pickables, false)
    if (!hits.length) return null
    return (hits[0].object.userData.propKey as WorkbenchPropKey | 'seal') ?? null
  }

  function planePoint(e: PointerEvent, y: number): THREE.Vector3 | null {
    setPointer(e)
    raycaster.setFromCamera(pointer, camera)
    dragPlane.constant = -y
    const p = raycaster.ray.intersectPlane(dragPlane, hitPoint)
    return p ? p.clone() : null
  }

  function fireStampImpact(rt: PropRuntime) {
    const p = rt.group.position
    ripplePos.set(p.x + rt.stampOffset.x, 0.14, p.z + rt.stampOffset.y)
    ripple.position.copy(ripplePos)
    rippleT = 0
    ripple.visible = true
    ripple.scale.setScalar(0.4)
    ;(ripple.material as THREE.MeshBasicMaterial).opacity = 0.55
    rt.stampVisible = true
    rt.stamp.visible = true
    rt.stampScale = 0.08
    rt.stampVel = 3.0
    rt.stamp.scale.setScalar(0.08)
    shake = 1
    callbacks.onImpact?.(rt.key)
    callbacks.onStamp(rt.key)
    requestRender()
  }

  function beginSealStamp(key: WorkbenchPropKey) {
    const rt = props.get(key)
    if (!rt || stamping) return
    const px = rt.group.position.x + rt.stampOffset.x
    const pz = rt.group.position.z + rt.stampOffset.y
    const top = rt.home.y + rt.topY + 0.03
    stamping = true
    interactionUntil = performance.now() + 1800
    sealAnim = {
      kind: 'stamp',
      key,
      start: seal.position.clone(),
      target: new THREE.Vector3(px, top, pz),
      t: 0,
      hitFired: false,
      lift: 1.15,
      startedAt: performance.now(),
      duration: 1350,
    }
    seal.quaternion.copy(sealRestQuat)
    requestRender()
  }

  function returnSeal() {
    if (stamping) return
    sealAnim = { kind: 'return', start: seal.position.clone(), target: sealHome.clone(), t: 0, hitFired: true, lift: 0.7, startedAt: performance.now(), duration: 620 }
    requestRender()
  }

  const onPointerDown = (e: PointerEvent) => {
    if (e.button !== undefined && e.button !== 0 && e.pointerType === 'mouse') return
    const key = pick(e)
    pointerDownSealStart.set(e.clientX, e.clientY)
    pointerMovedWhileDown = 0
    if (!key) return
    e.preventDefault()
    canvas.setPointerCapture?.(e.pointerId)
    interactionUntil = performance.now() + 1600
    if (key === 'seal') {
      draggingSeal = true
      const p = planePoint(e, 0)
      if (p) dragOffset.set(seal.position.x - p.x, seal.position.z - p.z)
      sealAnim = null
      stamping = false
      callbacks.onDragChange?.('seal')
    } else {
      const rt = props.get(key)
      if (!rt) return
      draggingProp = rt
      rt.dragging = true
      rt.dragMoved = false
      rt.vel.set(0, 0, 0)
      rt.angVel.set(0, 0)
      const p = planePoint(e, 0)
      if (p) dragOffset.set(rt.group.position.x - p.x, rt.group.position.z - p.z)
      lastDragPos.set(rt.group.position.x, rt.group.position.z)
      lastPointerTime = performance.now()
      callbacks.onSelect(key)
      callbacks.onDragChange?.(key)
      canvas.style.cursor = 'grabbing'
    }
    requestRender()
  }

  const onPointerMove = (e: PointerEvent) => {
    const rect = canvas.getBoundingClientRect()
    parallaxTarget.set(((e.clientX - rect.left) / rect.width - 0.5) * 2, -((e.clientY - rect.top) / rect.height - 0.5) * 2)
    if (draggingProp) {
      interactionUntil = performance.now() + 1600
      pointerMovedWhileDown = Math.max(pointerMovedWhileDown, Math.hypot(e.clientX - pointerDownSealStart.x, e.clientY - pointerDownSealStart.y))
      const p = planePoint(e, 0.08)
      if (!p) return
      const tx = Math.min(4.55, Math.max(-4.55, p.x + dragOffset.x))
      const tz = Math.min(3.05, Math.max(-2.55, p.z + dragOffset.y))
      const now = performance.now()
      const dt = Math.max(0.008, (now - lastPointerTime) / 1000)
      const vx = (tx - lastDragPos.x) / dt
      const vz = (tz - lastDragPos.y) / dt
      draggingProp.vel.x = draggingProp.vel.x * 0.65 + vx * 0.35
      draggingProp.vel.z = draggingProp.vel.z * 0.65 + vz * 0.35
      lastDragPos.set(tx, tz)
      lastPointerTime = now
      draggingProp.dragTarget = new THREE.Vector3(tx, 0, tz)
      if (pointerMovedWhileDown > 5) draggingProp.dragMoved = true
      requestRender()
      return
    }
    if (draggingSeal) {
      interactionUntil = performance.now() + 1600
      pointerMovedWhileDown = Math.max(pointerMovedWhileDown, Math.hypot(e.clientX - pointerDownSealStart.x, e.clientY - pointerDownSealStart.y))
      const p = planePoint(e, 0.16)
      if (p) {
        seal.position.x = Math.min(4.5, Math.max(-4.5, p.x + dragOffset.x))
        seal.position.z = Math.min(3.1, Math.max(-2.5, p.z + dragOffset.y))
        seal.position.y = 0.24 + Math.sin(performance.now() / 180) * 0.015
        requestRender()
      }
      return
    }
    // 悬停检测（节流：只在指针移动时 raycast）
    const key = pick(e)
    if (key !== hoverKey) {
      hoverKey = key
      for (const rt of props.values()) rt.hovered = rt.key === key
      canvas.style.cursor = key ? 'grab' : 'default'
    }
    requestRender()
  }

  const onPointerUp = (e: PointerEvent) => {
    try { canvas.releasePointerCapture?.(e.pointerId) } catch { /* noop */ }
    interactionUntil = performance.now() + 1600
    if (draggingProp) {
      const rt = draggingProp
      rt.dragging = false
      rt.dragTarget = null
      rt.dragMoved = false
      draggingProp = null
      callbacks.onDragChange?.(null)
      canvas.style.cursor = hoverKey ? 'grab' : 'default'
      requestRender()
      return
    }
    if (draggingSeal) {
      draggingSeal = false
      callbacks.onDragChange?.(null)
      // 松手位置离哪张纸最近就盖哪张；只点了一下没有拖动，则盖当前选中的那一张
      let targetKey: WorkbenchPropKey | null = null
      if (pointerMovedWhileDown <= 5) {
        targetKey = activePropKey ?? 'card'
      } else {
        let best = 1.85
        for (const rt of props.values()) {
          const dx = seal.position.x - rt.group.position.x
          const dz = seal.position.z - rt.group.position.z
          const dist = Math.hypot(dx, dz) - Math.min(rt.width, rt.depth) * 0.25
          if (dist < best) { best = dist; targetKey = rt.key }
        }
      }
      if (targetKey) {
        callbacks.onSelect(targetKey)
        beginSealStamp(targetKey)
      } else {
        returnSeal()
      }
      requestRender()
      return
    }
  }

  const onPointerLeave = () => {
    if (!draggingProp && !draggingSeal) {
      hoverKey = null
      for (const rt of props.values()) rt.hovered = false
      canvas.style.cursor = 'default'
      parallaxTarget.set(0, 0)
    }
  }

  canvas.addEventListener('pointerdown', onPointerDown)
  window.addEventListener('pointermove', onPointerMove, { passive: true })
  window.addEventListener('pointerup', onPointerUp)
  canvas.addEventListener('pointerleave', onPointerLeave)

  // ---------- 动画循环 / 可暂停 ----------
  function renderFrame() {
    if (shadowDirty) {
      renderer.shadowMap.needsUpdate = true
      shadowDirty = false
    }
    renderer.render(scene, camera)
  }

  function hasActiveMotion(): boolean {
    if (draggingProp || draggingSeal || sealAnim || ripple.visible) return true
    for (const rt of props.values()) {
      if (rt.dragging) return true
      if (Math.abs(rt.vel.x) + Math.abs(rt.vel.z) > 0.08) return true
      if (Math.abs(rt.group.position.x - rt.home.x) + Math.abs(rt.group.position.z - rt.home.z) > 0.015) return true
      const targetY = rt.restoreY + (activePropKey === rt.key ? 0.1 : 0) + (rt.hovered ? 0.045 : 0)
      if (Math.abs(rt.group.position.y - targetY) > 0.012) return true
      if (rt.stamp.visible && Math.abs(rt.stampScale - 1) > 0.02) return true
    }
    return false
  }

  /** 软件渲染/减少动态下的非交互状态切换：直接落到静止姿态，省掉多帧弹簧动画，保证一帧高清且不卡。 */
  function snapProps() {
    for (const rt of props.values()) {
      const targetY = rt.restoreY + (activePropKey === rt.key ? 0.1 : 0) + (rt.hovered && !rt.dragging ? 0.045 : 0)
      rt.group.position.set(rt.home.x, targetY, rt.home.z)
      rt.group.rotation.set(0, rt.homeRotY, 0)
      rt.vel.set(0, 0, 0)
      rt.angVel.set(0, 0)
      rt.dragTarget = null
      if (rt.stamp.visible) {
        rt.stampScale = 1
        rt.stampVel = 0
        rt.stamp.scale.setScalar(1)
      }
    }
  }

  function isInteracting(): boolean {
    return Boolean(draggingProp || draggingSeal || sealAnim || ripple.visible) || performance.now() < interactionUntil
  }

  function scheduleHighResRender() {
    if (highResTimer) return
    highResTimer = window.setTimeout(() => {
      highResTimer = 0
      if (disposed || !active || !software) return
      if (isInteracting() && hasActiveMotion()) {
        // 还在动：继续按需出帧，等停稳后下一轮再补高清图（不把低分辨率留在屏幕上）
        requestRender()
        return
      }
      softwareLowRes = false
      snapProps()
      applyPixelRatio(highDpr)
      renderFrame()
    }, 120)
  }

  function requestRender() {
    forceRender = true
    if (active && (reduced || software) && raf === 0) {
      // 减少动态 / 软件渲染 / 离屏：按需渲染。
      // 软件光栅化时：只有真实交互才用半分辨率循环出帧，停手后恢复全分辨率静态图；
      // 普通状态切换直接落静止姿态 + 一帧高清，不拖慢点击。
      raf = requestAnimationFrame(() => {
        raf = 0
        if (disposed) return
        let interactionFrame = false
        if (software) {
          interactionFrame = isInteracting()
          if (interactionFrame) {
            const low = Math.min(0.5, highDpr)
            if (currentPixelRatio !== low) applyPixelRatio(low)
            softwareLowRes = true
          } else {
            softwareLowRes = false
            if (currentPixelRatio !== highDpr) applyPixelRatio(highDpr)
            snapProps()
          }
        }
        // 用真实耗时 + 子步长推进物理，软件渲染一帧 300ms 也不会让弹簧/墨晕慢动作
        const nowMs = performance.now()
        const elapsed = Math.min(0.2, Math.max(0.016, (nowMs - lastStepAt) / 1000))
        const sub = Math.max(1, Math.min(6, Math.ceil(elapsed / 0.033)))
        for (let i = 0; i < sub; i++) step(elapsed / sub, true)
        lastStepAt = performance.now()
        renderFrame()
        if (!disposed && active && softwareLowRes && hasActiveMotion()) requestRender()
        else if (software && (softwareLowRes || currentPixelRatio !== highDpr)) scheduleHighResRender()
        void interactionFrame
      })
    }
  }

  function step(dt: number, single = false) {
    const time = performance.now() / 1000
    // 物件物理（弹簧回位 / 悬停抬升 / 选中高亮）
    for (const rt of props.values()) {
      const g = rt.group
      let targetX = rt.home.x
      let targetZ = rt.home.z
      let targetY = rt.restoreY
      if (activePropKey === rt.key) targetY += 0.1
      if (rt.hovered && !rt.dragging) targetY += 0.045
      if (!software && (rt.dragging || Math.abs(g.position.x - rt.home.x) + Math.abs(g.position.z - rt.home.z) > 0.008)) shadowDirty = true
      if (rt.dragging && rt.dragTarget) {
        // 拖动时目标位置直接跟随，Y 抬起
        const nx = g.position.x + (rt.dragTarget.x - g.position.x) * Math.min(1, dt * 20)
        const nz = g.position.z + (rt.dragTarget.z - g.position.z) * Math.min(1, dt * 20)
        g.position.x = nx
        g.position.z = nz
        targetY = rt.restoreY + 0.3
        g.position.y += (targetY - g.position.y) * Math.min(1, dt * 16)
        // 拖动倾斜
        g.rotation.x += (THREE.MathUtils.clamp(-rt.vel.z * 0.0012, -0.16, 0.16) - g.rotation.x) * Math.min(1, dt * 12)
        g.rotation.z += (THREE.MathUtils.clamp(rt.vel.x * 0.0012, -0.16, 0.16) - g.rotation.z) * Math.min(1, dt * 12)
        g.rotation.y += (rt.homeRotY - g.rotation.y) * Math.min(1, dt * 8)
      } else {
        // 阻尼弹簧回位（拖完松手有轻微过冲）
        const k = 46
        const damp = 9.2
        rt.vel.x += ((targetX - g.position.x) * k - rt.vel.x * damp) * dt
        rt.vel.z += ((targetZ - g.position.z) * k - rt.vel.z * damp) * dt
        g.position.x += rt.vel.x * dt
        g.position.z += rt.vel.z * dt
        g.position.y += (targetY - g.position.y) * Math.min(1, dt * 11)
        g.rotation.x += (0 - g.rotation.x) * Math.min(1, dt * 9)
        g.rotation.z += (0 - g.rotation.z) * Math.min(1, dt * 9)
        g.rotation.y += (rt.homeRotY - g.rotation.y) * Math.min(1, dt * 9)
      }
      // 印章标弹簧
      if (rt.stamp.visible) {
        const target = 1
        rt.stampVel += ((target - rt.stampScale) * 170 - rt.stampVel * 16) * dt
        rt.stampScale += rt.stampVel * dt
        rt.stamp.scale.setScalar(Math.max(0.03, rt.stampScale))
      }
      // 非拖动状态下把速度限制在合理范围
      rt.vel.x = THREE.MathUtils.clamp(rt.vel.x, -30, 30)
      rt.vel.z = THREE.MathUtils.clamp(rt.vel.z, -30, 30)
    }

    // 活动高亮环
    if (activePropKey) {
      const rt = props.get(activePropKey)
      if (rt) {
        activeRing.visible = true
        activeRing.position.set(rt.group.position.x, 0.08, rt.group.position.z)
        const pulse = 1 + Math.sin(time * 2.4) * 0.035
        activeRing.scale.set(rt.width * 0.6 * pulse, rt.depth * 0.6 * pulse, 1)
        ;(activeRing.material as THREE.MeshBasicMaterial).opacity = 0.55 + 0.2 * Math.sin(time * 2.4)
      }
    } else {
      activeRing.visible = false
    }

    // 印章动画
    if (!software && (sealAnim || draggingSeal)) shadowDirty = true
    if (sealAnim) {
      const a = sealAnim
      // 用真实时间推进，低帧率设备/后台切回时也能按 1.35 秒完成整套盖章动作
      a.t = Math.min(1, (performance.now() - a.startedAt) / a.duration)
      if (!a.hitFired && a.t >= 0.68 && a.key) {
        a.hitFired = true
        const hitRt = props.get(a.key)
        if (hitRt) fireStampImpact(hitRt)
      }
      if (a.kind === 'stamp' && a.target) {
        const t = a.t
        let pos = new THREE.Vector3()
        if (t < 0.24) {
          const k = easeInOut(t / 0.24)
          pos.set(a.start.x, a.start.y + (a.lift - a.start.y) * k, a.start.z)
        } else if (t < 0.5) {
          const k = easeInOut((t - 0.24) / 0.26)
          pos.set(
            a.start.x + (a.target.x - a.start.x) * k,
            a.lift,
            a.start.z + (a.target.z - a.start.z) * k,
          )
        } else if (t < 0.68) {
          const k = easeInOut((t - 0.5) / 0.18)
          pos.copy(a.target)
          pos.y = a.lift + (a.target.y - a.lift) * k
        } else if (t < 0.8) {
          pos.copy(a.target)
          // 按压轻微下陷回弹
          const press = (t - 0.68) / 0.12
          pos.y = a.target.y - Math.sin(press * Math.PI) * 0.035
        } else {
          const k = easeInOut((t - 0.8) / 0.2)
          const from = a.target.clone()
          from.y = a.target.y
          pos.copy(from).lerp(sealHome, k)
          pos.y = from.y + (sealHome.y - from.y) * k + Math.sin(k * Math.PI) * 0.75
        }
        seal.position.copy(pos)
        seal.rotation.y = 0.25 + Math.sin(t * Math.PI) * 0.25
        if (t >= 1) {
          seal.position.copy(sealHome)
          seal.rotation.y = 0.25
          sealAnim = null
          stamping = false
        }
      } else {
        const t = easeInOut(a.t)
        seal.position.x = a.start.x + (sealHome.x - a.start.x) * t
        seal.position.z = a.start.z + (sealHome.z - a.start.z) * t
        seal.position.y = a.start.y + (sealHome.y - a.start.y) * t + Math.sin(t * Math.PI) * a.lift
        seal.rotation.y = 0.25 + Math.sin(a.t * Math.PI) * 0.25
        if (a.t >= 1) {
          seal.position.copy(sealHome)
          seal.rotation.y = 0.25
          sealAnim = null
          stamping = false
        }
      }
    }

    // 盖章墨晕
    if (rippleT < 1 && ripple.visible) {
      rippleT = Math.min(1, rippleT + dt * 1.6)
      const s = 0.4 + rippleT * 3.0
      ripple.scale.setScalar(s)
      ;(ripple.material as THREE.MeshBasicMaterial).opacity = Math.max(0, 0.55 * (1 - rippleT))
      if (rippleT >= 1) ripple.visible = false
    }

    // 浮尘粒子缓慢漂浮（reduced-motion 下静止）
    if (!reduced && !single) {
      const attr = dustGeo.attributes.position as THREE.BufferAttribute
      for (let i = 0; i < dustSeeds.length; i++) {
        const d = dustSeeds[i]
        const y = d.y + Math.sin(time * d.speed + d.phase) * d.amp
        const x = d.x + Math.cos(time * d.speed * 0.6 + d.phase) * d.amp * 0.7
        attr.setXYZ(i, x, y, d.z + Math.sin(time * d.speed * 0.4 + d.phase) * 0.25)
      }
      attr.needsUpdate = true
      dustMat.opacity = 0.42 + Math.sin(time * 0.8) * 0.08
    }

    // 相机：鼠标视差 + 盖章震动
    if (!reduced || single) {
      cameraParallax.x += (parallaxTarget.x - cameraParallax.x) * Math.min(1, dt * 3.2)
      cameraParallax.y += (parallaxTarget.y - cameraParallax.y) * Math.min(1, dt * 3.2)
    }
    const basePos = cameraBase
    camera.position.x = basePos.x + cameraParallax.x * 0.32 + Math.sin(time * 70) * 0.035 * shake
    camera.position.y = basePos.y + cameraParallax.y * 0.16 + Math.cos(time * 58) * 0.025 * shake
    camera.position.z = basePos.z
    camera.lookAt(lookAt)
    shake = Math.max(0, shake - dt * 5.5)
  }

  function animate() {
    raf = 0
    if (disposed || !active || idleStatic) return
    const now = performance.now()
    const interacting = Boolean(draggingProp || draggingSeal || sealAnim)
    // 自适应帧率：GPU 流畅时约 30fps 细动效；软件渲染/低端设备自动拉长间隔，优先保证点击与滚动响应
    const ambientInterval = Math.min(1800, Math.max(30, renderCostEma * 2.4))
    const interval = interacting
      ? (renderCostEma > 90 ? 120 : 16)
      : ambientInterval
    if ((forceRender || now - lastRenderAt >= interval) && (interacting || now - lastRenderAt >= Math.min(interval, 50))) {
      forceRender = false
      const t0 = performance.now()
      const dt = Math.min(clock.getDelta(), 0.05)
      step(dt)
      lastStepAt = performance.now()
      renderFrame()
      const cost = performance.now() - t0
      renderCostEma = renderCostEma * 0.7 + cost * 0.3
      lastRenderAt = performance.now()
    }
    if (!reduced) raf = requestAnimationFrame(animate)
  }

  function startLoop() {
    if (disposed) return
    if (idleStatic) {
      if (software) {
        softwareLowRes = false
        snapProps()
        applyPixelRatio(highDpr)
      }
      renderFrame()
      return
    }
    if (raf === 0) {
      clock.getDelta()
      lastRenderAt = 0
      raf = requestAnimationFrame(animate)
    }
  }

  // 首帧渲染并启动（idleStatic 时 startLoop 只出这一帧高清静态图）
  readyForRender = true
  startLoop()

  // 尺寸监听
  const ro = new ResizeObserver(() => {
    const w = container.clientWidth || 800
    const h = container.clientHeight || 420
    renderer.setSize(w, h, false)
    fitCamera()
    requestRender()
    if (idleStatic && !raf) renderFrame()
  })
  ro.observe(container)

  // 暴露给调试/验收的无害只读信息（不影响运行）
  ;(container as HTMLElement & { dataset: DOMStringMap }).dataset.scene = 'ready'

  return {
    update(next: WorkbenchState) {
      if (disposed) return
      applyState(next)
      requestRender()
      if (idleStatic) renderFrame()
    },
    playStamp(key: WorkbenchPropKey) {
      if (disposed) return
      beginSealStamp(key)
    },
    setActive(nextActive: boolean) {
      active = nextActive
      if (disposed) return
      if (!nextActive) {
        if (raf) { cancelAnimationFrame(raf); raf = 0 }
      } else {
        startLoop()
      }
    },
    resize() {
      const w = container.clientWidth || 800
      const h = container.clientHeight || 420
      renderer.setSize(w, h, false)
      fitCamera()
      requestRender()
      if (idleStatic) renderFrame()
    },
    dispose() {
      if (disposed) return
      disposed = true
      if (raf) cancelAnimationFrame(raf)
      if (highResTimer) window.clearTimeout(highResTimer)
      ro.disconnect()
      canvas.removeEventListener('pointerdown', onPointerDown)
      window.removeEventListener('pointermove', onPointerMove)
      window.removeEventListener('pointerup', onPointerUp)
      canvas.removeEventListener('pointerleave', onPointerLeave)
      scene.traverse((o) => {
        const m = o as THREE.Mesh
        if (m.isMesh) {
          m.geometry?.dispose()
          const mats = Array.isArray(m.material) ? m.material : [m.material]
          for (const mat of mats) {
            if (!mat) continue
            const mm = mat as THREE.MeshStandardMaterial
            mm.map?.dispose()
            mm.bumpMap?.dispose()
            mat.dispose()
          }
        }
      })
      for (const rt of props.values()) rt.labelTexture?.dispose()
      stampMarkTex.dispose()
      plaqueTex.dispose()
      dustMat.map?.dispose()
      dustGeo.dispose()
      envTexture?.dispose()
      pmrem?.dispose()
      renderer.dispose()
      renderer.domElement.remove()
    },
  }
}
