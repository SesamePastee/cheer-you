<script>
export default {
  onLaunch: function () { console.log('App Launch') }
}
</script>
<style lang="scss">
@import "./uni_modules/uview-ui/index.scss";

/* 风格全局变量 */
page {
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  color: #222;
}

/* 统一红色主题 */
.primary-color { color: #ff2442; }
.primary-bg { background: #ff2442; }
</style>