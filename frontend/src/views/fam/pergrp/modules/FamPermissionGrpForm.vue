<template>
  <a-spin :spinning="confirmLoading" class="per-grp-form">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="name">
              <a-input v-model="model.name" placeholder="Please enter the permission group name"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Access Users" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="groupType">
              <div class="fam-box fam-user-box">
                <a-form-model-item label="Employees" prop="bindUser">
                  <j-select-multi-user :buttons="false" returnId v-model="model.bindUser" />
                </a-form-model-item>
                <a-form-model-item label="Vistors" prop="bindExUser">
                  <j-select-ex-person :buttons="false" returnId v-model="model.bindExUser" />
                </a-form-model-item>
              </div>
            </a-form-model-item>
          </a-col>

          <a-col :span="24">
            <a-form-model-item label="Daily Access Plan" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="groupType">
              <div class="fam-box">
                <a-form-model-item label="Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="groupType">
                  <j-dict-select-tag type="radio" v-model="model.groupType" dictCode="grp_normal_type"
                    placeholder="Please select daily access type" />
                </a-form-model-item>
                <a-form-model-item label="Days" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="groupWeekDays">
                  <j-multi-select-tag type="checkbox" v-model="model.groupWeekDays" dictCode="week_day"
                    placeholder="Please select daily access days" />
                </a-form-model-item>
                <a-form-model-item label="Time Period" v-if="model.groupType == 1" :labelCol="labelCol"
                  :wrapperCol="wrapperCol" prop="groupPeriodList">
                  <fam-time-picker v-model="model.groupPeriodList"></fam-time-picker>
                </a-form-model-item>
              </div>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="节假日通行方式" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="holidayType">
              <j-dict-select-tag type="radio" v-model="model.holidayType" dictCode="grp_holiday_type" placeholder="请选择节假日通行方式" />
              <fam-time-picker v-if="model.holidayType==1" v-model="model.holidayPeriodList"></fam-time-picker>
              <div class="tips-holiday-input">
                <a-icon type="info-circle" />
                <span>节假日包括法定节假日和自定义节假日，</span>
                <span class="link">查看节假日设置。</span>
              </div>
            </a-form-model-item>
          </a-col> -->

          <a-col :span="24">
            <a-form-model-item label="Associated Devices" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bindDev">
              <j-select-dev :buttons="false" returnId v-model="model.bindDev" />
            </a-form-model-item>
          </a-col>

          <a-col :span="24">
            <a-form-model-item label="Expire Date" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="expiryTime">
              <j-date placeholder="Please select expire Date" v-model="model.expiryTime" style="width: 100%"
                :disabled-date="disabledDate" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Default Group" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="systemDefault">
              <j-switch v-model="model.systemDefault"></j-switch>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

import { httpAction, getAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'
import FamTimePicker from './FamTimePicker.vue'
import JSelectMultiple from '@/components/jeecg/JSelectMultiple'
import JSelectDev from '@comp/jeecgbiz/JSelectDev'
import JSelectExPerson from '@comp/jeecgbiz/JSelectExPerson'

export default {
  name: 'FamPermissionGrpForm',
  components: {
    FamTimePicker, JSelectMultiple, JSelectDev, JSelectExPerson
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
        bindUser: '',
        bindExUser: '',
        groupType: 0,
        holidayType: 0,
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 4 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 18 },
      },
      confirmLoading: false,
      validatorRules: {
        name: [
          { required: true, message: 'Please enter the permission group name!' },
        ],
        groupType: [
          { required: true, message: 'Please select daily access type' },
        ],
        groupWeekDays: [
          { required: true, message: 'Please select daily access days!' },
        ],
      },
      url: {
        add: "/pergrp/famPermissionGrp/add",
        edit: "/pergrp/famPermissionGrp/edit",
        queryById: "/pergrp/famPermissionGrp/queryById"
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model));
  },
  methods: {
    disabledDate(current) {
      // 只允许选择今天以后的日期
      return current && current < new Date().setHours(0, 0, 0, 0);
    },
    add() {
      this.edit(this.modelDefault);
    },
    edit(record) {
      this.model = Object.assign({}, record);
      this.visible = true;
    },
    submitForm() {
      console.log(this.model);
      if (this.model.expiryTime) {
        if (new Date(this.model.expiryTime) <= new Date()) {
          this.$message.warning('The expire Date cannot be earlier than the current time!')
          return
        }
      }
      // return
      const that = this;
      if (this.model.holidayType != 1) {
        this.model.holidayPeriodList = ''
      }
      if (this.model.groupType != 1) {
        this.model.groupPeriodList = ''
      }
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

<style lang="less" scoped>
.per-grp-form {
  user-select: none;

  .fam-user-box {
    padding: 0 !important;
    background: #fff !important;
  }

  .fam-box {
    padding: 24px;
    margin-bottom: 0px;
    background: rgba(25, 26, 38, 0.04);
    border-radius: 4px;

    .ant-form-item {
      margin-bottom: 0px;
    }

  }

  .tips-holiday-input {
    color: #999;
    font-size: 12px !important;

    i {
      margin-right: 8px;
    }

    .link {
      color: #4250c3;
      cursor: pointer;
    }
  }
}
</style>