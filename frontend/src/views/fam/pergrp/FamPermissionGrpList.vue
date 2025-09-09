<template>
  <a-card :bordered="false">
    <!-- Search Area -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Permission Group Name">
              <a-input placeholder="Please enter the permission group name" v-model="queryParam.name"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Daily Access Type">
              <j-dict-select-tag placeholder="Please select the daily access type" v-model="queryParam.groupType"
                dictCode="grp_normal_type" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="10" :lg="11" :md="12" :sm="24">
              <a-form-item label="Expire Date">
                <j-date placeholder="Please select start date" class="query-group-cust"
                  v-model="queryParam.expiryTime_begin"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date placeholder="Please select end date" class="query-group-cust"
                  v-model="queryParam.expiryTime_end"></j-date>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">Search</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">Reset</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? 'Collapse' : 'Expand' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- Search Area - END -->

    <!-- Action Buttons Area -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">Add New</a-button>
      <!-- Export and Import Buttons -->
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('fam_permission_grp')">Export</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">Import</a-button>
      </a-upload> -->
    </div>

    <!-- Table Area -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> Selected <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a> items
        <a style="margin-left: 24px" @click="onClearSelected">Clear</a>
      </div>

      <a-table ref="table" size="middle" :scroll="{ x: true }" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text,record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No image</span>
          <img v-else :src="getImgView(text)" :preview="record.id" height="25px" alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No file</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            Download
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">Edit</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">More <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">Details</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="Are you sure to delete?" @confirm="() => handleDelete(record.id)">
                  <a>Delete</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <fam-permission-grp-modal ref="modalForm" @ok="modalFormOk"></fam-permission-grp-modal>
  </a-card>
</template>


<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import FamPermissionGrpModal from './modules/FamPermissionGrpModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'FamPermissionGrpList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    FamPermissionGrpModal
  },
  data() {
    return {
      description: 'fam_permission_grp管理页面',
      // 表头
      columns: [
        {
          title: 'Name', // 权限组名称
          align: "center",
          dataIndex: 'name'
        },
        {
          title: 'Expire Date', // 有效期
          align: "center",
          dataIndex: 'expiryTime',
          customRender: (text, record) => {
            let color = '#000000A6'; // 默认颜色
            let now = new Date();
            // 设置当前日期的小时、分钟和秒为0，以便只比较日期部分
            now.setHours(0, 0, 0, 0);
            text = !text ? "" : (text.length > 10 ? text.substr(0, 10) : text); // 处理文本

            if (!!text) {
              let expiryDate = new Date(text); // 将expiryTime转换为日期对象
              // 设置expiryDate的时间部分为00:00:00
              expiryDate.setHours(0, 0, 0, 0);
              if (expiryDate < now) {
                color = 'red'; // 如果已过期，则设置字体为红色
              }
            }
            return {
              children: text,
              attrs: {
                style: `color: ${color}`, // 设置文本颜色
                align: 'center' // 设置对齐方式
              },
            };
          },

        },
        {
          title: 'Daily Access Type', // 日常通行方式
          align: "center",
          dataIndex: 'groupType_dictText'
        },
        {
          title: 'Daily Access Days', // 日常通行周期
          align: "center",
          dataIndex: 'groupWeekDays_dictText'
        },
        {
          title: 'Daily Access Time Period', // 日常通行时段
          align: "center",
          dataIndex: 'groupPeriodList',
          customRender: (text) => (text ? this.fmtTimeList(text) : '-')
        },
        // {
        //   title:'Holiday Passage Type', // 节假日通行方式
        //   align:"center",
        //   dataIndex: 'holidayType_dictText'
        // },
        // {
        //   title:'Holiday Passage Time Period', // 节假日通行时段
        //   align:"center",
        //   dataIndex: 'holidayPeriodList',
        //   customRender: (text) => (text?this.fmtTimeList(text):'-')
        // },
        {
          title: 'Default Group', // 默认组
          align: "center",
          dataIndex: 'systemDefault',
          customRender: (text) => (text ? filterMultiDictText(this.dictOptions['systemDefault'], text) : ''),
        },
        {
          title: 'Actions', // 操作
          dataIndex: 'action',
          align: "center",
          fixed: "right",
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],

      url: {
        list: "/pergrp/famPermissionGrp/list",
        delete: "/pergrp/famPermissionGrp/delete",
        deleteBatch: "/pergrp/famPermissionGrp/deleteBatch",
        exportXlsUrl: "/pergrp/famPermissionGrp/exportXls",
        importExcelUrl: "pergrp/famPermissionGrp/importExcel",

      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  created() {
    this.$set(this.dictOptions, 'systemDefault', [{ text: 'Yes', value: 'Y' }, { text: 'No', value: 'N' }])
    this.getSuperFieldList();
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
    },
  },
  methods: {
    initDictConfig() {
    },
    getSuperFieldList() {
      let fieldList = [];
      fieldList.push({ type: 'string', value: 'name', text: 'Name', dictCode: '' })
      fieldList.push({ type: 'date', value: 'expiryTime', text: 'Expire Date' })
      fieldList.push({ type: 'int', value: 'groupType', text: 'Daily Access Type', dictCode: 'grp_normal_type' })
      fieldList.push({ type: 'string', value: 'groupWeekDays', text: 'Daily Access Days', dictCode: 'week_day' })
      fieldList.push({ type: 'string', value: 'groupPeriodList', text: 'Daily Access Time Period', dictCode: '' })
      // fieldList.push({type:'int',value:'holidayType',text:'节假日通行方式',dictCode:'grp_holiday_type'})
      // fieldList.push({type:'string',value:'holidayPeriodList',text:'节假日通行时段',dictCode:''})
      fieldList.push({ type: 'switch', value: 'systemDefault', text: 'Default Group' })
      this.superFieldList = fieldList
    },
    fmtTimeList(text) {
      if (text) {
        let arr = JSON.parse(text)
        let newfmt = ''
        for (let index = 0; index < arr.length; index++) {
          let e = arr[index];
          if (index != 0) {
            newfmt = newfmt + '，'
          }
          newfmt = newfmt + e.st + '~' + e.et
        }
        return newfmt
      }
      return ""
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
