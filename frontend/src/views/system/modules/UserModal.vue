<template>
  <a-drawer
    :title="title"
    :maskClosable="true"
    :width="drawerWidth"
    placement="right"
    :closable="true"
    @close="handleCancel"
    :visible="visible"
    style="height: 100%;"
  >
    <template slot="title">
      <div style="width: 100%;">
        <span>{{ title }}</span>
        <span style="display:inline-block;width:calc(100% - 51px);padding-right:10px;text-align: right">
          <a-button @click="toggleScreen" icon="appstore" style="height:20px;width:20px;border:0px"></a-button>
        </span>
      </div>
    </template>

    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules">
        <a-form-model-item label="Face" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="avatar">
          <j-image-upload class="avatar-uploader" text="Upload" v-model="model.avatar" ref="jupload"></j-image-upload>
          <capture ref="capture" @refreshData="refreshData" />
          <a-button @click="captureHandler" :disabled="disableSubmit" type="primary" ghost :icon="'camera'">
            Capture</a-button
          >
        </a-form-model-item>
        <a-form-model-item
          label="Account"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          prop="username"
          :disabled="disableSubmit"
        >
          <a-input placeholder="Please enter the account" v-model="model.username" :readOnly="!!model.id" />
        </a-form-model-item>

        <template v-if="!model.id">
          <a-form-model-item label="Login Password" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="password">
            <a-input type="password" placeholder="Please enter the login password" v-model="model.password" />
          </a-form-model-item>

          <a-form-model-item
            label="Confirm Password"
            :labelCol="labelCol"
            :wrapperCol="wrapperCol"
            prop="confirmpassword"
          >
            <a-input
              type="password"
              @blur="handleConfirmBlur"
              placeholder="Please re-enter the login password"
              v-model="model.confirmpassword"
            />
          </a-form-model-item>
        </template>

        <a-form-model-item
          label="Full Name"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          prop="realname"
          :disabled="disableSubmit"
        >
          <a-input placeholder="Please enter the full name" v-model="model.realname" />
        </a-form-model-item>

        <a-form-model-item
          label="Phone Number"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          prop="phone"
          :disabled="disableSubmit"
        >
          <a-input placeholder="Please enter the phone number" v-model="model.phone" />
        </a-form-model-item>
        <a-form-model-item label="Permission Group" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="permissions">
          <j-select-pr-grp returnId v-model="model.permissions" />
        </a-form-model-item>
        <a-form-model-item
          label="Card Number"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          prop="cardNo"
          :disabled="disableSubmit"
        >
          <a-input placeholder="Please enter the card number" v-model="model.cardNo" />
        </a-form-model-item>

        <a-form-model-item label="Position" :labelCol="labelCol" :wrapperCol="wrapperCol" :disabled="disableSubmit">
          <j-select-position placeholder="Please select the position" :multiple="false" v-model="model.post" />
        </a-form-model-item>

        <a-form-model-item label="Role Assignment" :labelCol="labelCol" :wrapperCol="wrapperCol" v-show="!roleDisabled">
          <j-multi-select-tag
            :disabled="disableSubmit"
            v-model="model.selectedroles"
            :options="rolesOptions"
            placeholder="Please select roles"
          >
          </j-multi-select-tag>
        </a-form-model-item>

        <!--部门分配-->
        <a-form-model-item
          label="Department"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          v-show="!departDisabled"
          prop="selecteddeparts"
          :disabled="disableSubmit"
        >
          <j-select-depart
            v-model="model.selecteddeparts"
            :multi="true"
            @back="backDepartInfo"
            :backDepart="true"
            :treeOpera="true"
            >></j-select-depart
          >
        </a-form-model-item>

        <!--租户分配-->
        <!-- <a-form-model-item label="租户分配" :labelCol="labelCol" :wrapperCol="wrapperCol" v-show="!departDisabled">
          <j-multi-select-tag :disabled="disableSubmit" v-model="model.relTenantIds" :options="tenantsOptions"
            placeholder="请选择租户">
          </j-multi-select-tag>
        </a-form-model-item> -->

        <!-- <a-form-model-item label="Identity" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-radio-group v-model="model.userIdentity" @change="identityChange">
            <a-radio :value="1">Normal User</a-radio>
            <a-radio :value="2">Supervisor</a-radio>
          </a-radio-group>
        </a-form-model-item>
        <a-form-model-item label="Department" :labelCol="labelCol" :wrapperCol="wrapperCol"
          v-show="departIdShow == true">
          <j-multi-select-tag :disabled="disableSubmit" v-model="model.departIds" :options="nextDepartOptions"
            placeholder="Please select the department">
          </j-multi-select-tag>
        </a-form-model-item> -->

        <a-form-model-item label="Birthday" :labelCol="labelCol" :wrapperCol="wrapperCol" :disabled="disableSubmit">
          <a-date-picker
            style="width: 100%"
            placeholder="Please select the birthday"
            v-model="model.birthday"
            :format="dateFormat"
            :getCalendarContainer="node => node.parentNode"
          />
        </a-form-model-item>

        <a-form-model-item label="Gender" :labelCol="labelCol" :wrapperCol="wrapperCol" :disabled="disableSubmit">
          <a-select
            v-model="model.sex"
            placeholder="Please select the gender"
            :getPopupContainer="target => target.parentNode"
          >
            <a-select-option :value="1">Male</a-select-option>
            <a-select-option :value="2">Female</a-select-option>
          </a-select>
        </a-form-model-item>

        <a-form-model-item
          label="Email"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          prop="email"
          :disabled="disableSubmit"
        >
          <a-input placeholder="Please enter the email" v-model="model.email" />
        </a-form-model-item>

        <a-form-model-item
          label="Telephone"
          :labelCol="labelCol"
          :wrapperCol="wrapperCol"
          prop="telephone"
          :disabled="disableSubmit"
        >
          <a-input placeholder="Please enter the telephone" v-model="model.telephone" />
        </a-form-model-item>

        <!-- <a-form-model-item label="工作流引擎" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag v-model="model.activitiSync" placeholder="请选择是否同步工作流引擎" :type="'radio'"
            dictCode="activiti_sync" />
        </a-form-model-item> -->
      </a-form-model>
    </a-spin>

    <div class="drawer-bootom-button" v-show="!disableSubmit">
      <a-popconfirm
        title="Are you sure you want to cancel editing?"
        @confirm="handleCancel"
        okText="Yes"
        cancelText="No"
      >
        <a-button style="margin-right: .8rem">Cancel</a-button>
      </a-popconfirm>
      <a-button @click="handleSubmit" type="primary" :loading="confirmLoading">Submit</a-button>
    </div>
  </a-drawer>
