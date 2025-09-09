<template>
  <!-- Parameters defined here cannot be overridden externally to prevent issues -->
  <j-select-biz-component :value="value" :ellipsisLength="25" :listUrl="url.list" :columns="columns" v-on="$listeners"
    v-bind="attrs" />
</template>

<script>
import JDate from '@comp/jeecg/JDate'
import JSelectBizComponent from './JSelectBizComponent'

export default {
  name: 'JSelectMultiUser',
  components: { JDate, JSelectBizComponent },
  props: {
    value: null, // any type
    queryConfig: {
      type: Array,
      default: () => []
    },
  },
  data() {
    return {
      url: { list: '/sys/user/list' },
      columns: [
        { title: 'Name', align: 'center', width: '25%', widthRight: '70%', dataIndex: 'realname' },
        { title: 'Account', align: 'center', width: '25%', dataIndex: 'username' },
        { title: 'Phone', align: 'center', width: '20%', dataIndex: 'phone' },
        { title: 'Birthday', align: 'center', width: '20%', dataIndex: 'birthday' }
      ],
      // Parameters defined here can be overridden externally for more flexible and customizable component usage
      default: {
        name: 'User',
        width: 1200,
        displayKey: 'realname',
        returnKeys: ['id', 'username'],
        queryParamCode: 'username',
        queryParamText: 'account',
      },
      // Multi-condition query configuration
      queryConfigDefault: [
        {
          key: 'sex',
          label: 'Gender',
          // If dictCode is included, it will display as a dropdown
          dictCode: 'sex',
        },
        {
          key: 'birthday',
          label: 'Birthday',
          placeholder: 'Please select date of birth',
          // If you want to use a locally registered component, you must use an arrow function
          customRender: ({ key, queryParam, options }) => {
            return <j-date {...options} vModel={queryParam[key]} style="width:180px;" />
          },
        },
      ],
    }
  },
  computed: {
    attrs() {
      return Object.assign(this.default, this.$attrs, {
        queryConfig: this.queryConfigDefault.concat(this.queryConfig)
      })
    }
  }
}
</script>

<style lang="less" scoped></style>
