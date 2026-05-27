<template>
  <div class="login-container bg-grid-diffuse" ref="containerRef" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
    <!-- Canvas particle background -->
    <canvas ref="particleCanvas" class="particle-canvas"></canvas>

    <!-- Shield ring canvas -->
    <canvas ref="shieldCanvas" class="shield-canvas"></canvas>

    <!-- Vibrant colorful orbs -->
    <div class="ambient-orb orb--1" ref="orb1"></div>
    <div class="ambient-orb orb--2" ref="orb2"></div>
    <div class="ambient-orb orb--3" ref="orb3"></div>
    <div class="ambient-orb orb--4" ref="orb4"></div>
    <div class="ambient-orb orb--5" ref="orb5"></div>

    <!-- Dot grid -->
    <div class="grid-overlay"></div>

    <!-- Glass card -->
    <div class="login-card" ref="cardRef">
      <div class="card-inner">
        <div class="card-shine"></div>

        <div class="login-header" ref="headerRef">
          <div class="login-logo" ref="logoRef">
            <div class="logo-diamond">
              <svg viewBox="0 0 60 60" fill="none" xmlns="http://www.w3.org/2000/svg">
                <defs>
                  <linearGradient id="logo-grad" x1="0" y1="0" x2="60" y2="60">
                    <stop offset="0%" stop-color="#6366F1" />
                    <stop offset="50%" stop-color="#4F46E5" />
                    <stop offset="100%" stop-color="#7C3AED" />
                  </linearGradient>
                </defs>
                <rect x="4" y="4" width="52" height="52" rx="16" fill="url(#logo-grad)"/>
                <rect x="16" y="18" width="28" height="24" rx="4" stroke="white" stroke-width="2.5" />
                <line x1="16" y1="25" x2="44" y2="25" stroke="white" stroke-width="2.5" />
                <line x1="22" y1="11" x2="22" y2="18" stroke="white" stroke-width="2.5" stroke-linecap="round" />
                <line x1="38" y1="11" x2="38" y2="18" stroke="white" stroke-width="2.5" stroke-linecap="round" />
              </svg>
            </div>
          </div>
          <h1 class="title-text">库存管理系统</h1>
          <p class="subtitle-text">企业库存智能管理平台</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username" class="form-field">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>
          <el-form-item prop="password" class="form-field">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
              size="large"
            />
          </el-form-item>
          <el-form-item class="form-field">
            <div class="login-options">
              <el-checkbox v-model="form.remember">
                <span class="remember-text">记住我</span>
              </el-checkbox>
            </div>
          </el-form-item>
          <el-form-item class="form-field">
            <SliderCaptcha ref="captchaRef" @success="onCaptchaSuccess" />
          </el-form-item>
          <el-form-item class="form-field">
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
              class="login-btn"
              ref="btnRef"
            >
              <span v-if="loading" class="btn-loading">
                <span class="loading-dot"></span>
                <span class="loading-dot"></span>
                <span class="loading-dot"></span>
              </span>
              <span v-else>登 录</span>
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <div class="login-footer" ref="footerRef">
      <span>Inventory Management System v2.0</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import SliderCaptcha from '@/components/common/SliderCaptcha.vue'
import gsap from 'gsap'
import { useParticleShield } from '@/composables/useParticleShield'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const captchaRef = ref<InstanceType<typeof SliderCaptcha>>()
const loading = ref(false)
const captchaPassed = ref(false)

const containerRef = ref<HTMLElement>()
const particleCanvas = ref<HTMLCanvasElement>()
const cardRef = ref<HTMLElement>()
const headerRef = ref<HTMLElement>()
const logoRef = ref<HTMLElement>()
const btnRef = ref<HTMLElement>()
const footerRef = ref<HTMLElement>()
const orb1 = ref<HTMLElement>()
const orb2 = ref<HTMLElement>()
const orb3 = ref<HTMLElement>()
const orb4 = ref<HTMLElement>()
const orb5 = ref<HTMLElement>()
const shieldCanvas = ref<HTMLCanvasElement>()

