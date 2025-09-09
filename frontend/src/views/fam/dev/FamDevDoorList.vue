<template>
  <a-card :bordered="false">
    <!-- Search Area -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Name">
              <a-input placeholder="Please enter name" v-model="queryParam.name"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Brand">
              <j-search-select-tag
                placeholder="Please select brand"
                v-model="queryParam.brandId"
                dict="fam_brand,name,id"
              />
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="Type">
                <j-dict-select-tag placeholder="Please select type" v-model="queryParam.type" dictCode="dev_type" />
              </a-form-item>
            </a-col> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="SN">
                <a-input placeholder="Please enter SN" v-model="queryParam.sn"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="Status">
                <j-dict-select-tag
                  placeholder="Please select status"
                  v-model="queryParam.status"
                  dictCode="dev_status_code"
                />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">Search</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">Reset</a-button>
              <a-button type="primary" @click="goSystemSetting" icon="edit" style="margin-left: 8px">Network</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? 'Collapse' : 'Expand' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- Search Area-END -->

    <!-- Action Button Area -->

    <!-- Table Area-Begin -->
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
        <span slot="status" slot-scope="text, record, index">
          <a-tag color="red" v-if="text == 0">Offline</a-tag>
          <a-tag color="#87d068" v-if="text == 1">Online</a-tag>
          <a-tag color="gray" v-if="text == 2">Unknown</a-tag>
        </span>
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text, record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No image</span>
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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No file</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            Download
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="goCfgPage(record)">Configure</a>
          <a-divider type="vertical" />
          <a @click="goTimezone(record)">Timezones</a>
          <a-divider type="vertical" />
          <a @click="handleEdit(record)">Edit</a>
          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">More <a-icon type="down"/></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">Details</a>
              </a-menu-item>
              <!-- <a-menu-item>
                <a-popconfirm title="Are you sure to unbind?" @confirm="() => handleDelete(record.id)">
                  <a>Unbind</a>
                </a-popconfirm>
              </a-menu-item> -->
            </a-menu>
          </a-dropdown>
        </span>
      </a-table>
    </div>

    <fam-dev-modal ref="modalForm" @ok="modalFormOk"></fam-dev-modal>
    <fam-dev-cfg-mse675c-modal ref="modalCfgForm" @ok="modalFormOk"></fam-dev-cfg-mse675c-modal>
    <fam-timezones-drawer ref="modalTimezoneForm" @ok="modalFormOk"></fam-timezones-drawer>
    <fam-dev-connect-mse675c-modal ref="modalConnectForm" @ok="modalFormOk"></fam-dev-connect-mse675c-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import FamDevModal from './modules/FamDevModal'
import FamTimezonesDrawer from './timezones/FamTimezonesDrawer'
import FamDevCfgMse675cModal from './config/DevCfgMse675c/FamDevCfgMse675cDrawer'
import FamDevConnectMse675cModal from './connect/DevConnectMse675c/FamDevConnectMse675cDrawer'

export default {
  name: 'FamDevList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    FamDevModal,
    FamTimezonesDrawer,
    FamDevCfgMse675cModal,
    FamDevConnectMse675cModal
  },
  data() {
    return {
      description: 'fam_dev management page',
      // Table Header
      columns: [
        {
          title: 'Name',
          align: 'center',
          dataIndex: 'name'
        },
        {
          title: 'Brand',
          align: 'center',
          dataIndex: 'brandId_dictText'
        },
        {
          title: 'Type',
          align: 'center',
          dataIndex: 'type_dictText'
        },
        {
          title: 'Access Type',
          align: 'center',
          dataIndex: 'entryExitType_dictText'
        },
        {
          title: 'SN',
          align: 'center',
          dataIndex: 'sn'
        },
        {
          title: 'Status',
          align: 'center',
          dataIndex: 'status',
          scopedSlots: { customRender: 'status' }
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
        list: '/dev/famDev/list?type=1&isOnline=1',
        delete: '/dev/famDev/delete',
        deleteBatch: '/dev/famDev/deleteBatch',
        exportXlsUrl: '/dev/famDev/exportXls',
        importExcelUrl: 'dev/famDev/importExcel'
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
      fieldList.push({ type: 'string', value: 'name', text: 'Name', dictCode: '' })
      fieldList.push({
        type: 'sel_search',
        value: 'brandId',
        text: 'Brand',
        dictTable: 'fam_brand',
        dictText: 'name',
        dictCode: 'id'
      })
      fieldList.push({ type: 'string', value: 'type', text: 'Type', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sn', text: 'Serial Number', dictCode: '' })
      fieldList.push({ type: 'int', value: 'capacity', text: 'Capacity', dictCode: '' })
      fieldList.push({ type: 'string', value: 'location', text: 'Location', dictCode: '' })
      fieldList.push({ type: 'string', value: 'status', text: 'Status', dictCode: 'dev_status_code' })
      this.superFieldList = fieldList
    },
    goCfgPage(record) {
      console.log('Current device', record)
      if (record.type === '1') {
        if (record.status != '1') {
          this.$message.warning(`Device not online`)
          return
        }
        this.$refs.modalCfgForm.edit(record)
        this.$refs.modalCfgForm.title = 'Configure Device'
      } else {
        this.$message.warning(`Unsupported device type`)
      }
    },
    goTimezone(record) {
      if (record.type === '1') {
        if (record.status != '1') {
          this.$message.warning(`Device not online`)
          return
        }
        this.$refs.modalTimezoneForm.edit(record)
        this.$refs.modalTimezoneForm.title = 'Timezones'
      } else {
        this.$message.warning(`Unsupported device type`)
      }
    },
    goSystemSetting() {
      this.$refs.modalConnectForm.edit()
      this.$refs.modalConnectForm.title = 'Network Settings'
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>

