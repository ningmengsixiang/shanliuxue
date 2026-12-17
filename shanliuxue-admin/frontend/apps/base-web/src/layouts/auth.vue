<script lang="ts" setup>
import { computed } from 'vue';

import { preferences } from '@vben/preferences';

const appName = computed(() => preferences.app.name);
const logo = computed(() => preferences.logo.source);
const copyright = computed(
  () =>
    `Copyright © ${preferences.copyright.date} ${preferences.copyright.companyName}`,
);
</script>

<template>
  <div class="base-auth">
    <!-- 品牌介绍区 -->
    <aside class="base-auth__aside">
      <span class="base-auth__glow base-auth__glow--gold"></span>
      <span class="base-auth__glow base-auth__glow--rose"></span>
      <span class="base-auth__rings"></span>

      <header class="base-auth__brand">
        <span class="base-auth__brand-logo">
          <img :alt="appName" :src="logo" />
        </span>
        <span class="base-auth__brand-name">{{ appName }}</span>
      </header>

      <div class="base-auth__hero">
        <div class="base-auth__art">
          <span class="base-auth__art-halo"></span>
          <div class="base-auth__art-tile">
            <img alt="" src="/home/logo.png" />
          </div>
          <span class="hero-chip hero-chip--left">
            <i></i>
            电光黄 · 轻新波普
          </span>
          <span class="hero-chip hero-chip--right">
            <i></i>
            院校 · 留学 · 陪伴
          </span>
        </div>

        <p class="hero-eyebrow">SHANLIUXUE · OPERATIONS</p>
        <h1 class="hero-title">
          闪留学
          <span>运营管理端</span>
        </h1>
        <p class="hero-desc">
          面向运营、审核、财务与内容团队的一站式后台，
          让院校内容、留学服务与交易履约更高效、更清晰。
        </p>
        <ul class="hero-tags">
          <li>院校内容</li>
          <li>审核认证</li>
          <li>交易财务</li>
          <li>数据看板</li>
        </ul>
      </div>

      <footer class="base-auth__aside-footer">高能明快 · 轻新波普</footer>
    </aside>

    <!-- 登录表单区 -->
    <main class="base-auth__panel">
      <span class="base-auth__panel-ring"></span>

      <div class="base-auth__mobile-brand">
        <img :alt="appName" :src="logo" />
        <span>{{ appName }}</span>
      </div>

      <section class="base-auth__card">
        <RouterView v-slot="{ Component, route }">
          <Transition appear mode="out-in" name="base-auth-slide">
            <KeepAlive :include="['Login']">
              <component :is="Component" :key="route.fullPath" />
            </KeepAlive>
          </Transition>
        </RouterView>
      </section>

      <footer class="base-auth__panel-footer">{{ copyright }}</footer>
    </main>
  </div>
</template>

<style scoped>
.base-auth {
  display: flex;
  min-height: 100vh;
  background: #fff;
}

/* ------------------------------ 品牌介绍区 ------------------------------ */
.base-auth__aside {
  position: relative;
  display: flex;
  flex-direction: column;
  width: 56%;
  min-height: 100vh;
  padding: 32px 48px 28px;
  overflow: hidden;
  color: #fff;
  background:
    radial-gradient(
      120% 90% at 88% 4%,
      rgb(255 242 2 / 22%) 0%,
      transparent 46%
    ),
    linear-gradient(
      158deg,
      #000 0%,
      #111 24%,
      #1a1a1a 52%,
      #2a2400 78%,
      #3d3500 100%
    );
}

.base-auth__glow {
  position: absolute;
  pointer-events: none;
  border-radius: 50%;
  filter: blur(80px);
}

.base-auth__glow--gold {
  top: -160px;
  right: -120px;
  width: 480px;
  height: 480px;
  background: rgb(255 242 2 / 18%);
}

.base-auth__glow--rose {
  bottom: -220px;
  left: -180px;
  width: 560px;
  height: 560px;
  background: rgb(255 242 2 / 10%);
}

.base-auth__rings {
  position: absolute;
  right: -140px;
  bottom: -220px;
  width: 620px;
  height: 620px;
  pointer-events: none;
  border: 1px solid rgb(255 242 2 / 26%);
  border-radius: 50%;
  box-shadow:
    0 0 0 80px rgb(255 242 2 / 9%),
    0 0 0 160px rgb(255 242 2 / 5%),
    0 0 0 240px rgb(255 242 2 / 3%);
}

.base-auth__brand {
  position: relative;
  z-index: 2;
  display: flex;
  gap: 12px;
  align-items: center;
}

