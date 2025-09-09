<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :md="6" :sm="12">
            <a-form-item label="Account">
              <!--<a-input placeholder="Please enter account for search" v-model="queryParam.username"></a-input>-->
              <j-input placeholder="Input account for fuzzy search" v-model="queryParam.username"></j-input>
            </a-form-item>
          </a-col>

          <a-col :md="6" :sm="8">
            <a-form-item label="Gender">
              <a-select v-model="queryParam.sex" placeholder="Select Gender">
                <a-select-option value="">Please select</a-select-option>
                <a-select-option value="1">Male</a-select-option>
                <a-select-option value="2">Female</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>

          <template v-if="toggleSearchStatus">
            <a-col :md="6" :sm="8">
              <a-form-item label="Full Name">
                <a-input placeholder="Please enter full name" v-model="queryParam.realname"></a-input>
              </a-form-item>
            </a-col>

            <a-col :md="6" :sm="8">
              <a-form-item label="Phone Number">
                <a-input placeholder="Please enter phone number for search" v-model="queryParam.phone"></a-input>
              </a-form-item>
            </a-col>

            <a-col :md="6" :sm="8">
              <a-form-item label="User Status">
                <a-select v-model="queryParam.status" placeholder="Please select">
                  <a-select-option value="">Please select</a-select-option>
                  <a-select-option value="1">Active</a-select-option>
                  <a-select-option value="2">Frozen</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>
          </template>

          <a-col :md="6" :sm="8">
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

    <!-- 操作按钮区域 -->
    <div class="table-operator" style="border-top: 5px">
      <a-button @click="handleAdd" type="primary" icon="plus" v-has="'userList:edit'">Add</a-button>
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('用户信息')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload> -->
      <j-third-app-button
        biz-type="user"
        :selected-row-keys="selectedRowKeys"
        syncToApp
        syncToLocal
        @sync-finally="onSyncFinally"
      />
      <a-button type="primary" icon="hdd" @click="recycleBinVisible = true" v-has="'userList:edit'"
        >Recycle Bin</a-button
      >
      <a-dropdown v-if="selectedRowKeys.length > 0" v-has="'userList:edit'">
        <a-menu slot="overlay" @click="handleMenuClick">
          <!-- <a-menu-item key="1">
            <a-icon type="delete" @click="batchDel" />
            删除
          </a-menu-item> -->
          <a-menu-item key="2">
            <a-icon type="lock" @click="batchFrozen('2')" />
            Freeze
          </a-menu-item>
          <a-menu-item key="3">
            <a-icon type="unlock" @click="batchFrozen('1')" />
            Unfreeze
          </a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px">
          Batch Operations
          <a-icon type="down" />
        </a-button>
      </a-dropdown>
      <!-- <j-super-query :fieldList="superQueryFieldList" @handleSuperQuery="handleSuperQuery" /> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;" v-has="'userList:edit'">
        <i class="anticon anticon-info-circle ant-alert-icon"></i>Selected&nbsp;<a style="font-weight: 600">{{
          selectedRowKeys.length
        }}</a
        >&nbsp;&nbsp;
        <a style="margin-left: 24px" @click="onClearSelected">Clear</a>
      </div>

      <a-table
        ref="table"
        bordered
        size="middle"
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
      >
        <template slot="avatarslot" slot-scope="text, record, index">
          <div class="anty-img-wrap">
            <a-avatar shape="square" :src="getAvatarView(record.avatar)" icon="user" />
          </div>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)" v-has="'userList:edit'">Edit</a>

          <a-divider type="vertical" v-has="'userList:edit'" />
          <a href="javascript:;" @click="handleDetail(record)">Details</a>
          <a-divider type="vertical" v-has="'userList:edit'" />
          <a-dropdown v-has="'userList:edit'">
            <a class="ant-dropdown-link"> More <a-icon type="down" /> </a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a href="javascript:;" @click="handleChangePassword(record.username)">Password</a>
              </a-menu-item>

              <a-menu-item>
                <a-popconfirm title="Are you sure you want to delete?" @confirm="() => myHandleDelete(record.id)">
                  <a>Delete</a>
                </a-popconfirm>
              </a-menu-item>

              <a-menu-item v-if="record.status == 1">
                <a-popconfirm
                  title="Are you sure you want to freeze?"
                  @confirm="() => handleFrozen(record.id, 2, record.username)"
                >
                  <a>Freeze</a>
                </a-popconfirm>
              </a-menu-item>

              <a-menu-item v-if="record.status == 2">
                <a-popconfirm
                  title="Are you sure you want to unfreeze?"
                  @confirm="() => handleFrozen(record.id, 1, record.username)"
                >
                  <a>Unfreeze</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>
      </a-table>
    </div>
    <!-- table区域-end -->

    <user-modal ref="modalForm" @ok="modalFormOk"></user-modal>

    <password-modal ref="passwordmodal" @ok="passwordModalOk"></password-modal>

    <sys-user-agent-modal ref="sysUserAgentModal"></sys-user-agent-modal>

    <!-- 用户回收站 -->
    <user-recycle-bin-modal :visible.sync="recycleBinVisible" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import UserModal from './modules/UserModal'
