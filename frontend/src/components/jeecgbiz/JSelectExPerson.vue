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
        name: 'Vistor',
        displayKey: 'name',
        returnKeys: ['id', "name"],
        listUrl: '/personexternal/famPersonExternal/list',
        queryParamCode: 'name',
        queryParamText: 'Name',
        columns: [
          { title: 'Name', dataIndex: 'name', align: 'center', width: '50%', widthRight: '70%' },
          { title: 'Phone', dataIndex: 'phone', align: 'center', width: '50%' },
          // { title: 'Source', dataIndex: 'source_dictText', align: 'center', width: '35%' },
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