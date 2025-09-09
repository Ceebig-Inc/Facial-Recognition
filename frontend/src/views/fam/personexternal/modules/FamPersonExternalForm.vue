<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="Face" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="faceUri">
              <j-image-upload :isMultiple="false" v-model="model.faceUri"></j-image-upload>
              <capture ref="capture" @refreshData="refreshData" />
              <a-button @click="captureHandler" type="primary" ghost :icon="'camera'" @disabled="formDisabled">
                Capture</a-button
              >
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="name">
              <a-input v-model="model.name" placeholder="Please enter name"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="ID Number" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="idnum">
              <a-input v-model="model.idnum" placeholder="Please enter ID number" :disabled="!!model.id"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Phone" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="phone">
              <a-input v-model="model.phone" placeholder="Please enter phone"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <!--部门分配-->
            <a-form-model-item label="Department" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="department">
              <j-select-depart
                v-model="model.department"
                :multi="false"
                @back="backDepartInfo"
                :backDepart="true"
                :treeOpera="false"
              >></j-select-depart>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Permission Group" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="permissions">
              <j-select-pr-grp returnId v-model="model.permissions" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="12">
            <a-form-model-item label="组织名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orgName">
              <a-input v-model="model.orgName" placeholder="请输入组织名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="行业" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="industry">
              <a-input v-model="model.industry" placeholder="请输入行业"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="12">
            <a-form-model-item label="职位" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="post">
              <a-input v-model="model.post" placeholder="请输入职位"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="Email" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="email">
              <a-input v-model="model.email" placeholder="Please enter email"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="人员来源" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="source">
              <j-dict-select-tag type="list" v-model="model.source" dictCode="nonstaff_personnel_source"
                placeholder="请选择人员来源" />
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="Remark" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="remark">
              <a-textarea v-model="model.remark" rows="4" placeholder="Remark" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction } from '@/api/manage'
import Capture from '@comp/jeecgbiz/Capture'
import { duplicateCheck } from '@/api/api'
import JSelectPrGrp from '@comp/jeecgbiz/JSelectPrGrp'

export default {
  name: 'FamPersonExternalForm',
  components: {
    Capture,
    JSelectPrGrp
  },
  props: {
    // 表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  data() {
    return {
      model: {
        source: 1,
        faceUri: ''
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        name: [{ required: true, message: 'Please enter name!' }],
        phone: [{ required: true, message: 'Please enter the phone number!' }, { validator: this.validatePhone }],
        email: [{ required: true }, { validator: this.validateEmail }],
        faceUri: [{ required: true, message: 'Please upload face photo!' }],
        department: [{ required: true, message: 'Please select department!' }],
        permissions: [{ required: true, message: 'Please select permission group!' }]
      },
      url: {
        add: '/personexternal/famPersonExternal/add',
        edit: '/personexternal/famPersonExternal/edit',
        queryById: '/personexternal/famPersonExternal/queryById'
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  created() {
    // this.model.faceUri = "temp/capture_1729741863124.png"
    // 备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    validatePhone(rule, value, callback) {
      if (!value) {
        callback()
      } else {
        // 正则表达式匹配10位数字的美国手机号码，并验证区号和用户号码的规则
        if (new RegExp(/^\d{10}$/).test(value)) {
          var params = {
            tableName: 'sys_user',
            fieldName: 'phone',
            fieldVal: value,
            dataId: this.model.id
          }
          duplicateCheck(params).then(res => {
            if (res.success) {
              var params = {
                tableName: 'fam_person_external',
                fieldName: 'phone',
                fieldVal: value,
                dataId: this.model.id
              }
              duplicateCheck(params).then(res => {
                if (res.success) {
                  callback()
                } else {
                  callback(new Error('Phone number already exists!'))
                }
              })
            } else {
              callback(new Error('Phone number already exists!'))
            }
          })
        } else {
          callback(new Error('Please enter a valid 10-digit phone number!'))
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
            dataId: this.model.id
          }
          duplicateCheck(params).then(res => {
            console.log(res)
            if (res.success) {
              var params = {
                tableName: 'fam_person_external',
                fieldName: 'email',
                fieldVal: value,
                dataId: this.model.id
              }
              duplicateCheck(params).then(res => {
                if (res.success) {
                  callback()
                } else {
                  callback(new Error('Email already exists!'))
                }
              })
            } else {
              callback(new Error('Email already exists!'))
            }
          })
        } else {
          callback(new Error('Please enter a valid email address!'))
        }
      }
    },
    backDepartInfo(info) {
      this.model.departIds = this.model.selecteddeparts
      this.nextDepartOptions = info.map((item, index, arr) => {
        let c = { label: item.text, value: item.value + '' }
        return c
      })
    },
    captureHandler() {
      this.$refs.capture.open()
    },
    refreshData(imgSrc) {
      this.model.faceUri = imgSrc
    },
    add() {
      this.edit(this.modelDefault)
    },
    edit(record) {
      this.model = Object.assign({}, record)
      this.visible = true
    },
    submitForm() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          httpAction(httpurl, this.model, method)
            .then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    }
  }
}
</script>
