// App.vue
<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
}

body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9edf2 100%);
  background-attachment: fixed;
  color: #2c3e50;
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: #c1c9d2;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8b2bc;
}

/* Element Plus 全局样式覆盖 */
.el-card {
  border: none;
  border-radius: 20px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.04), 0 2px 4px rgba(0, 0, 0, 0.02);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.el-card:hover {
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

.el-button {
  border-radius: 10px;
  font-weight: 500;
  transition: all 0.2s ease;
  padding: 8px 18px;
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #7c8ef0 0%, #8859b5 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.el-button--danger {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border: none;
}

.el-button--danger:hover {
  background: linear-gradient(135deg, #f5a5ff 0%, #ff6b7e 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 87, 108, 0.3);
}

.el-button--text {
  color: #ffffff;
  font-weight: normal;
}

.el-button--text:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(0);
}

.el-table {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
}

.el-table th.el-table__cell {
  background-color: #f8fafc;
  color: #1e293b;
  font-weight: 600;
}

.el-table--striped .el-table__row--striped td.el-table__cell {
  background-color: #fafcff;
}

.el-dialog {
  border-radius: 24px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.12);
}

.el-dialog__header {
  border-bottom: 1px solid #eef2f6;
  padding: 20px 24px;
  margin-right: 0;
}

.el-dialog__title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.el-dialog__body {
  padding: 24px;
}

.el-dialog__footer {
  border-top: 1px solid #eef2f6;
  padding: 16px 24px;
}

.el-input__wrapper,
.el-textarea__inner,
.el-select .el-input__wrapper {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.2s ease;
}

.el-input__wrapper:hover,
.el-textarea__inner:hover {
  box-shadow: 0 0 0 1px #cbd5e1 inset;
}

.el-input__wrapper.is-focus,
.el-textarea__inner:focus {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2), 0 0 0 1px #667eea inset !important;
}

.el-tabs__header {
  margin-bottom: 24px;
  background: transparent;
}

.el-tabs__item {
  font-size: 15px;
  font-weight: 500;
  padding: 0 20px;
  color: #64748b;
}

.el-tabs__item.is-active {
  color: #667eea;
}

.el-tabs__active-bar {
  background: linear-gradient(90deg, #667eea, #764ba2);
  height: 3px;
  border-radius: 3px;
}

.el-tabs__nav-wrap::after {
  background-color: #e2e8f0;
}

.el-message {
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.el-message-box {
  border-radius: 24px;
  box-shadow: 0 20px 35px rgba(0, 0, 0, 0.15);
}

.el-divider__text {
  font-weight: 500;
  color: #64748b;
}
</style>