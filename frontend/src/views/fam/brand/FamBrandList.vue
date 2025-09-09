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
            <a-form-item label="Platform Type">
              <j-dict-select-tag placeholder="Please select platform type" v-model="queryParam.platformType"
                dictCode="platform_type" />
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">Search</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">Reset</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">Add</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('fam_brand')">Export</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">Import</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query :fieldList="superFieldList" ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />Delete</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> Batch Operation <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> Selected <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a>
        <a style="margin-left: 24px" @click="onClearSelected">Clear</a>
      </div>

      <a-table ref="table" size="middle" :scroll="{ x: true }" bordered rowKey="id" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text,record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No Image</span>
          <img v-else :src="getImgView(text)" :preview="record.id" height="25px" alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">No File</span>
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
                <a @click="handleDetail(record)">Detail</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="Are you sure to delete this record?" @confirm="() => handleDelete(record.id)">
                  <a>Delete</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <fam-brand-modal ref="modalForm" @ok="modalFormOk"></fam-brand-modal>
  </a-card>
</template>

<script>

import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import FamBrandModal from './modules/FamBrandModal'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'

export default {
  name: 'FamBrandList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    FamBrandModal
  },
  data() {
    return {
      description: 'fam_brand管理页面',
      // 表头
      columns: [
        {
          title: 'Name',
          align: "center",
          dataIndex: 'name'
        },
        {
          title: 'Platform Type',
          align: "center",
          dataIndex: 'platformType_dictText'
        },
        {
          title: 'Platform URL',
          align: "center",
          dataIndex: 'platformUrl'
        },
        {
          title: 'Actions',
          dataIndex: 'action',
          align: "center",
          fixed: "right",
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: "/brand/famBrand/list",
        delete: "/brand/famBrand/delete",
        deleteBatch: "/brand/famBrand/deleteBatch",
        exportXlsUrl: "/brand/famBrand/exportXls",
        importExcelUrl: "brand/famBrand/importExcel",

      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  created() {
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
      fieldList.push({ type: 'date', value: 'updateTime', text: 'Update Time' })
      fieldList.push({ type: 'string', value: 'logoUri', text: 'Brand URL', dictCode: '' })
      fieldList.push({ type: 'string', value: 'description', text: 'Description', dictCode: '' })
      fieldList.push({ type: 'int', value: 'platformType', text: 'Platform Type', dictCode: 'platform_type' })
      fieldList.push({ type: 'string', value: 'platformUrl', text: 'Platform URL', dictCode: '' })
      fieldList.push({ type: 'string', value: 'platformAppid', text: 'Platform Appid', dictCode: '' })
      fieldList.push({ type: 'string', value: 'platformAppkey', text: 'Platform Appkey', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>