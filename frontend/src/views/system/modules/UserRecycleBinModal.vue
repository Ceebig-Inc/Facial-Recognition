<template>
  <a-modal
    :width="1000"
    :title="title"
    :visible="innerVisible"
    @cancel="handleCancel"
    cancelText="Close"
    :okButtonProps="{ style: { display: 'none' } }"
  >
    <!-- <a-alert type="info" showIcon style="margin-bottom: 16px;">
      <template slot="message">
        <span>Selected</span>
        <a style="font-weight: 600;padding: 0 4px;">{{ selectedRowKeys.length }}</a>
        <span>items</span>
        <template v-if="selectedRowKeys.length > 0">
          <a-divider type="vertical" />
          <a @click="handleClearSelection">Clear Selection</a>
          <a-divider type="vertical" />
          <a @click="handleRevertBatch">Batch Restore</a>
          <a-divider type="vertical" />
          <a @click="handleDeleteBatch">Batch Delete</a>
        </template>
      </template>
    </a-alert> -->

    <a-table
      ref="table"
      rowKey="id"
      size="middle"
      bordered
      :columns="columns"
      :loading="loading"
      :dataSource="dataSource"
      :pagination="false"
      :rowSelection="{ type: 'radio', selectedRowKeys, onChange: handleTableSelectChange }"
    >
      <!-- 显示头像 -->
      <template slot="avatarslot" slot-scope="text, record, index">
        <div class="anty-img-wrap">
          <a-avatar shape="square" :src="url.getAvatar(record.avatar)" icon="user" />
        </div>
      </template>

      <span slot="action" slot-scope="text, record">
        <a @click="handleRevert([record.id])"><a-icon type="redo" /> Restore</a>
        <a-divider type="vertical" />
        <a @click="handleDelete([record.id])"><a-icon type="delete" /> Delete</a>
      </span>
    </a-table>
  </a-modal>
</template>

<script>
import { putAction, deleteAction, getFileAccessHttpUrl } from '@/api/manage'

// 高度封装的请求，请务必使用 superRequest.call(this,{}) 的方式调用
function superRequest(options) {
  this.loading = !!options.loading
  options.promise
    .then(res => {
      if (res.success && typeof options.success === 'function') {
        options.success(res)
      } else {
        throw new Error(res.message)
      }
    })
    .catch(e => {
      console.error('Failed to query deleted users:', e)
      this.$message.warning('Failed to query deleted users: ' + (e.message || e))
    })
    .finally(() => {
      this.loading = false
    })
}

export default {
  name: 'UserRecycleBinModal',
  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      title: 'User Recycle Bin',
      loading: false,
      innerVisible: false,
      selectedRowKeys: [],
      dataSource: [],
      columns: [
        { title: '#', align: 'center', key: 'rowIndex', width: 80, customRender: (t, r, i) => i + 1 },
        { title: 'Account', align: 'center', dataIndex: 'username' },
        { title: 'Name', align: 'center', dataIndex: 'realname' },
        { title: 'Avatar', align: 'center', dataIndex: 'avatar', scopedSlots: { customRender: 'avatarslot' } },
        { title: 'Department', align: 'center', dataIndex: 'orgCode' },
        { title: 'Action', align: 'center', dataIndex: 'action', width: 200, scopedSlots: { customRender: 'action' } }
      ],
      url: {
        getAvatar: path => getFileAccessHttpUrl(`${path}`),
        // 回收站操作，get = 获取列表；put = 取回；delete = 彻底删除
        recycleBin: '/sys/user/recycleBin',
        putRecycleBin: '/sys/user/putRecycleBin',
        deleteRecycleBin: '/sys/user/deleteRecycleBin'
      }
    }
  },
  watch: {
    visible: {
      immediate: true,
      handler(val) {
        if (val) {
          this.loadData()
        }
        this.innerVisible = val
      }
    },
    innerVisible(val) {
      this.$emit('update:visible', val)
    }
  },
  methods: {
    loadData() {
      superRequest.call(this, {
        loading: true,
        promise: this.$http.get(this.url.recycleBin),
        success: res => (this.dataSource = res.result)
      })
    },
    handleOk() {
      this.loadData()
      this.$emit('ok')
    },
    handleCancel() {
      this.innerVisible = false
    },
    // 还原用户
    handleRevert(userIds) {
      this.$confirm({
        title: 'Restore User',
        content: `Are you sure you want to restore these ${userIds.length} users?`,
        centered: true,
        onOk: () => {
          this.loading = true
          putAction(this.url.putRecycleBin, { userIds: userIds.join(',') })
            .then(res => {
              if (res.success) {
                this.handleOk()
                this.handleClearSelection()
                this.$message.success(`Successfully restored ${userIds.length} users!`)
              } else {
                this.$message.error(res.message)
                this.loading = false
              }
            })
        }
      })
    },
    // 彻底删除用户
    handleDelete(userIds) {
      this.$confirm({
        title: 'Permanently Delete User',
        content: (
          <div>
            <p>Are you sure you want to permanently delete these {userIds.length} users?</p>
            <p style="color:red;">
              Note: Once permanently deleted, they cannot be restored, please proceed with caution!
            </p>
          </div>
        ),
        centered: true,
        onOk: () => {
          var that = this
          deleteAction(that.url.deleteRecycleBin, { userIds: userIds.join(',') }).then(res => {
            if (res.success) {
              this.loadData()
              this.handleClearSelection()
              this.$message.success(`Successfully permanently deleted ${userIds.length} users!`)
            } else {
              that.$message.warning(res.message)
            }
          })
        }
      })
    },
    handleRevertBatch() {
      this.handleRevert(this.selectedRowKeys)
    },
    handleDeleteBatch() {
      this.handleDelete(this.selectedRowKeys)
    },
    handleClearSelection() {
      this.handleTableSelectChange([], [])
    },
    handleTableSelectChange(selectedRowKeys, selectionRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
    }
  }
}
</script>

<style lang="less" scoped></style>