.base-auth__brand-logo {
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  padding: 4px;
  background: rgb(255 255 255 / 94%);
  border-radius: 14px;
  box-shadow: 0 8px 20px rgb(0 0 0 / 28%);
}

.base-auth__brand-logo img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
}

.base-auth__brand-name {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 0.04em;
  text-shadow: 0 1px 2px rgb(0 0 0 / 30%);
}

.base-auth__hero {
  position: relative;
  z-index: 2;
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: clamp(12px, 2.6vh, 30px) 0;
  text-align: center;
}

.base-auth__art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: clamp(240px, 34vh, 360px);
  aspect-ratio: 1;
  margin-bottom: clamp(18px, 3vh, 30px);
}

.base-auth__art-halo {
  position: absolute;
  inset: -14%;
  background: radial-gradient(
    circle at 50% 45%,
    rgb(255 242 2 / 28%) 0%,
    rgb(255 242 2 / 14%) 42%,
    transparent 68%
  );
  filter: blur(10px);
  animation: base-halo-pulse 5s ease-in-out infinite;
}

.base-auth__art-tile {
  position: relative;
  display: grid;
  place-items: center;
  width: 62%;
  aspect-ratio: 1;
  padding: 9%;
  background: linear-gradient(
    150deg,
    rgb(255 255 255 / 16%),
    rgb(255 255 255 / 6%)
  );
  border: 1px solid rgb(255 255 255 / 34%);
  border-radius: 30%;
  box-shadow:
    0 30px 60px rgb(0 0 0 / 42%),
    inset 0 1px 0 rgb(255 255 255 / 28%);
  backdrop-filter: blur(8px);
  animation: base-art-float 7s ease-in-out infinite;
}

.base-auth__art-tile img {
  display: block;
  width: 100%;
  border-radius: 26%;
  box-shadow: 0 10px 24px rgb(0 0 0 / 30%);
}

.hero-chip {
  position: absolute;
  display: inline-flex;
  gap: 6px;
  align-items: center;
  padding: 7px 12px;
  font-size: 12px;
  color: rgb(255 255 255 / 92%);
  white-space: nowrap;
  background: rgb(26 26 26 / 58%);
  border: 1px solid rgb(255 255 255 / 22%);
  border-radius: 999px;
  box-shadow: 0 8px 20px rgb(0 0 0 / 25%);
  backdrop-filter: blur(10px);
}

.hero-chip i {
  width: 6px;
  height: 6px;
  background: var(--base-gold-300);
  border-radius: 50%;
  box-shadow: 0 0 8px rgb(255 242 2 / 90%);
}

.hero-chip--left {
  top: 12%;
  left: -7%;
}

.hero-chip--right {
  right: -8%;
  bottom: 14%;
}

.hero-eyebrow {
  margin: 0 0 12px;
  font-size: 12px;
  color: rgb(255 242 2 / 92%);
  letter-spacing: 0.18em;
}

.hero-title {
  margin: 0;
  font-size: clamp(26px, 3.1vh, 34px);
  font-weight: 700;
  line-height: 1.32;
  color: #fff;
  letter-spacing: 0.04em;
}

.hero-title span {
  display: block;
  color: #fff6a8;
}

.hero-desc {
  max-width: 540px;
  margin: 14px 0 0;
  font-size: 13.5px;
  line-height: 1.8;
  color: rgb(255 255 255 / 70%);
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 10px;
  justify-content: center;
  padding: 0;
  margin: 18px 0 0;
  list-style: none;
}

.hero-tags li {
  padding: 6px 14px;
  font-size: 12px;
  color: rgb(255 255 255 / 84%);
  background: rgb(255 255 255 / 8%);
  border: 1px solid rgb(255 255 255 / 16%);
  border-radius: 999px;
}

.base-auth__aside-footer {
  position: relative;
  z-index: 2;
  font-size: 12px;
  color: rgb(255 255 255 / 42%);
  text-align: center;
  letter-spacing: 0.14em;
}

