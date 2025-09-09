<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="Account" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="account">
              <a-input v-model="model.account"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="User Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="userName">
              <a-input v-model="model.userName"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Device ID" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="devId">
              <a-input v-model="model.devId" placeholder=""></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Device Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="devName">
              <a-input v-model="model.devName" placeholder=""></a-input>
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
  name: 'FamOpenRemoteLogForm',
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
        userId: [
          { required: true, message: 'Please enter user ID!' },
        ],
        userName: [
          { required: true, message: 'Please enter user name!' },
        ],
        devId: [
          { required: true, message: 'Please enter device ID!' },
        ],
        devName: [
          { required: true, message: 'Please enter device name!' },
        ],
      },
      url: {
        add: "/openremotelog/famOpenRemoteLog/add",
        edit: "/openremotelog/famOpenRemoteLog/edit",
        queryById: "/openremotelog/famOpenRemoteLog/queryById"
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