const form = reactive({
  username: '',
  password: '',
  remember: false,
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const mouseX = ref(0.5)
const mouseY = ref(0.5)
const isHovering = ref(false)

function onMouseMove(e: MouseEvent) {
  const rect = containerRef.value?.getBoundingClientRect()
  if (!rect) return
  mouseX.value = (e.clientX - rect.left) / rect.width
  mouseY.value = (e.clientY - rect.top) / rect.height
  isHovering.value = true

  const orbs = [
    { el: orb1.value, factor: 0.10 },
    { el: orb2.value, factor: 0.07 },
    { el: orb3.value, factor: 0.08 },
    { el: orb4.value, factor: 0.05 },
    { el: orb5.value, factor: 0.06 },
  ]
  orbs.forEach(({ el, factor }) => {
    if (!el) return
    gsap.to(el, { x: (mouseX.value - 0.5) * factor * 300, y: (mouseY.value - 0.5) * factor * 300, duration: 1.0, ease: 'power3.out', overwrite: 'auto' })
  })

  if (cardRef.value) {
    gsap.to(cardRef.value, {
      rotateY: (mouseX.value - 0.5) * 5,
      rotateX: (mouseY.value - 0.5) * -5,
      duration: 0.7, ease: 'power2.out', transformPerspective: 1000, overwrite: 'auto',
    })
  }
}

function onMouseLeave() {
  isHovering.value = false
  ;[orb1, orb2, orb3, orb4, orb5].forEach((o) => {
    if (o.value) gsap.to(o.value, { x: 0, y: 0, duration: 1.5, ease: 'elastic.out(1, 0.5)', overwrite: 'auto' })
  })
  if (cardRef.value) {
    gsap.to(cardRef.value, { rotateY: 0, rotateX: 0, duration: 1.2, ease: 'elastic.out(1, 0.6)', overwrite: 'auto' })
  }
}

function onCaptchaSuccess() { captchaPassed.value = true }

async function handleLogin() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (!captchaPassed.value) { ElMessage.warning('请先完成滑块验证'); return }
  loading.value = true
  if (btnRef.value) gsap.to(btnRef.value.$el || btnRef.value, { scale: 0.96, duration: 0.15, ease: 'power2.in' })
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    // Success burst: card scales up with glow, then navigate
    if (cardRef.value) {
      gsap.to(cardRef.value, {
        scale: 1.04,
        boxShadow: '0 0 80px rgba(99,102,241,0.4), 0 20px 60px rgba(99,102,241,0.2)',
        duration: 0.5,
        ease: 'expo.out',
        onComplete: () => {
          router.push('/dashboard')
        },
      })
    } else {
      router.push('/dashboard')
    }
  } catch {
    ElMessage.error('用户名或密码错误')
    captchaPassed.value = false
    captchaRef.value?.reset()
    // Enhanced shake: card shakes
    if (cardRef.value) {
      gsap.to(cardRef.value, {
        x: [-6, 6, -4, 4, -2, 2, 0],
        duration: 0.5,
        ease: 'power2.inOut',
      })
    }
    if (btnRef.value) {
      const btn = btnRef.value.$el || btnRef.value
      gsap.to(btn, { scale: 1, duration: 0.3, ease: 'elastic.out(1, 0.5)', clearProps: 'all' })
    }
  } finally { loading.value = false }
}

// ========== Particles ==========
interface Particle { x: number; y: number; vx: number; vy: number; r: number; alpha: number; hue: number }
let animId = 0; let particles: Particle[] = []; let ctx: CanvasRenderingContext2D | null = null; let cw = 0; let ch = 0

function initParticles() {
  const c = particleCanvas.value
  if (!c) return
  ctx = c.getContext('2d')
  resize()
  particles = Array.from({ length: 60 }, () => ({
    x: Math.random() * cw, y: Math.random() * ch,
    vx: (Math.random() - 0.5) * 0.35, vy: (Math.random() - 0.5) * 0.35,
    r: Math.random() * 2.5 + 1.2, alpha: Math.random() * 0.5 + 0.25,
    hue: [240, 260, 280, 40, 320][Math.floor(Math.random() * 5)],
  }))
  animate()
}