/* ------------------------------ 登录表单区 ------------------------------ */
.base-auth__panel {
  position: relative;
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 48px 32px 64px;
  overflow: hidden;
  background:
    radial-gradient(760px 520px at 84% -12%, rgb(0 0 0 / 14%), transparent 62%),
    radial-gradient(
      560px 440px at -12% 110%,
      rgb(255 242 2 / 16%),
      transparent 62%
    ),
    linear-gradient(180deg, #fff 0%, #fffdf0 100%);
}

.base-auth__panel::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background-image: radial-gradient(rgb(0 0 0 / 6%) 1px, transparent 1.2px);
  background-size: 22px 22px;
  opacity: 0.55;
  mask-image: radial-gradient(ellipse at 50% 42%, #000 28%, transparent 74%);
}

.base-auth__panel-ring {
  position: absolute;
  top: -170px;
  right: -150px;
  width: 430px;
  height: 430px;
  pointer-events: none;
  border: 1px solid rgb(0 0 0 / 12%);
  border-radius: 50%;
  box-shadow:
    0 0 0 64px rgb(0 0 0 / 4%),
    0 0 0 128px rgb(255 242 2 / 3%);
}

.base-auth__card {
  position: relative;
  z-index: 1;
  width: min(420px, 100%);
  padding: 36px 36px 30px;
  background: rgb(255 255 255 / 90%);
  border: 1px solid rgb(255 255 255 / 95%);
  border-radius: 26px;
  box-shadow:
    0 28px 60px rgb(0 0 0 / 12%),
    0 4px 14px rgb(0 0 0 / 6%);
  backdrop-filter: blur(14px);
}

.base-auth__mobile-brand {
  position: relative;
  z-index: 1;
  display: none;
}

.base-auth__panel-footer {
  position: absolute;
  bottom: 20px;
  padding: 0 16px;
  font-size: 12px;
  color: var(--base-muted);
  text-align: center;
}

/* 表单细节:输入框、主按钮、记住账号 */
.base-auth__card :deep(input:not([type='checkbox'])) {
  height: 44px;
  padding: 0 14px;
  font-size: 14px;
  background: #faf8f0;
  border-color: #ece8d4;
  border-radius: 12px;
  transition:
    border-color 0.2s ease,
    box-shadow 0.2s ease,
    background-color 0.2s ease;
}

.base-auth__card :deep(input:not([type='checkbox']):focus-visible) {
  background: #fff;
  border-color: var(--base-primary-400);
  box-shadow: 0 0 0 3px rgb(0 0 0 / 12%);
}

.base-auth__card :deep(input::placeholder) {
  color: #a8a3ad;
}

.base-auth__card :deep(button[aria-label='login']) {
  height: 46px;
  margin-top: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 0.18em;
  background: linear-gradient(
    135deg,
    var(--base-primary-500) 0%,
    var(--base-primary-700) 100%
  );
  border-radius: 12px;
  box-shadow: 0 12px 26px rgb(0 0 0 / 30%);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    filter 0.2s ease;
}

.base-auth__card :deep(button[aria-label='login']:not(:disabled):hover) {
  background: linear-gradient(
    135deg,
    var(--base-primary-500) 0%,
    var(--base-primary-700) 100%
  );
  box-shadow: 0 16px 32px rgb(0 0 0 / 38%);
  filter: brightness(1.04);
  transform: translateY(-1px);
}

.base-auth__card :deep(.text-muted-foreground) {
  font-size: 13px;
}

/* ------------------------------ 动效与响应式 ------------------------------ */
@keyframes base-art-float {
  0%,
  100% {
    transform: translateY(0);
  }

  50% {
    transform: translateY(-8px);
  }
}

@keyframes base-halo-pulse {
  0%,
  100% {
    opacity: 0.85;
    transform: scale(1);
  }

  50% {
    opacity: 1;
    transform: scale(1.06);
  }
}

.base-auth-slide-enter-active,
.base-auth-slide-leave-active {
  transition:
    opacity 0.28s ease,
    transform 0.28s ease;
}

.base-auth-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.base-auth-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (width <= 1023.98px) {
  .base-auth__aside {
    display: none;
  }

  .base-auth__panel {
    padding: 32px 20px 60px;
  }

  .base-auth__mobile-brand {
    display: flex;
    gap: 10px;
    align-items: center;
    margin-bottom: 22px;
  }

  .base-auth__mobile-brand img {
    width: 40px;
    height: 40px;
    padding: 2px;
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 8px 20px rgb(0 0 0 / 16%);
  }

  .base-auth__mobile-brand span {
    font-size: 16px;
    font-weight: 600;
    color: var(--base-primary-800);
  }

  .base-auth__card {
    padding: 28px 22px 24px;
    border-radius: 22px;
    box-shadow: 0 18px 48px rgb(0 0 0 / 12%);
  }
}

@media (prefers-reduced-motion: reduce) {
  .base-auth__art-tile,
  .base-auth__art-halo {
    animation: none;
  }

  .base-auth-slide-enter-active,
  .base-auth-slide-leave-active {
    transition: none;
  }
}
</style>
