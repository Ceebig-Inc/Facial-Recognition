<template>
  <a-card :bordered="false">
    <!-- Search Area -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="10" :lg="11" :md="12" :sm="24">
            <a-form-item label="Event Date">
              <j-date
                placeholder="Select Start Date"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                placeholder="Select End Date"
                class="query-group-cust"
                v-model="queryParam.createTime_end"
              ></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Administrator">
              <JSelectMultiUser :buttons="false" returnId v-model="queryParam.userId" />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="Device">
                <JSelectDev :buttons="false" returnId v-model="queryParam.devId"></JSelectDev>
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
    <!-- Search Area END -->

    <!-- Operation Buttons Area -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">Add New</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('fam_open_remote_log')">Export</a-button>
      <!-- <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">Import</a-button>
      </a-upload> -->
      <!-- Advanced Search Area -->
      <!--
        <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      -->
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />Delete</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> Batch Operation <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- Table Area Begin -->
    <div>
      <!-- <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> Selected <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a> items
        <a style="margin-left: 24px" @click="onClearSelected">Clear</a>
      </div> -->

      <a-table
        ref="table"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text, record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No Image</span>
          <img
            v-else
            :src="getImgView(text)"
            :preview="record.id"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No File</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            Download
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleDetail(record)">Details</a>
        </span>
      </a-table>
    </div>

    <fam-open-remote-log-modal ref="modalForm" @ok="modalFormOk"></fam-open-remote-log-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import FamOpenRemoteLogModal from './modules/FamOpenRemoteLogModal'
import JSelectDev from '@comp/jeecgbiz/JSelectDev'
import JSelectMultiple from '@/components/jeecg/JSelectMultiple'
// 时区设置
import moment from 'moment-timezone'
const DefaultTimeZone = moment.tz.guess()

export default {
  name: 'FamOpenRemoteLogList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    FamOpenRemoteLogModal,
    JSelectDev,
    JSelectMultiple
  },
  data() {
    return {
      description: 'fam_open_remote_log management page',
      // Table header
      columns: [
        {
          title: 'Administrator Account',
          align: 'center',
          dataIndex: 'account'
        },
        {
          title: 'Administrator Name',
          align: 'center',
          dataIndex: 'userName'
        },
        {
          title: 'Device',
          align: 'center',
          dataIndex: 'devName'
        },
        {
          title: 'Time',
          align: 'center',
          dataIndex: 'createTime',
          customRender: function(text) {
            return moment
              .utc(text)
              .tz(DefaultTimeZone)
              .format('YYYY-MM-DD HH:mm:ss')
          }
        },
        {
          title: 'Action',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/openremotelog/famOpenRemoteLog/list',
        delete: '/openremotelog/famOpenRemoteLog/delete',
        deleteBatch: '/openremotelog/famOpenRemoteLog/deleteBatch',
        exportXlsUrl: '/openremotelog/famOpenRemoteLog/exportXls',
        importExcelUrl: 'openremotelog/famOpenRemoteLog/importExcel'
      },
      dictOptions: {},
      superFieldList: []
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'createBy', text: 'Created By', dictCode: '' })
      fieldList.push({ type: 'date', value: 'createTime', text: 'Creation Date' })
      fieldList.push({ type: 'string', value: 'userId', text: 'User ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'userName', text: 'User Name', dictCode: '' })
      fieldList.push({ type: 'string', value: 'devId', text: 'Device ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'devName', text: 'Device Name', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>

