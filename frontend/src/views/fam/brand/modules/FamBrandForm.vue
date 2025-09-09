<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="name">
              <a-input v-model="model.name" placeholder="Please enter name"></a-input>
            </a-form-model-item>
          </a-col>
          <!--          <a-col :span="24">-->
          <!--            <a-form-model-item label="品牌标识" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="logoUri">-->
          <!--              <j-image-upload :isMultiple="false"  v-model="model.logoUri" ></j-image-upload>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <!--          <a-col :span="24">-->
          <!--            <a-form-model-item label="描述" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="description">-->
          <!--              <a-input v-model="model.description" placeholder="请输入描述"  ></a-input>-->
          <!--            </a-form-model-item>-->
          <!--          </a-col>-->
          <a-col :span="24">
            <a-form-model-item label="Platform Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platformType">
              <j-dict-select-tag type="list" v-model="model.platformType" dictCode="platform_type"
                placeholder="Please select platform type" :disabled="!!model.id" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Platform Url" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="platformUrl">
              <a-input v-model="model.platformUrl" placeholder="Please enter platform url"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Platform Appid" :labelCol="labelCol" :wrapperCol="wrapperCol"
              prop="platformAppid">
              <a-input v-model="model.platformAppid" placeholder="Please enter platform appid"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Platform Appkey" :labelCol="labelCol" :wrapperCol="wrapperCol"
              prop="platformAppkey">
              <a-input v-model="model.platformAppkey" placeholder="Please enter platform appkey"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Platform Orgid" :labelCol="labelCol" :wrapperCol="wrapperCol"
              prop="platformOrgid">
              <a-input v-model="model.platformOrgid" placeholder="Please enter platform orgid"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Organization Key" :labelCol="labelCol" :wrapperCol="wrapperCol"
              prop="platformOrgAuthKey">
              <a-input v-model="model.platformOrgAuthKey" placeholder="Please enter organization key"></a-input>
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

export default {
  name: 'FamBrandForm',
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
        name: [
          { required: true, message: 'Please enter name!' },
        ],
        platformType: [
          { required: true, message: 'Please select platform type!' },
        ],
      },
      url: {
        add: "/brand/famBrand/add",
        edit: "/brand/famBrand/edit",
        queryById: "/brand/famBrand/queryById"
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