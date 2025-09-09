<template>
  <j-select-biz-component :width="1000" v-bind="configs" v-on="$listeners" pageType="device" />
</template>

<script>
import JSelectBizComponent from './JSelectBizComponent'

export default {
  name: 'JSelectPrGrp',
  components: { JSelectBizComponent },
  props: ['value'],
  data() {
    return {
      settings: {
        name: 'Device Permission Group',
        displayKey: 'name',
        returnKeys: ['id', 'name'],
        listUrl: '/pergrp/famPermissionGrp/list',
        queryParamCode: 'name',
        queryParamText: 'Device Name',
        columns: [
          { title: 'Permission Group Name', dataIndex: 'name', align: 'center', width: '30%', widthRight: '70%' },
          { title: 'Open Cycle', dataIndex: 'groupWeekDays_dictText', align: 'center', width: '40%' },
          { title: 'Open Time', dataIndex: 'groupType_dictText', align: 'center', width: '30%' },
        ]
      }
    }
  },
  computed: {
    configs() {
      return Object.assign({ value: this.value }, this.settings, this.$attrs)
    }
  }
}
</script>

<style lang="less" scoped></style>