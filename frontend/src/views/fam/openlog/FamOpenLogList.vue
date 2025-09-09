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
                :disabled-date="disabledDate"
                class="query-group-cust"
                v-model="queryParam.createTime_end"
              ></j-date>
            </a-form-item>
          </a-col>
          <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="User Name">
              <a-input placeholder="Enter User Name" v-model="queryParam.userName"></a-input>
            </a-form-item>
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Device">
              <JSelectDev :buttons="false" returnId v-model="queryParam.devId"></JSelectDev>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="Recognition Type">
                <j-dict-select-tag
                  placeholder="Select Recognition Type"
                  v-model="queryParam.openType"
                  dictCode="open_type"
                />
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="User Type">
                <j-dict-select-tag
                  placeholder="Select User Type"
                  v-model="queryParam.personType"
                  dictCode="person_type"
                />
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

    <!-- Button Area -->
    <div class="table-operator">
      <a-button type="primary" icon="download" @click="handleExportXls('fam_open_log')">Export</a-button>
      <!-- Advanced Search Area -->
      <!--
        <j-super-query :fieldList="superFieldList" ref="superQueryModal" @handleSuperQuery="handleSuperQuery"></j-super-query>
      -->
    </div>

    <!-- Table Area - Begin -->
    <div>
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

    <fam-open-log-modal ref="modalForm" @ok="modalFormOk"></fam-open-log-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import FamOpenLogModal from './modules/FamOpenLogModal'
import JSelectDev from '@comp/jeecgbiz/JSelectDev'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
// 时区设置
import moment from 'moment-timezone'
const DefaultTimeZone = moment.tz.guess()

export default {
  name: 'FamOpenLogList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    FamOpenLogModal,
    JSelectDev
  },
  data() {
    return {
      description: 'fam_open_log management page',
      // Table Header
      columns: [
        {
          title: 'Recognition Device',
          align: 'center',
          dataIndex: 'devName'
        },
        {
          title: 'Recognition Type',
          align: 'center',
          dataIndex: 'openType_dictText'
        },
        {
          title: 'User Name',
          align: 'center',
          dataIndex: 'userName'
        },
        {
          title: 'User Type',
          align: 'center',
          dataIndex: 'personType_dictText'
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
          title: 'Actions',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/openlog/famOpenLog/list',
        delete: '/openlog/famOpenLog/delete',
        deleteBatch: '/openlog/famOpenLog/deleteBatch',
        exportXlsUrl: '/openlog/famOpenLog/exportXls',
        importExcelUrl: 'openlog/famOpenLog/importExcel'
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
    disabledDate(current) {
      // Only allow selecting dates before today
      return current && current >= new Date().setHours(23, 59, 59, 59)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'devId', text: 'Recognition Device', dictCode: '' })
      fieldList.push({ type: 'string', value: 'openType', text: 'Recognition Type', dictCode: 'open_type' })
      fieldList.push({ type: 'string', value: 'userId', text: 'User ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'userName', text: 'User Name', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deptId', text: 'Department ID', dictCode: '' })
      fieldList.push({ type: 'string', value: 'deptName', text: 'Department Name', dictCode: '' })
      fieldList.push({ type: 'int', value: 'personType', text: 'User Type', dictCode: 'person_type' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>