</template>

<script>
import moment from 'moment'
import Vue from 'vue'
import { ACCESS_TOKEN } from '@/store/mutation-types'
import { getAction } from '@/api/manage'
import { addUser, editUser, queryUserRole, queryall, duplicateCheck } from '@/api/api'
import { disabledAuthFilter } from '@/utils/authFilter'
import Capture from '@comp/jeecgbiz/Capture'
import JSelectPrGrp from '@comp/jeecgbiz/JSelectPrGrp'

export default {
  name: 'UserModal',
  components: {
    Capture,
    JSelectPrGrp
  },
  data() {
    return {
      departDisabled: false, // 是否是我的部门调用该页面
      roleDisabled: false, // 是否是角色维护调用该页面
      modalWidth: 800,
      drawerWidth: 700,
      modaltoggleFlag: true,
      confirmDirty: false,
      userId: '', // 保存用户id
      disableSubmit: false,
      dateFormat: 'YYYY-MM-DD',
      validatorRules: {
        username: [{ required: true, message: 'Please enter the user account!' }, { validator: this.validateUsername }],
        password: [
          {
            required: true,
            pattern: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[~!@#$%^&*()_+`\-={}:";'<>?,./]).{8,}$/,
            message:
              'Password must contain at least 8 characters, including uppercase/lowercase letters, numbers, and special characters!'
          },
          { validator: this.validateToNextPassword, trigger: 'change' }
        ],
        confirmpassword: [
          { required: true, message: 'Please re-enter the login password!' },
          { validator: this.compareToFirstPassword }
        ],
        avatar: [{ required: true, message: 'Please upload the facial resource!' }],
        realname: [{ required: true, message: 'Please enter the user name!' }],
        phone: [{ required: true, message: 'Please enter the phone number!' }, { validator: this.validatePhone }],
        email: [{ validator: this.validateEmail }],
        cardNo: [{ validator: this.validateCardNo }],
        roles: {},
        telephone: [{ pattern: /^0\d{2,3}-[1-9]\d{6,7}$/, message: 'Please enter a valid landline number!' }],
        selecteddeparts: [{ required: true, message: 'Please select the department!' }],
        permissions: [{ required: true, message: 'Please select permission group!' }]
      },
      departIdShow: false,
      title: 'Actions',
      visible: false,
      model: {
        avatar: ''
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      uploadLoading: false,
      confirmLoading: false,
      headers: {},
      url: {
        fileUpload: window._CONFIG['domianURL'] + '/sys/common/upload',
        userWithDepart: '/sys/user/userDepartList', // 引入为指定用户查看部门信息需要的url
        userId: '/sys/user/generateUserId', // 引入生成添加用户情况下的url
        syncUserByUserName: '/act/process/extActProcess/doSyncUserByUserName', // 同步用户到工作流
        queryTenantList: '/sys/tenant/queryList'
      },
      tenantsOptions: [],
      rolesOptions: [],
      nextDepartOptions: []
    }
  },
  created() {
    const token = Vue.ls.get(ACCESS_TOKEN)
    this.headers = { 'X-Access-Token': token }
    this.initRoleList()
    this.initTenantList()
  },
  computed: {
    uploadAction: function() {
      return this.url.fileUpload
    }
  },
  methods: {
    captureHandler() {
      this.$refs.capture.open()
    },
    refreshData(imgSrc) {
      this.model.avatar = imgSrc
      this.$refs.jupload.updateModal(imgSrc)
    },
    add() {
      this.refresh()
      this.edit({ activitiSync: '1', userIdentity: 1 })
    },
    edit(record) {
      let that = this
      that.visible = true
      // 根据屏幕宽度自适应抽屉宽度
      this.resetScreenSize()
      that.userId = record.id
      that.model = Object.assign({}, { selectedroles: '', selecteddeparts: '' }, record)
      // 身份为上级显示负责部门，否则不显示
      if (this.model.userIdentity === 2) {
        this.departIdShow = true
      } else {
        this.departIdShow = false
      }

      if (record.hasOwnProperty('id')) {
        that.getUserRoles(record.id)
        that.getUserDeparts(record.id)
      }
    },
    isDisabledAuth(code) {
      return disabledAuthFilter(code)
    },
    // 窗口最大化切换
    toggleScreen() {
      if (this.modaltoggleFlag) {
        this.modalWidth = window.innerWidth
      } else {
        this.modalWidth = 800
      }
      this.modaltoggleFlag = !this.modaltoggleFlag
    },
    // 根据屏幕变化,设置抽屉尺寸
    resetScreenSize() {
      let screenWidth = document.body.clientWidth
      if (screenWidth < 500) {
        this.drawerWidth = screenWidth
      } else {
        this.drawerWidth = 700
      }
    },
    // 初始化租户字典
    initTenantList() {
      getAction(this.url.queryTenantList).then(res => {
        if (res.success) {
          this.tenantsOptions = res.result.map((item, index, arr) => {
            let c = { label: item.name, value: item.id + '' }
            return c
          })
          console.log('this.tenantsOptions: ', this.tenantsOptions)
        }
      })
    },
    // 初始化角色字典
    initRoleList() {
      queryall().then(res => {
        if (res.success) {
          this.rolesOptions = res.result.map((item, index, arr) => {
            let c = { label: item.roleName, value: item.id }
            return c
          })
          console.log('this.rolesOptions: ', this.rolesOptions)
        }
      })
    },
    getUserRoles(userid) {
      queryUserRole({ userid: userid }).then(res => {
        if (res.success) {
          this.model.selectedroles = res.result.join(',')
          console.log('that.model.selectedroles=', this.model.selectedroles)
        }
      })
    },
    getUserDeparts(userid) {
      let that = this
      getAction(that.url.userWithDepart, { userId: userid }).then(res => {
        if (res.success) {
          let departOptions = []
          let selectDepartKeys = []
          for (let i = 0; i < res.result.length; i++) {
            selectDepartKeys.push(res.result[i].key)
            // 新增负责部门选择下拉框
            departOptions.push({
              value: res.result[i].key,
              label: res.result[i].title
            })
          }
          that.model.selecteddeparts = selectDepartKeys.join(',')
          that.nextDepartOptions = departOptions
          console.log('that.nextDepartOptions=', that.nextDepartOptions)
        }
      })
    },
    backDepartInfo(info) {
      this.model.departIds = this.model.selecteddeparts
      this.nextDepartOptions = info.map((item, index, arr) => {
        let c = { label: item.text, value: item.value + '' }
        return c
      })
    },
    refresh() {
      this.userId = ''
      this.nextDepartOptions = []
      this.departIdShow = false
    },
    close() {
      this.$emit('close')
      this.visible = false
      this.disableSubmit = false
      this.nextDepartOptions = []
      this.departIdShow = false
      this.$refs.form.resetFields()
    },
    moment,
    handleSubmit() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true
          // 如果是上级择传入departIds,否则为空
          if (this.model.userIdentity !== 2) {
            this.model.departIds = ''
          }
          let obj
          if (!this.model.id) {
            this.model.id = this.userId
            obj = addUser(this.model)
          } else {
            obj = editUser(this.model)
          }
          obj
            .then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
                that.close()
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        } else {
          return false
        }
      })
    },
    handleCancel() {
      this.close()
    },
    validateToNextPassword(rule, value, callback) {
      const confirmpassword = this.model.confirmpassword
      if (value && confirmpassword && value !== confirmpassword) {
        callback(new Error('The two passwords do not match!'))
      }
      if (value && this.confirmDirty) {
        this.$refs.form.validateField(['confirmpassword'])
      }
      callback()
    },
    compareToFirstPassword(rule, value, callback) {
      if (value && value !== this.model.password) {
        callback(new Error('The two passwords do not match!'))
      } else {
        callback()
      }
    },
    validatePhone(rule, value, callback) {
      if (!value) {
        callback()
      } else {
        // 正则表达式匹配10位数字
        if (new RegExp(/^\d{10}$/).test(value)) {
          var params = {
            tableName: 'sys_user',
            fieldName: 'phone',
            fieldVal: value,
            dataId: this.userId
          }
          duplicateCheck(params).then(res => {
            if (res.success) {
              callback()
            } else {
              callback(new Error('Phone number already exists!'))
            }
          })
        } else {
          callback(new Error('Please enter a valid 10-digit phone number!'))
        }
      }
    },
    validateCardNo(rule, value, callback) {
      if (!value) {
        callback()
      } else {
        if (new RegExp(/^\d{10}$/).test(value)) {
          var params = {
            tableName: 'sys_user',
            fieldName: 'card_no',
            fieldVal: value,
            dataId: this.userId
          }
          duplicateCheck(params).then(res => {
            if (res.success) {
              callback()
            } else {
              callback(new Error('Card number already exists!'))
            }
          })
        } else {
          callback(new Error('Please enter a valid 10-digit card number!'))
        }
      }
    },
    validateEmail(rule, value, callback) {
      if (!value) {
        callback()
      } else {
        if (
          new RegExp(
            /^(([^<>()[\]\\.,;:\s@"]+(\.[^<>()[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/
          ).test(value)
        ) {
          var params = {
            tableName: 'sys_user',
            fieldName: 'email',
            fieldVal: value,
            dataId: this.userId
          }
          duplicateCheck(params).then(res => {
            if (res.success) {
              callback()
            } else {
              callback(new Error('Email already exists!'))
            }
          })
        } else {
          callback(new Error('Please enter a valid email address!'))
        }
      }
    },
    validateUsername(rule, value, callback) {
      var params = {
        tableName: 'sys_user',
        fieldName: 'username',
        fieldVal: value,
        dataId: this.userId
      }
      duplicateCheck(params).then(res => {
        if (res.success) {
          callback()
        } else {
          callback(new Error('Account already exists!'))
        }
      })
    },
    handleConfirmBlur(e) {
      const value = e.target.value
      this.confirmDirty = this.confirmDirty || !!value
    },
    beforeUpload: function(file) {
      var fileType = file.type
      if (fileType.indexOf('image') < 0) {
        this.$message.warning('Please upload an image file!')
        return false
      }
      // TODO 验证文件大小
    },
    identityChange(e) {
      if (e.target.value === 1) {
        this.departIdShow = false
      } else {
        this.departIdShow = true
      }
    }
  }
}
</script>

<style scoped>
.avatar-uploader > .ant-upload {
  width: 104px;
  height: 104px;
}

.ant-upload-select-picture-card i {
  font-size: 49px;
  color: #999;
}

.ant-upload-select-picture-card .ant-upload-text {
  margin-top: 8px;
  color: #666;
}

.ant-table-tbody .ant-table-row td {
  padding-top: 10px;
  padding-bottom: 10px;
}

.drawer-bootom-button {
  position: absolute;
  bottom: 0;
  width: 100%;
  border-top: 1px solid #e8e8e8;
  padding: 10px 16px;
  text-align: right;
  left: 0;
  background: #fff;
  border-radius: 0 0 2px 2px;
}

/*【JTC-502】 添加用户两个滚动条*/
/deep/ .ant-drawer-body {
  padding-bottom: 53px;
}
</style>
