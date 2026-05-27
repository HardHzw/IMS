import { onMounted, onBeforeUnmount, ref, type Ref } from 'vue'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'

gsap.registerPlugin(ScrollTrigger)

/** Easing presets used across the system */
export const Ease = {
  liquid: 'cubic-bezier(0.76, 0, 0.24, 1)',
  spring: 'elastic.out(1, 0.6)',
  springSoft: 'elastic.out(1, 0.4)',
  back: 'back.out(1.5)',
  editorial: 'expo.out',
  snap: 'cubic-bezier(0.65, 0, 0.35, 1)',
} as const

/* ===== Existing composables (enhanced defaults) ===== */

export function useStaggerList(containerRef: Ref<HTMLElement | null>, selector: string, options?: {
  stagger?: number
  from?: gsap.TweenVars
  scrollTrigger?: boolean
  scrollTriggerStart?: string
}) {
  let tl: gsap.core.Timeline | null = null

  onMounted(() => {
    const el = containerRef.value
    if (!el) return
    const items = el.querySelectorAll(selector)
    if (items.length === 0) return

    const fromVars: gsap.TweenVars = {
      opacity: 0,
      y: 20,
      scale: 0.96,
      duration: 0.6,
      ease: Ease.liquid,
      ...options?.from,
    }

    if (options?.scrollTrigger) {
      tl = gsap.timeline({
        scrollTrigger: {
          trigger: el,
          start: options.scrollTriggerStart ?? 'top 85%',
          toggleActions: 'play none none none',
        },
      })
      tl.from(items, { ...fromVars, stagger: options?.stagger ?? 0.06 })
    } else {
      tl = gsap.timeline()
      tl.from(items, { ...fromVars, stagger: options?.stagger ?? 0.06 })
    }
  })

  onBeforeUnmount(() => {
    tl?.kill()
  })
}

export function useCountUp(targetRef: Ref<HTMLElement | null>, options?: {
  duration?: number
  prefix?: string
  suffix?: string
  scrollTrigger?: boolean
}) {
  const displayValue = ref('')
  let obj = { val: 0 }

  function animate(to: number) {
    obj = { val: 0 }
    const dur = options?.duration ?? 1.0
    const targetEl = targetRef.value
    const tl = gsap.timeline()

    if (options?.scrollTrigger && targetEl) {
      tl.to(obj, {
        val: to,
        duration: dur,
        ease: Ease.back,
        scrollTrigger: {
          trigger: targetEl,
          start: 'top 90%',
          toggleActions: 'play none none none',
        },
        onUpdate: () => {
          displayValue.value = `${options?.prefix ?? ''}${Math.round(obj.val)}${options?.suffix ?? ''}`
        },
      })
    } else {
      tl.to(obj, {
        val: to,
        duration: dur,
        ease: Ease.back,
        onUpdate: () => {
          displayValue.value = `${options?.prefix ?? ''}${Math.round(obj.val)}${options?.suffix ?? ''}`
        },
      })
    }
  }

  onBeforeUnmount(() => {
    gsap.killTweensOf(obj)
  })

  return { displayValue, animate }
}

export function useScrollReveal(elRef: Ref<HTMLElement | null>, options?: {
  from?: gsap.TweenVars
  start?: string
}) {
  let st: ScrollTrigger | null = null

  onMounted(() => {
    const el = elRef.value
    if (!el) return

    st = ScrollTrigger.create({
      trigger: el,
      start: options?.start ?? 'top 85%',
      toggleActions: 'play none none none',
      onEnter: () => {
        gsap.fromTo(el,
          { opacity: 0, y: 30, filter: 'blur(4px)', ...options?.from },
          { opacity: 1, y: 0, filter: 'blur(0)', duration: 0.7, ease: Ease.liquid },
        )
      },
    })
  })

  onBeforeUnmount(() => {
    st?.kill()
  })
}

