<template>
  <a-card :bordered="false">

    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">

          <a-col :span="6">
            <a-form-item label="Title">
              <a-input placeholder="Please enter title" v-model="queryParam.titile"></a-input>
            </a-form-item>
          </a-col>
          <!--<a-col :span="6">
            <a-form-item label="内容">
              <a-input placeholder="请输入内容" v-model="queryParam.msgContent"></a-input>
            </a-form-item>
          </a-col>-->

          <a-col :span="8">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">Search</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">Reset</a-button>
            </span>
          </a-col>

        </a-row>
      </a-form>
    </div>

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">Add</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('System Announcement')">Export</a-button>
      <!--      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">-->
      <!--        <a-button type="primary" icon="import">导入</a-button>-->
      <!--      </a-upload>-->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />
            Delete
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> Batch Operations
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> Selected <a style="font-weight: 600">{{
          selectedRowKeys.length }}</a>items
        <a style="margin-left: 24px" @click="onClearSelected">Clear</a>
      </div>

      <a-table ref="table" size="middle" bordered rowKey="id" :columns="columns" :dataSource="dataSource"
        :pagination="ipagination" :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" @change="handleTableChange">

        <span slot="action" slot-scope="text, record">
          <a v-if="record.sendStatus == 0" @click="handleEdit(record)">Edit</a>

          <a-divider type="vertical" v-if="record.sendStatus == 0" />
          <a-dropdown>
            <a class="ant-dropdown-link">More <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item v-if="record.sendStatus != 1">
                <a-popconfirm title="Are you sure to delete?" @confirm="() => handleDelete(record.id)">
                  <a>Delete</a>
                </a-popconfirm>
              </a-menu-item>
              <a-menu-item v-if="record.sendStatus == 0">
                <a-popconfirm title="Are you sure to publish?" @confirm="() => releaseData(record.id)">
                  <a>Publish</a>
                </a-popconfirm>
              </a-menu-item>
              <a-menu-item v-if="record.sendStatus == 1">
                <a-popconfirm title="Are you sure to revoke?" @confirm="() => reovkeData(record.id)">
                  <a>Revoke</a>
                </a-popconfirm>
              </a-menu-item>
              <a-menu-item>
                <a @click="handleDetail(record)">View</a>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>
    <!-- table区域-end -->

    <!-- 表单区域 -->
    <sysAnnouncement-modal ref="modalForm" @ok="modalFormOk"></sysAnnouncement-modal>
    <!-- 查看详情 -->
    <j-modal class="detail-modal" title="View Details" :visible.sync="detailModal.visible" :top="50" :width="600"
      switchFullscreen :footer="null">
      <iframe v-if="detailModal.url" class="detail-iframe" :src="detailModal.url" />
    </j-modal>

  </a-card>
</template>

<script>
import SysAnnouncementModal from './modules/SysAnnouncementModal'
import { doReleaseData, doReovkeData } from '@/api/api'
import { getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { ACCESS_TOKEN } from '@/store/mutation-types'

export default {
  name: "SysAnnouncementList",
  mixins: [JeecgListMixin],
  components: {
    SysAnnouncementModal
  },
  data() {
    return {
      description: 'System Announcement Management Page',
      // 查询条件
      queryParam: {},
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: "center",
          customRender: function (t, r, index) {
            return parseInt(index) + 1;
          }
        },

        {
          title: 'Title',
          align: "center",
          dataIndex: 'titile'
        },
        {
          title: 'Message Type',
          align: "center",
          dataIndex: 'msgCategory',
          customRender: function (text) {
            if (text == '1') {
              return "Notice";
            } else if (text == "2") {
              return "System Message";
            } else {
              return text;
            }
          }
        },
        /*{
          title: '开始时间',
          align: "center",
          dataIndex: 'startTime'
        },
        {
          title: '结束时间',
          align: "center",
          dataIndex: 'endTime'
        },*/
        {
          title: 'Sender',
          align: "center",
          dataIndex: 'sender'
        },
        {
          title: 'Priority',
          align: "center",
          dataIndex: 'priority',
          customRender: function (text) {
            if (text == 'L') {
              return "Low";
            } else if (text == "M") {
              return "Medium";
            } else if (text == "H") {
              return "High";
            } else {
              return text;
            }
          }
        },
        {
          title: 'Announcement Target',
          align: "center",
          dataIndex: 'msgType',
          customRender: function (text) {
            if (text == 'USER') {
              return "Specified User";
            } else if (text == "ALL") {
              return "All Users";
            } else {
              return text;
            }
          }
        },
        {
          title: 'Publishing Status',
          align: "center",
          dataIndex: 'sendStatus',
          customRender: function (text) {
            if (text == 0) {
              return "Unpublished";
            } else if (text == 1) {
              return "Published";
            } else if (text == 2) {
              return "Revoked";
            } else {
              return text;
            }
          }
        },
        {
          title: 'Publishing Time',
          align: "center",
          dataIndex: 'sendTime'
        },
        {
          title: 'Revocation Time',
          align: "center",
          dataIndex: 'cancelTime'
        },
        /*{
              title: '删除状态（0，正常，1已删除）',
              align:"center",
              dataIndex: 'delFlag'
            },*/
        {
          title: 'Action',
          dataIndex: 'action',
          align: "center",
          scopedSlots: { customRender: 'action' },
        }
      ],
      detailModal: { visible: false, url: '', },
      url: {
        list: "/sys/annountCement/list",
        delete: "/sys/annountCement/delete",
        deleteBatch: "/sys/annountCement/deleteBatch",
        releaseDataUrl: "/sys/annountCement/doReleaseData",
        reovkeDataUrl: "sys/annountCement/doReovkeData",
        exportXlsUrl: "sys/annountCement/exportXls",
        importExcelUrl: "sys/annountCement/importExcel",
      },
    }
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
    }
  },
  methods: {
    //执行发布操作
    releaseData: function (id) {
      console.log(id);
      var that = this;
      doReleaseData({ id: id }).then((res) => {
        if (res.success) {
          that.$message.success(res.message);
          that.loadData(1);
        } else {
          that.$message.warning(res.message);
        }
      });
    },
    //执行撤销操作
    reovkeData: function (id) {
      var that = this;
      doReovkeData({ id: id }).then((res) => {
        if (res.success) {
          that.$message.success(res.message);
          that.loadData(1);
          this.syncHeadNotic(id)
        } else {
          that.$message.warning(res.message);
        }
      });
    },
    syncHeadNotic(anntId) {
      getAction("sys/annountCement/syncNotic", { anntId: anntId })
    },
    handleDetail: function (record) {
      const domain = window._CONFIG['domianURL']
      const token = this.$ls.get(ACCESS_TOKEN)
      this.detailModal.url = `${domain}/sys/annountCement/show/${record.id}?token=${token}`
      this.detailModal.visible = true
    },
  }
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';

/** 查看详情弹窗的样式 */
.detail-modal {
  .detail-iframe {
    border: 0;
    width: 100%;
    height: 88vh;
    min-height: 600px;
  }

  &.fullscreen .detail-iframe {
    height: 100%;
  }
}

.detail-modal /deep/ .ant-modal {
  top: 30px;

  .ant-modal-body {
    font-size: 0;
    padding: 0;
  }
}

.detail-modal.fullscreen /deep/ .ant-modal {
  top: 0;
}
</style>