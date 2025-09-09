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
          <a-col :span="24">
            <a-form-model-item label="Brand" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="brandId">
              <j-search-select-tag v-model="model.brandId" dict="fam_brand,name,id" :disabled="true" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <j-dict-select-tag placeholder="Please select type" v-model="model.type" dictCode="dev_type" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="SN" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sn">
              <a-input v-model="model.sn" placeholder="Please enter SN" :disabled="true"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Access Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="entryExitType">
              <j-dict-select-tag placeholder="Please select access type" v-model="model.entryExitType"
                dictCode="entry_exit_type" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Location" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="location">
              <a-input v-model="model.location" placeholder="Please enter location"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Floor" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="floor">
              <a-input-number v-model="model.floor"></a-input-number>
            </a-form-model-item>
          </a-col>
          <!-- <a-col :span="24">
            <a-form-model-item label="Capacity" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="capacity">
              <a-input-number v-model="model.capacity" placeholder="Please enter capacity" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="Location" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="location">
              <a-input v-model="model.location" placeholder="Please enter a location"></a-input>
            </a-form-model-item>
          </a-col> -->
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

import { httpAction, getAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'FamDevForm',
  components: {
  },
  props: {
    // Form Disabled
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
        brandId: [
          { required: true, message: 'Please enter brand!' },
        ],
        type: [
          { required: true, message: 'Please enter type!' },
        ],
        sn: [
          { required: true, message: 'Please enter serial number!' },
        ],
        capacity: [
          { required: false },
          { pattern: /^-?\d+$/, message: 'Please enter integer!' },
        ],
        floor: [
          { required: true, message: 'Please enter floor!' },
        ],
      },
      url: {
        add: "/dev/famDev/add",
        edit: "/dev/famDev/edit",
        queryById: "/dev/famDev/queryById"
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    // Backup original values of model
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
      // Trigger form validation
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
      });
    },
  }
}
</script>

<style lang="less">
.fam-dev-cfg {
  .title {
    color: rgba(23, 26, 29, 0.6);
    margin: 8px 0;
  }

  .driver {
    width: 100%;
    height: 1px;
    background-color: #DDD;
    margin-bottom: 8px;
  }

  .ant-form-item {
    margin-bottom: 0px;

    .ant-form-item-label>label {
      font-weight: 600;
    }
  }
}
</style>
