import { type Ref, onBeforeUnmount } from 'vue'

interface ShieldParticle {
  x: number
  y: number
  angle: number
  radius: number
  speed: number
  size: number
  alpha: number
  hue: number
}

/**
 * Creates a "shield ring" of particles orbiting around a center point.
 * Used on login page for the card's surrounding particle effect.
 */
export function useParticleShield(
  canvasRef: Ref<HTMLCanvasElement | null>,
  options?: {
    particleCount?: number
    orbitRadius?: number
    centerX?: number
    centerY?: number
  },
) {
  let animId = 0
  let ctx: CanvasRenderingContext2D | null = null
  let particles: ShieldParticle[] = []
  let cw = 0
  let ch = 0
  let time = 0

  function init() {
    const canvas = canvasRef.value
    if (!canvas) return
    ctx = canvas.getContext('2d')
    resize()
    const count = options?.particleCount ?? 40
    const orbitR = options?.orbitRadius ?? 220
    const cx = options?.centerX ?? cw / 2
    const cy = options?.centerY ?? ch / 2

    particles = Array.from({ length: count }, (_, i) => {
      const angle = (Math.PI * 2 * i) / count
      return {
        x: cx + Math.cos(angle) * orbitR,
        y: cy + Math.sin(angle) * orbitR,
        angle,
        radius: orbitR + (Math.random() - 0.5) * 30,
        speed: 0.3 + Math.random() * 0.4,
        size: 1.5 + Math.random() * 2,
        alpha: 0.3 + Math.random() * 0.4,
        hue: [250, 260, 270, 40, 320][Math.floor(Math.random() * 5)],
      }
    })
    animate()
  }

  function resize() {
    const canvas = canvasRef.value
    if (!canvas) return
    const dpr = window.devicePixelRatio || 1
    cw = canvas.offsetWidth
    ch = canvas.offsetHeight
    canvas.width = cw * dpr
    canvas.height = ch * dpr
    ctx?.setTransform(dpr, 0, 0, dpr, 0, 0)
  }

  function animate() {
    if (!ctx) return
    ctx.clearRect(0, 0, cw, ch)
    time += 0.008
    const cx = options?.centerX ?? cw / 2
    const cy = options?.centerY ?? ch / 2

    for (const p of particles) {
      p.angle += p.speed * 0.008
      const r = p.radius + Math.sin(time * 1.5 + p.angle) * 12
      p.x = cx + Math.cos(p.angle) * r
      p.y = cy + Math.sin(p.angle) * r

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.size, 0, Math.PI * 2)
      ctx.fillStyle = `hsla(${p.hue}, 80%, 65%, ${p.alpha})`
      ctx.fill()

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.size * 3, 0, Math.PI * 2)
      ctx.fillStyle = `hsla(${p.hue}, 80%, 65%, ${p.alpha * 0.12})`
      ctx.fill()
    }

    // Connect nearby particles
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const a = particles[i]
        const b = particles[j]
        const dx = a.x - b.x
        const dy = a.y - b.y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 80) {
          ctx.beginPath()
          ctx.moveTo(a.x, a.y)
          ctx.lineTo(b.x, b.y)
          ctx.strokeStyle = `hsla(250, 70%, 60%, ${0.08 * (1 - dist / 80)})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }

    animId = requestAnimationFrame(animate)
  }

  window.addEventListener('resize', resize)

  onBeforeUnmount(() => {
    cancelAnimationFrame(animId)
    window.removeEventListener('resize', resize)
  })

  return { init }
}
