<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="Name">
              <a-input placeholder="Please enter name" v-model="queryParam.name"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="ID Number">
              <a-input placeholder="Please enter ID number" v-model="queryParam.idnum"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="Phone Number">
                <a-input placeholder="Please enter phone number" v-model="queryParam.phone"></a-input>
              </a-form-item>
            </a-col>
            <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="人员来源">
                <j-dict-select-tag placeholder="请选择人员来源" v-model="queryParam.source"
                  dictCode="nonstaff_personnel_source" />
              </a-form-item>
            </a-col> -->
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
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">Add New</a-button>
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('fam_person_external')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> Selected
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a> items
        <a style="margin-left: 24px" @click="onClearSelected">Clear</a>
      </div>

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
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template slot="avatarSlot" slot-scope="text, record">
          <div class="anty-img-wrap">
            <a-avatar shape="square" :src="getAvatarView(record.faceUri)" icon="user" />
          </div>
        </template>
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
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            Download
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleQRCode(record)">QR Code</a>

          <a-divider type="vertical" />
          <a @click="handleEdit(record)">Edit</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">More <a-icon type="down"/></a>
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

    <fam-person-external-modal ref="modalForm" @ok="modalFormOk"></fam-person-external-modal>
    <fam-q-r-code-modal ref="qrCodeModal"></fam-q-r-code-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import FamPersonExternalModal from './modules/FamPersonExternalModal'
import FamQRCodeModal from './modules/FamQRCodeModal'
import { getFileAccessHttpUrl } from '@/api/manage'

export default {
  name: 'FamPersonExternalList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    FamPersonExternalModal,
    FamQRCodeModal
  },
  data() {
    return {
      description: 'fam_person_external管理页面',
      // 表头
      columns: [
        {
          title: 'Name',
          align: 'center',
          dataIndex: 'name'
        },
        {
          title: 'Face',
          align: 'center',
          dataIndex: 'faceUri',
          scopedSlots: { customRender: 'avatarSlot' }
        },
        {
          title: 'Email',
          align: 'center',
          dataIndex: 'email'
        },
        {
          title: 'Phone',
          align: 'center',
          width: 150, // 稍微增加宽度以适应格式化后的电话号码
          dataIndex: 'phone',
          customRender: text => {
            // 如果 phone 为空或不符合 10 位数字，直接返回原始值
            if (!text || text.length !== 10 || !/^\d+$/.test(text)) {
              return text
            }
            // 格式化电话号码为 (xxx) xxx-xxxx
            return `(${text.slice(0, 3)}) ${text.slice(3, 6)}-${text.slice(6)}`
          }
        },
        // {
        //   title: 'Personnel Source',
        //   align: "center",
        //   dataIndex: 'source_dictText'
        // },
        {
          title: 'Actions',
          dataIndex: 'action',
          align: 'center',
          width: 220,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/personexternal/famPersonExternal/list',
        delete: '/personexternal/famPersonExternal/delete',
        deleteBatch: '/personexternal/famPersonExternal/deleteBatch',
        exportXlsUrl: '/personexternal/famPersonExternal/exportXls',
        importExcelUrl: 'personexternal/famPersonExternal/importExcel'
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
    getAvatarView: function (avatar) {
      return getFileAccessHttpUrl(avatar)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'name', text: 'Name', dictCode: '' })
      fieldList.push({ type: 'string', value: 'idnum', text: 'ID Number', dictCode: '' })
      fieldList.push({ type: 'string', value: 'phone', text: 'Phone Number', dictCode: '' })
      fieldList.push({ type: 'string', value: 'orgName', text: 'Organization Name', dictCode: '' })
      fieldList.push({ type: 'string', value: 'industry', text: 'Industry', dictCode: '' })
      fieldList.push({ type: 'string', value: 'post', text: 'Positon', dictCode: '' })
      fieldList.push({ type: 'string', value: 'email', text: 'Email', dictCode: '' })
      fieldList.push({ type: 'int', value: 'source', text: 'Personnel Source', dictCode: 'nonstaff_personnel_source' })
      fieldList.push({ type: 'string', value: 'faceUri', text: 'Face', dictCode: '' })
      fieldList.push({ type: 'string', value: 'remark', text: 'Remark', dictCode: '' })
      this.superFieldList = fieldList
    },
    handleQRCode(record) {
      this.$refs.qrCodeModal.open(record)
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
