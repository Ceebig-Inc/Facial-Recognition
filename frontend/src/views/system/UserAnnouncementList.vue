<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">

          <a-col :span="6">
            <a-form-item label="Message Title">
              <a-input placeholder="Please enter message title" v-model="queryParam.titile"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="Sender">
              <a-input placeholder="Please enter sender" v-model="queryParam.sender"></a-input>
            </a-form-item>
          </a-col>

          <a-col :span="8">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">Search</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">Reset</a-button>
            </span>
          </a-col>

        </a-row>
      </a-form>
    </div>

    <div class="table-operator">
      <a-button type="primary" @click="readAll" icon="book">Mark All as Read</a-button>
    </div>

    <a-table ref="table" size="default" bordered rowKey="id" :columns="columns" :dataSource="dataSource"
      :pagination="ipagination" :loading="loading"
      @change="handleTableChange">
      <span slot="action" slot-scope="text, record">
        <a @click="showAnnouncement(record)">View</a>
      </span>
    </a-table>
    <show-announcement ref="ShowAnnouncement"></show-announcement>
    <dynamic-notice ref="showDynamNotice" :path="openPath" :formData="formData" />
  </a-card>
</template>

<script>
import { filterObj } from '@/utils/util'
import { getAction, putAction } from '@/api/manage'
import ShowAnnouncement from '@/components/tools/ShowAnnouncement'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import DynamicNotice from '../../components/tools/DynamicNotice'

export default {
  name: "UserAnnouncementList",
  mixins: [JeecgListMixin],
  components: {
    DynamicNotice,
    ShowAnnouncement
  },
  data() {
    return {
      description: 'System Announcement Management Page',
      queryParam: {},
      columns: [{
        title: 'Title',
        align: "center",
        dataIndex: 'titile'
      }, {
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
      }, {
        title: 'Sender',
        align: "center",
        dataIndex: 'sender'
      }, {
        title: 'Send Time',
        align: "center",
        dataIndex: 'sendTime'
      }, {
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
      }, {
        title: 'Read Status',
        align: "center",
        dataIndex: 'readFlag',
        customRender: function (text) {
          if (text == '0') {
            return "Unread";
          } else if (text == "1") {
            return "Read";
          } else {
            return text;
          }
        }
      }, {
        title: 'Action',
        dataIndex: 'action',
        align: "center",
        scopedSlots: { customRender: 'action' },
      }],
      url: {
        list: "/sys/sysAnnouncementSend/getMyAnnouncementSend",
        editCementSend: "sys/sysAnnouncementSend/editByAnntIdAndUserId",
        readAllMsg: "sys/sysAnnouncementSend/readAll",
      },
      loading: false,
      openPath: '',
      formData: ''
    }
  },
  methods: {
    handleDetail: function (record) {
      this.$refs.sysAnnouncementModal.detail(record);
      this.$refs.sysAnnouncementModal.title = "View";
    },
    showAnnouncement(record) {
      putAction(this.url.editCementSend, { anntId: record.anntId }).then((res) => {
        if (res.success) {
          this.loadData();
          this.syncHeadNotic(record.anntId)
        }
      });
      if (record.openType === 'component') {
        this.openPath = record.openPage;
        this.formData = { id: record.busId };
        this.$refs.showDynamNotice.detail();
      } else {
        this.$refs.ShowAnnouncement.detail(record);
      }
    },
    syncHeadNotic(anntId) {
      getAction("sys/annountCement/syncNotic", { anntId: anntId })
    },
    readAll() {
      var that = this;
      that.$confirm({
        title: "Confirm Operation",
        content: "Are you sure to mark all as read?",
        onOk: function () {
          putAction(that.url.readAllMsg).then((res) => {
            if (res.success) {
              that.$message.success(res.message);
              that.loadData();
              that.syncHeadNotic();
            }
          });
        }
      });
    },
  }
}
</script>
<style scoped>
.ant-card-body .table-operator {
  margin-bottom: 18px;
}

.anty-row-operator button {
  margin: 0 5px
}

.ant-btn-danger {
  background-color: #ffffff
}

z .ant-modal-cust-warp {
  height: 100%
}

.ant-modal-cust-warp .ant-modal-body {
  height: calc(100% - 110px) !important;
  overflow-y: auto
}

.ant-modal-cust-warp .ant-modal-content {
  height: 90% !important;
  overflow-y: hidden
}
</style>