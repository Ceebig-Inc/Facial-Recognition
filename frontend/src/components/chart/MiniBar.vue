<template>
  <div :style="{ 'width': width == null ? 'auto' : width + 'px' }">
    <!-- 调整 padding 为 [10, 20, 30, 40]，减少多余的空白区域 -->
    <v-chart :forceFit="width == null" :height="height" :data="dataSource" padding="0">
      <v-tooltip />
      <!-- 设置 size 来调整柱子的宽度，比如 40 像素 -->
      <v-bar position="x*total" />
    </v-chart>
  </div>
</template>

<script>

export default {
  name: 'MiniBar',
  props: {
    dataSource: {
      type: Array,
      default: () => []
    },
    width: {
      type: Number,
      default: null
    },
    height: {
      type: Number,
      default: 200
    }
  }
}
</script>

<style lang="less" scoped>
.v-chart {
  margin: 20px 0;
}
</style>