function resize() {
  const c = particleCanvas.value
  if (!c) return
  const dpr = window.devicePixelRatio || 1
  cw = window.innerWidth; ch = window.innerHeight
  c.width = cw * dpr; c.height = ch * dpr
  c.style.width = cw + 'px'; c.style.height = ch + 'px'
  ctx?.setTransform(dpr, 0, 0, dpr, 0, 0)
}

function animate() {
  if (!ctx) return
  ctx.clearRect(0, 0, cw, ch)
  for (let i = 0; i < particles.length; i++) {
    const p = particles[i]
    p.x += p.vx; p.y += p.vy
    if (p.x < 0) p.x = cw; if (p.x > cw) p.x = 0
    if (p.y < 0) p.y = ch; if (p.y > ch) p.y = 0

    if (isHovering.value) {
      const mx = mouseX.value * cw, my = mouseY.value * ch
      const dx = mx - p.x, dy = my - p.y
      if (Math.sqrt(dx * dx + dy * dy) < 200) {
        p.vx += dx * 0.0001; p.vy += dy * 0.0001
        p.vx *= 0.985; p.vy *= 0.985
      }
    }

    // Glow dot
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
    ctx.fillStyle = `hsla(${p.hue}, 80%, 65%, ${p.alpha})`
    ctx.fill()
    ctx.beginPath()
    ctx.arc(p.x, p.y, p.r * 2.5, 0, Math.PI * 2)
    ctx.fillStyle = `hsla(${p.hue}, 80%, 65%, ${p.alpha * 0.15})`
    ctx.fill()

    // Connections
    for (let j = i + 1; j < particles.length; j++) {
      const q = particles[j]
      const dx = p.x - q.x, dy = p.y - q.y
      const dist = Math.sqrt(dx * dx + dy * dy)
      if (dist < 110) {
        ctx.beginPath(); ctx.moveTo(p.x, p.y); ctx.lineTo(q.x, q.y)
        ctx.strokeStyle = `hsla(250, 70%, 60%, ${0.06 * (1 - dist / 110)})`
        ctx.lineWidth = 0.5; ctx.stroke()
      }
    }
  }
  animId = requestAnimationFrame(animate)
}

window.addEventListener('resize', resize)

onMounted(() => {
  initParticles()

  // Shield particles
  const { init: initShield } = useParticleShield(shieldCanvas, { orbitRadius: 260 })
  initShield()

  // Enhanced Lissajous orb drift
  ;[orb1, orb2, orb3, orb4, orb5].forEach((orb, i) => {
    if (!orb.value) return
    const phases = [
      { xA: 60, yA: 45, xF: 1.3, yF: 1.7 },
      { xA: 50, yA: 40, xF: 1.5, yF: 1.3 },
      { xA: 40, yA: 55, xF: 1.7, yF: 1.1 },
      { xA: 45, yA: 50, xF: 1.1, yF: 1.6 },
      { xA: 55, yA: 35, xF: 1.6, yF: 1.4 },
    ][i]
    const duration = 6 + i * 1.2

    const tl = gsap.timeline({ repeat: -1, yoyo: true })
    tl.to(orb.value, {
      x: phases.xA,
      y: phases.yA,
      scale: 0.9 + Math.random() * 0.4,
      duration: duration * phases.xF,
      ease: 'sine.inOut',
    })
    tl.to(orb.value, {
      x: -phases.xA * 0.7,
      y: -phases.yA * 0.6,
      scale: 0.9 + Math.random() * 0.4,
      duration: duration * phases.yF,
      ease: 'sine.inOut',
    })
  })

  // Card
  if (cardRef.value) {
    gsap.fromTo(cardRef.value, { opacity: 0, y: 40, scale: 0.92 }, { opacity: 1, y: 0, scale: 1, duration: 0.9, ease: 'elastic.out(1, 0.65)', delay: 0.15 })
  }

  // Logo
  if (logoRef.value) {
    gsap.fromTo(logoRef.value, { opacity: 0, scale: 0.3, rotate: -15 }, { opacity: 1, scale: 1, rotate: 0, duration: 0.8, ease: 'back.out(3)', delay: 0.4 })
  }

  // Header
  if (headerRef.value) {
    const children = headerRef.value.children
    gsap.fromTo(children, { opacity: 0, y: 16 }, { opacity: 1, y: 0, duration: 0.5, stagger: 0.08, ease: 'power2.out', delay: 0.6 })
  }

  // Form
  const fields = document.querySelectorAll('.form-field')
  gsap.fromTo(fields, { opacity: 0, y: 20 }, { opacity: 1, y: 0, duration: 0.4, stagger: 0.1, ease: 'cubic-bezier(0.76, 0, 0.24, 1)', delay: 0.95 })

  // Footer
  if (footerRef.value) {
    gsap.fromTo(footerRef.value, { opacity: 0 }, { opacity: 1, duration: 0.5, delay: 1.35 })
  }
})

