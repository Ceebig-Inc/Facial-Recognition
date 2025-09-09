<template>
  <div class="fam-time-picker">
    <div v-for="(item, idx) in timeList" :key="idx">
      <a-time-picker v-model="item.st" format="HH:mm" valueFormat="HH:mm" />
      <span>-</span>
      <a-time-picker v-model="item.et" format="HH:mm" valueFormat="HH:mm" />
      <span class="del-btn" @click="del(idx)">×</span>
    </div>
    <a-button type="primary" @click="add" v-if="timeList.length < 3">
      Add New ({{ timeList.length }}/3)
    </a-button>
  </div>
</template>
<script>
import moment from 'moment'

export default {
  name: 'FamTimePicker',

  props: {
    value: {
      type: String,
      default: null,
      required: false
    }
  },
  data() {
    return {
      timeList: [{ st: "00:00", et: "23:59" }]
    }
  },
  watch: {
    timeList: {
      deep: true,
      immediate: true,
      handler() {
        this.$emit('input', JSON.stringify(this.timeList))
      }
    }
  },
  created() {
    if (this.value) {
      this.timeList = JSON.parse(this.value)
    }
  },
  methods: {
    moment,
    add() {
      this.timeList.push({ st: "00:00", et: "23:59" })
    },
    del(idx) {
      this.timeList.splice(idx, 1);
    }
  }
}
</script>
<style lang="less" scoped>
.fam-time-picker {
  .del-btn {
    color: #f0562f;
    margin: 0 8px;
    cursor: pointer;
  }

}
</style>