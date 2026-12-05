<template>
  <router-view />
</template>

<style>
/* Global overrides for a cleaner admin look */
body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "PingFang SC", "Microsoft YaHei", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* Custom scrollbar for main area */
.layout-main::-webkit-scrollbar { width: 6px; }
.layout-main::-webkit-scrollbar-track { background: transparent; }
.layout-main::-webkit-scrollbar-thumb { background: #ddd; border-radius: 3px; }
.layout-main::-webkit-scrollbar-thumb:hover { background: #ccc; }

/* Pagination styling */
.el-pagination.is-background .el-pager li:not(.is-disabled).is-active {
  background: linear-gradient(135deg, #00b894, #55efc4);
}
.el-pagination.is-background .el-pager li:hover { color: #00b894; }

/* Tag refinements */
.el-tag { font-weight: 500; }

/* Button refinements */
.el-button--primary {
  --el-button-primary-bg-color: #00b894;
  --el-button-primary-border-color: #00b894;
}
.el-button--primary:hover {
  --el-button-primary-hover-bg-color: #00a381;
  --el-button-primary-hover-border-color: #00a381;
}

/* Dialog refinements */
.el-overlay-dialog { display: flex; align-items: center; justify-content: center; }

/* Select dropdown refinement */
.el-select-dropdown { border-radius: 10px; }
.el-select-dropdown__item.selected { color: #00b894; font-weight: 600; }

/* Switch refinement */
.el-switch.is-checked .el-switch__core { border-color: #00b894; background-color: #00b894; }
</style>