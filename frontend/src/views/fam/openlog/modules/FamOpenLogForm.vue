<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="Recognition Device" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="devName">
              <a-input v-model="model.devName" placeholder="Please enter recognition device"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Recognition Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="openType">
              <j-dict-select-tag type="list" v-model="model.openType" dictCode="open_type"
                placeholder="Please select recognition type" />
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="用户ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userId">
              <a-input v-model="model.userId" placeholder="请输入用户ID"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="User Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userName">
              <a-input v-model="model.userName" placeholder="Please enter user name"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Account" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="account">
              <a-input v-model="model.account" placeholder="Please enter user name"></a-input>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="部门ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deptId">
              <a-input v-model="model.deptId" placeholder="请输入部门ID"></a-input>
            </a-form-model-item>
          </a-col> -->
          <a-col :span="24">
            <a-form-model-item label="Department" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="deptName">
              <a-input v-model="model.deptName" placeholder="Please enter department name"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="User Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="personType">
              <j-dict-select-tag type="list" v-model="model.personType" dictCode="person_type"
                placeholder="Please select user type" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Time" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="createTime">
              <a-input v-model="timeFormat" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

import { httpAction } from '@/api/manage'
import moment from 'moment-timezone'
const DefaultTimeZone = moment.tz.guess()

export default {
  name: 'FamOpenLogForm',
  components: {
  },
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  data() {
    return {
      model: {
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      confirmLoading: false,
      validatorRules: {
        devId: [
          { required: true, message: 'Please enter recognition device!' },
        ],
        openType: [
          { required: true, message: 'Please select recognition type!' },
        ],
        userName: [
          { required: true, message: 'Please enter user name!' },
        ],
      },
      url: {
        add: "/openlog/famOpenLog/add",
        edit: "/openlog/famOpenLog/edit",
        queryById: "/openlog/famOpenLog/queryById"
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
    timeFormat(){
      return moment.utc(this.model.createTime).tz(DefaultTimeZone).format('YYYY-MM-DD HH:mm:ss')
    }
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model));
  },
  methods: {
    add() {
      this.edit(this.modelDefault);
    },
    edit(record) {
      this.model = Object.assign({}, record);
      this.visible = true;
    },
    submitForm() {
      const that = this;
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true;
          let httpurl = '';
          let method = '';
          if (!this.model.id) {
            httpurl += this.url.add;
            method = 'post';
          } else {
            httpurl += this.url.edit;
            method = 'put';
          }
          httpAction(httpurl, this.model, method).then((res) => {
            if (res.success) {
              that.$message.success(res.message);
              that.$emit('ok');
            } else {
              that.$message.warning(res.message);
            }
          }).finally(() => {
            that.confirmLoading = false;
          })
        }

      })
    },
  }
}
</script>