onBeforeUnmount(() => {
  cancelAnimationFrame(animId)
  window.removeEventListener('resize', resize)
})
</script>

<style scoped>
/* ==========================================
   Container — bright, vibrant
   ========================================== */
.login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(160deg, #F8F9FF 0%, #EEF2FF 30%, #F5F3FF 60%, #FAF5FF 100%);
  position: relative;
  overflow: hidden;
  cursor: default;
}

.particle-canvas {
  position: absolute; inset: 0; z-index: 0; pointer-events: none;
}

.shield-canvas {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  opacity: 0.8;
}

/* ==========================================
   Vibrant Orbs — big saturated color blobs
   ========================================== */
.ambient-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
  filter: blur(100px);
  will-change: transform;
}

.orb--1 {
  width: 650px; height: 650px;
  top: -220px; left: -180px;
  background: rgba(99, 102, 241, 0.22);
}

.orb--2 {
  width: 500px; height: 500px;
  bottom: -200px; right: -120px;
  background: rgba(139, 92, 246, 0.20);
}

.orb--3 {
  width: 380px; height: 380px;
  top: 25%; right: -80px;
  background: rgba(99, 102, 241, 0.15);
}

.orb--4 {
  width: 320px; height: 320px;
  bottom: 25%; left: -100px;
  background: rgba(245, 158, 11, 0.12);
}

.orb--5 {
  width: 280px; height: 280px;
  top: 55%; left: 45%;
  background: rgba(236, 72, 153, 0.10);
}

/* ===== Dot grid ===== */
.grid-overlay {
  position: absolute; inset: 0; pointer-events: none; z-index: 0;
  background-image: radial-gradient(circle, rgba(99, 102, 241, 0.08) 1px, transparent 1px);
  background-size: 36px 36px;
  mask-image: radial-gradient(ellipse at center, black 25%, transparent 70%);
}

/* ==========================================
   Glass Card
   ========================================== */
.login-card {
  width: 420px;
  position: relative;
  z-index: 1;
  transform-style: preserve-3d;
  will-change: transform;
}

.card-inner {
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(24px) saturate(2.0);
  -webkit-backdrop-filter: blur(24px) saturate(2.0);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: var(--radius-2xl);
  padding: 48px 48px 40px;
  position: relative;
  overflow: hidden;
  box-shadow:
    0 0 0 1px rgba(99, 102, 241, 0.08),
    0 4px 24px rgba(99, 102, 241, 0.08),
    0 12px 48px rgba(0, 0, 0, 0.06),
    0 0 80px rgba(99, 102, 241, 0.06);
}

/* Top shine */
.card-shine {
  position: absolute;
  top: 0; left: 0; right: 0; height: 1px;
  background: linear-gradient(90deg,
    transparent 0%, rgba(99, 102, 241, 0.5) 20%,
    rgba(139, 92, 246, 0.5) 80%, transparent 100%);
  z-index: 2; pointer-events: none;
}

/* ==========================================
   Header
   ========================================== */
.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.login-logo {
  margin: 0 auto 20px;
  display: flex;
  justify-content: center;
}

.logo-diamond {
  width: 76px; height: 76px;
  position: relative;
}