export function useCardTilt(cardRef: Ref<HTMLElement | null>, options?: {
  maxTilt?: number
  speed?: number
  perspective?: number
}) {
  let enterTween: gsap.core.Tween | null = null
  let leaveTween: gsap.core.Tween | null = null

  function onMouseMove(e: MouseEvent) {
    const card = cardRef.value
    if (!card) return
    const rect = card.getBoundingClientRect()
    const x = (e.clientX - rect.left) / rect.width - 0.5
    const y = (e.clientY - rect.top) / rect.height - 0.5
    const maxT = options?.maxTilt ?? 12

    gsap.to(card, {
      rotateY: x * maxT,
      rotateX: -y * maxT,
      duration: options?.speed ?? 0.4,
      ease: 'power2.out',
      transformPerspective: options?.perspective ?? 1000,
    })
  }

  function onMouseEnter() {
    const card = cardRef.value
    if (!card) return
    enterTween = gsap.to(card, {
      scale: 1.03,
      duration: 0.3,
      ease: 'power2.out',
      boxShadow: '0 16px 48px rgba(0,0,0,0.08), 0 0 0 1px rgba(99,102,241,0.12)',
    })
  }

  function onMouseLeave() {
    const card = cardRef.value
    if (!card) return
    enterTween?.kill()
    leaveTween = gsap.to(card, {
      rotateY: 0,
      rotateX: 0,
      scale: 1,
      duration: 0.7,
      ease: Ease.spring,
      boxShadow: '',
    })
  }

  onBeforeUnmount(() => {
    enterTween?.kill()
    leaveTween?.kill()
  })

  return { onMouseMove, onMouseEnter, onMouseLeave }
}

export function usePageEnter(containerRef: Ref<HTMLElement | null>, options?: {
  selector?: string
  stagger?: number
  from?: gsap.TweenVars
}) {
  let tl: gsap.core.Timeline | null = null

  onMounted(() => {
    const el = containerRef.value
    if (!el) return
    const targets = el.querySelectorAll(options?.selector ?? '[data-animate]')
    if (targets.length === 0) return

    tl = gsap.timeline()
    tl.from(targets, {
      opacity: 0,
      y: 24,
      scale: 0.97,
      duration: 0.55,
      stagger: options?.stagger ?? 0.08,
      ease: Ease.editorial,
      ...options?.from,
    })
  })

  onBeforeUnmount(() => {
    tl?.kill()
  })
}

export function useSpringReveal(elRef: Ref<HTMLElement | null>, options?: {
  delay?: number
}) {
  onMounted(() => {
    const el = elRef.value
    if (!el) return
    gsap.fromTo(el,
      { opacity: 0, scale: 0.88, y: 20 },
      {
        opacity: 1,
        scale: 1,
        y: 0,
        duration: 0.8,
        delay: options?.delay ?? 0,
        ease: Ease.spring,
      },
    )
  })
}

export function usePulse(elRef: Ref<HTMLElement | null>, options?: {
  scale?: number
  duration?: number
  repeat?: number
}) {
  let tween: gsap.core.Tween | null = null

  onMounted(() => {
    const el = elRef.value
    if (!el) return
    tween = gsap.to(el, {
      scale: options?.scale ?? 1.04,
      duration: options?.duration ?? 0.6,
      repeat: options?.repeat ?? -1,
      yoyo: true,
      ease: 'sine.inOut',
    })
  })

  onBeforeUnmount(() => {
    tween?.kill()
  })
}

/* ===== L2 Liquid Composables ===== */

/** Liquid staggered list — items flow in with blur dissolve */
export function useLiquidList(containerRef: Ref<HTMLElement | null>, selector: string, options?: {
  stagger?: number
  fromY?: number
  scrollTrigger?: boolean
}) {
  let tl: gsap.core.Timeline | null = null

  onMounted(() => {
    const el = containerRef.value
    if (!el) return
    const items = el.querySelectorAll(selector)
    if (items.length === 0) return

    const fromVars: gsap.TweenVars = {
      opacity: 0,
      y: options?.fromY ?? 20,
      scale: 0.94,
      filter: 'blur(3px)',
      duration: 0.5,
      ease: Ease.liquid,
    }

    if (options?.scrollTrigger) {
      tl = gsap.timeline({
        scrollTrigger: {
          trigger: el,
          start: 'top 88%',
          toggleActions: 'play none none none',
        },
      })
      tl.from(items, { ...fromVars, stagger: options?.stagger ?? 0.04 })
    } else {
      tl = gsap.timeline()
      tl.from(items, { ...fromVars, stagger: options?.stagger ?? 0.04 })
    }
  })

  onBeforeUnmount(() => {
    tl?.kill()
  })
}

