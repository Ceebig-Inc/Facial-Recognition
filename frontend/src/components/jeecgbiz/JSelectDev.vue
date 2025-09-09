<template>
  <j-select-biz-component :width="1000" v-bind="configs" v-on="$listeners" />
</template>

<script>
import JSelectBizComponent from './JSelectBizComponent'

export default {
  name: 'JSelectPosition',
  components: { JSelectBizComponent },
  props: ['value'],
  data() {
    return {
      settings: {
        name: 'Device',
        displayKey: 'name',
        returnKeys: ['id', 'sn'],
        listUrl: '/dev/famDev/list',
        queryParamCode: 'name',
        queryParamText: 'Device Name',
        columns: [
          { title: 'Device Name', dataIndex: 'name', align: 'center', width: '40%', widthRight: '70%' },
          { title: 'Device Type', dataIndex: 'type_dictText', align: 'center', width: '20%' },
          { title: 'SN', dataIndex: 'sn', align: 'center', width: '40%' }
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