/* Pulsing glow ring around logo */
.logo-diamond::after {
  content: '';
  position: absolute;
  inset: -10px;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #6366F1, #7C3AED, #A78BFA, #6366F1);
  opacity: 0.3;
  filter: blur(10px);
  animation: logoSpin 4s linear infinite;
}

.logo-diamond::before {
  content: '';
  position: absolute;
  inset: -14px;
  border-radius: 50%;
  border: 2px solid rgba(99, 102, 241, 0.15);
  animation: ringPulse 3s ease-in-out infinite;
  z-index: -1;
}

@keyframes ringPulse {
  0%, 100% { transform: scale(0.9); opacity: 0.3; }
  50%      { transform: scale(1.15); opacity: 0.6; }
}

@keyframes logoSpin {
  to { transform: rotate(360deg); }
}

.logo-diamond svg {
  width: 76px; height: 76px;
  position: relative;
  z-index: 1;
  filter: drop-shadow(0 6px 20px rgba(99, 102, 241, 0.35));
}

/* Title */
.title-text {
  font-size: 28px;
  font-weight: 800;
  margin: 0 0 6px;
  letter-spacing: -0.02em;
  background: linear-gradient(135deg, #4F46E5 0%, #6366F1 40%, #7C3AED 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle-text {
  font-size: 14px;
  color: #A1A1AA;
  margin: 0;
  font-weight: 400;
}

/* ==========================================
   Form
   ========================================== */
.remember-text {
  color: #71717A;
  font-size: 13px;
}

/* ==========================================
   Login Button — bold gradient + glow
   ========================================== */
.login-btn {
  width: 100%;
  height: 50px;
  font-weight: 700;
  font-size: 16px;
  letter-spacing: 0.10em;
  border-radius: 14px !important;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #4F46E5 0%, #6366F1 40%, #7C3AED 100%) !important;
  border: none !important;
  color: #fff !important;
  box-shadow:
    0 0 24px rgba(99, 102, 241, 0.4),
    0 0 50px rgba(139, 92, 246, 0.18),
    0 4px 20px rgba(79, 70, 229, 0.25) !important;
}

/* Shine sweep */
.login-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(105deg,
    transparent 30%, rgba(255,255,255,0.25) 50%, transparent 70%);
  transform: translateX(-120%) skewX(-20deg);
}

.login-btn:hover::before {
  animation: btnSweep 0.7s ease-out;
}

.login-btn:hover {
  box-shadow:
    0 0 35px rgba(99, 102, 241, 0.55),
    0 0 70px rgba(139, 92, 246, 0.30),
    0 6px 24px rgba(79, 70, 229, 0.35) !important;
  transform: translateY(-2px);
}

.login-btn:active {
  transform: scale(0.97);
}

@keyframes btnSweep {
  from { transform: translateX(-120%) skewX(-20deg); }
  to   { transform: translateX(120%) skewX(-20deg); }
}

/* Loading dots */
.btn-loading {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.loading-dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: white;
  animation: dotBounce 1.4s ease-in-out infinite both;
}
.loading-dot:nth-child(1) { animation-delay: 0s; }
.loading-dot:nth-child(2) { animation-delay: 0.2s; }
.loading-dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotBounce {
  0%, 80%, 100% { transform: scale(0); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

/* ===== Footer ===== */
.login-footer {
  margin-top: 32px;
  font-size: 12px;
  color: #A1A1AA;
  z-index: 1;
  letter-spacing: 0.04em;
}

/* Input circuit glow on focus */
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.2),
              0 0 20px rgba(99, 102, 241, 0.1),
              inset 0 0 20px rgba(99, 102, 241, 0.03) !important;
  transition: box-shadow 0.4s var(--ease-liquid);
}

/* ===== Reduced Motion ===== */
@media (prefers-reduced-motion: reduce) {
  .ambient-orb { animation: none !important; }
  .loading-dot { animation: none !important; opacity: 0.7; }
  .logo-diamond::after, .logo-diamond::before { animation: none !important; }
  .particle-canvas { display: none; }
  .login-card { transform: none !important; }
  .login-btn::before { display: none; }
}
</style>