import PasswordModal from './modules/PasswordModal'
import { deleteAction, getFileAccessHttpUrl } from '@/api/manage'
import { frozenBatch } from '@/api/api'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import SysUserAgentModal from './modules/SysUserAgentModal'
import JInput from '@/components/jeecg/JInput'
import UserRecycleBinModal from './modules/UserRecycleBinModal'
import JSuperQuery from '@/components/jeecg/JSuperQuery'
import JThirdAppButton from '@/components/jeecgbiz/thirdApp/JThirdAppButton'

export default {
  name: 'UserList',
  mixins: [JeecgListMixin],
  components: {
    JThirdAppButton,
    SysUserAgentModal,
    UserModal,
    PasswordModal,
    JInput,
    UserRecycleBinModal,
    JSuperQuery
  },
  data() {
    return {
      description: 'This is the user management page',
      queryParam: {},
      recycleBinVisible: false,
      columns: [
        /*{
          title: '#',
          dataIndex: '',
          key:'rowIndex',
          width:60,
          align:"center",
          customRender:function (t,r,index) {
            return parseInt(index)+1;
          }
        },*/
        {
          title: 'Account',
          align: 'center',
          dataIndex: 'username',
          width: 120,
          sorter: true
        },
        {
          title: 'Full Name',
          align: 'center',
          width: 100,
          dataIndex: 'realname'
        },
        {
          title: 'Face',
          align: 'center',
          width: 120,
          dataIndex: 'avatar',
          scopedSlots: { customRender: 'avatarslot' }
        },

        {
          title: 'Gender',
          align: 'center',
          width: 100,
          dataIndex: 'sex_dictText',
          sorter: true
        },
        {
          title: 'Birthday',
          align: 'center',
          width: 100,
          dataIndex: 'birthday'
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
        //   title: 'Organization',
        //   align: "center",
        //   width: 150,
        //   dataIndex: 'orgCodeTxt'
        // },
        {
          title: 'Department',
          align: 'center',
          width: 180,
          dataIndex: 'orgCodeTxt'
        },
        {
          title: 'Status',
          align: 'center',
          width: 80,
          dataIndex: 'status_dictText'
        },
        {
          title: 'Actions',
          dataIndex: 'action',
          scopedSlots: { customRender: 'action' },
          align: 'center',
          width: 170
        }
      ],
      superQueryFieldList: [
        { type: 'input', value: 'username', text: 'User Name' },
        { type: 'input', value: 'realname', text: 'Full Name' },
        { type: 'select', value: 'sex', dbType: 'int', text: 'Gender', dictCode: 'sex' }
      ],
      url: {
        syncUser: '/act/process/extActProcess/doSyncUser',
        list: '/sys/user/list',
        delete: '/sys/user/delete',
        deleteBatch: '/sys/user/deleteBatch',
        exportXlsUrl: '/sys/user/exportXls',
        importExcelUrl: 'sys/user/importExcel'
      }
    }
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    getAvatarView: function(avatar) {
      return getFileAccessHttpUrl(avatar)
    },
    batchFrozen: function(status) {
      if (this.selectedRowKeys.length <= 0) {
        this.$message.warning('Please select the record')
        return false
      } else {
        let ids = ''
        let that = this
        let isAdmin = false
        that.selectionRows.forEach(function(row) {
          if (row.username == 'admin') {
            isAdmin = true
          }
        })
        if (isAdmin) {
          that.$message.warning('The administrator account cannot be frozen or unfrozen, please select again!')
          return
        }
        that.selectedRowKeys.forEach(function(val) {
          ids += val + ','
        })
        that.$confirm({
          title: 'Confirm Action',
          content: 'Are you sure you want to' + (status == 1 ? 'unfreeze' : 'freeze') + 'the selected users?',
          onOk: function() {
            frozenBatch({ ids: ids, status: status }).then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.loadData()
                that.onClearSelected()
              } else {
                that.$message.warning(res.message)
              }
            })
          }
        })
      }
    },
    handleMenuClick(e) {
      if (e.key == 1) {
        this.batchDel()
      } else if (e.key == 2) {
        this.batchFrozen(2)
      } else if (e.key == 3) {
        this.batchFrozen(1)
      }
    },
    handleFrozen: function(id, status, username) {
      let that = this
      //TODO 后台校验管理员角色
      if ('admin' == username) {
        that.$message.warning('Administrator account cannot be frozen or unfrozen, please select again!')
        return
      }
      frozenBatch({ ids: id, status: status }).then(res => {
        if (res.success) {
          that.$message.success(res.message)
          that.loadData()
        } else {
          that.$message.warning(res.message)
        }
      })
    },
    handleChangePassword(username) {
      this.$refs.passwordmodal.show(username)
    },
    passwordModalOk() {
      //TODO 密码修改完成 不需要刷新页面，可以把datasource中的数据更新一下
    },
    onSyncFinally({ isToLocal }) {
      // 同步到本地时刷新下数据
      if (isToLocal) {
        this.loadData()
      }
    },
    myHandleDelete: function(id) {
      if (!this.url.delete) {
        this.$message.error('Please set the url.delete property.')
        return
      }
      var that = this
      that.loading = true
      deleteAction(that.url.delete, { id: id })
        .then(res => {
          if (res.success) {
            //重新计算分页问题
            that.reCalculatePage(1)
            that.$message.success(res.message)
            that.loadData()
          } else {
            that.$message.warning(res.message)
            that.loading = false
          }
        })
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
