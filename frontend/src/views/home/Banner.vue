<template>
  <div class="banner-wrapper">
    <div class="banner-title-wrapper">
      <h1>Online Exam</h1>
      <p><span>基于 SpringBoot + Vue 技术栈开发的智能在线考试系统</span></p>
      <div class="button-wrapper">
        <a href="https://github.com/19920625lsg">
          <a-button type="primary" ghost>预览</a-button>
        </a>
        <a @click="$router.push({ name: 'docs' })">
          <a-button type="primary" style="margin: 0 16px;">开始使用</a-button>
        </a>
      </div>
    </div>
    <div class="banner-image-wrapper">
      <a-carousel arrows autoplay>
        <div v-for="i in 5" :key="i">
          <img :src="`/home/cover${i}.jpg`" style="height: 280px; border-radius: 16px; object-fit: cover;"/>
        </div>
      </a-carousel>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Banner'
}
</script>

<style lang="less">
  @import "home";
</style>