/** FLIP move — animate items to new positions after data change */
export function useFlipMove(containerRef: Ref<HTMLElement | null>, selector: string) {
  let positions: Map<Element, DOMRect> = new Map()

  function capture() {
    const el = containerRef.value
    if (!el) return
    positions = new Map()
    el.querySelectorAll(selector).forEach((item) => {
      positions.set(item, item.getBoundingClientRect())
    })
  }

  function animate() {
    const el = containerRef.value
    if (!el || positions.size === 0) return
    el.querySelectorAll(selector).forEach((item) => {
      const prev = positions.get(item)
      if (!prev) return
      const curr = item.getBoundingClientRect()
      const dx = prev.left - curr.left
      const dy = prev.top - curr.top
      if (dx === 0 && dy === 0) return
      gsap.fromTo(item,
        { x: dx, y: dy },
        { x: 0, y: 0, duration: 0.45, ease: Ease.liquid },
      )
    })
  }

  return { capture, animate }
}

/* ===== L4 Micro Composables ===== */

/** Ripple effect on click */
export function useRipple(elRef: Ref<HTMLElement | null>, color = 'rgba(99, 102, 241, 0.2)') {
  function createRipple(e: MouseEvent) {
    const el = elRef.value
    if (!el) return
    const rect = el.getBoundingClientRect()
    const size = Math.max(rect.width, rect.height) * 2
    const x = e.clientX - rect.left - size / 2
    const y = e.clientY - rect.top - size / 2

    const ripple = document.createElement('span')
    ripple.className = 'ripple-effect'
    ripple.style.width = ripple.style.height = `${size}px`
    ripple.style.left = `${x}px`
    ripple.style.top = `${y}px`
    ripple.style.background = color
    el.style.position = el.style.position || 'relative'
    el.style.overflow = 'hidden'
    el.appendChild(ripple)

    ripple.addEventListener('animationend', () => {
      ripple.remove()
    })
  }

  return { createRipple }
}

/** Enhanced 3D tilt with glow follow */
export function useEnhancedTilt(cardRef: Ref<HTMLElement | null>, glowRef: Ref<HTMLElement | null>, options?: {
  maxTilt?: number
  perspective?: number
}) {
  function onMouseMove(e: MouseEvent) {
    const card = cardRef.value
    const glow = glowRef.value
    if (!card) return
    const rect = card.getBoundingClientRect()
    const x = (e.clientX - rect.left) / rect.width - 0.5
    const y = (e.clientY - rect.top) / rect.height - 0.5
    const maxT = options?.maxTilt ?? 12

    gsap.to(card, {
      rotateY: x * maxT,
      rotateX: -y * maxT,
      duration: 0.4,
      ease: 'power2.out',
      transformPerspective: options?.perspective ?? 1000,
    })

    if (glow) {
      gsap.to(glow, {
        x: x * 60,
        y: y * 60,
        opacity: 1,
        duration: 0.4,
        ease: 'power2.out',
      })
    }
  }

  function onMouseLeave() {
    const card = cardRef.value
    const glow = glowRef.value
    if (!card) return
    gsap.to(card, {
      rotateY: 0,
      rotateX: 0,
      scale: 1,
      duration: 0.7,
      ease: Ease.spring,
    })
    if (glow) {
      gsap.to(glow, {
        x: 0,
        y: 0,
        opacity: 0,
        duration: 0.5,
        ease: 'power2.out',
      })
    }
  }

  function onMouseEnter() {
    const card = cardRef.value
    if (!card) return
    gsap.to(card, {
      scale: 1.02,
      duration: 0.3,
      ease: 'power2.out',
      boxShadow: '0 16px 48px rgba(0,0,0,0.08), 0 0 0 1px rgba(99,102,241,0.15)',
    })
  }

  return { onMouseMove, onMouseEnter, onMouseLeave }
}

/** Editorial sequence — title bar then staggered content blocks */
export function useEditorialSequence(containerRef: Ref<HTMLElement | null>, steps: {
  selector: string
  from?: gsap.TweenVars
  delay?: number
}[]) {
  let tl: gsap.core.Timeline | null = null

  onMounted(() => {
    const el = containerRef.value
    if (!el) return

    tl = gsap.timeline({ defaults: { ease: Ease.editorial } })

    steps.forEach((step) => {
      const targets = el.querySelectorAll(step.selector)
      if (targets.length === 0) return
      tl!.from(targets, {
        opacity: 0,
        y: 28,
        duration: 0.6,
        stagger: 0.08,
        ...step.from,
      }, step.delay ?? 0)
    })
  })

  onBeforeUnmount(() => {
    tl?.kill()
  })
}
