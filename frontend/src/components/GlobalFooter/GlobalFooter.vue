<template>
  <div class="footer">
    <div class="links">
      <a href="https://github.com/19920625lsg/spring-boot-online-exam" target="_blank">代码仓</a>
      <a href="https://19920625lsg.github.io" target="_blank">关于我</a>
      <a href="mailto:liangshanguang2@gmail.com">联系我</a>
    </div>
    <div class="copyright">
      Copyright <a-icon type="copyright" /> 2020-2026 <span>Liang Shan Guang</span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'GlobalFooter',
  data () {
    return {}
  }
}
</script>

<style lang="less" scoped>
.footer {
  padding: 0 16px; margin: 24px 0; text-align: center;
  .links { margin-bottom: 8px;
    a { color: var(--text-secondary, #64748b); transition: all 0.3s ease;
      &:hover { color: var(--primary, #6366f1); }
      &:not(:last-child) { margin-right: 40px; }
    }
  }
  .copyright { color: var(--text-tertiary, #94a3b8); font-size: 14px;
    span { font-weight: 500; }
  }
}
</style>
