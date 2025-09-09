<template>
  <a-spin :spinning="confirmLoading" class="fam-dev-cfg">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="devConfig" :rules="validatorRules" slot="detail">
        <a-row>
          <div>
            <div class="title">Basic Information</div>
            <div class="driver"></div>
            <a-form-model-item label="Name" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>{{ model.name }}</span>
                <a-button @click="handleRemoteOpenDoor" :loading="openDoorLoading" type="primary" style="float: right;"
                  v-has="'mse675c:remoteOpenDoor'" :disabled="model.status != 1">
                  <span><a-icon type="unlock" /> Remote Open</span>
                </a-button>
              </div>
            </a-form-model-item>

            <a-form-model-item label="Brand" :labelCol="labelCol" :wrapperCol="wrapperCol">{{
              model.brandId_dictText }}</a-form-model-item>
            <a-form-model-item label="Type" :labelCol="labelCol" :wrapperCol="wrapperCol">{{ model.type_dictText
              }}</a-form-model-item>
            <a-form-model-item label="SN" :labelCol="labelCol" :wrapperCol="wrapperCol">{{ model.sn
              }}</a-form-model-item>
            <a-form-model-item label="Status" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-tag color="red" v-if="model.status == 0">Offline</a-tag>
              <a-tag color="#87d068" v-if="model.status == 1">Online</a-tag>
              <a-tag color="gray" v-if="model.status == 2">Unknown</a-tag>
            </a-form-model-item>
          </div>
          <div style="margin-top: 30px;">
            <div class="title">Permissions</div>
            <div class="driver"></div>
            <a-form-model-item label="Permission Group" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-select-pr-grp returnId v-model="devPrGrp" :disabled="model.status != 1" />
            </a-form-model-item>
          </div>
          <div style="margin-top: 30px;">
            <div class="title">Settings</div>
            <div class="driver"></div>
            <a-form-model-item label="Mode" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="voiceType">
              <j-dict-select-tag type="radio" v-model="devConfig.voiceType" dictCode="voice_type"
                placeholder="Please select device mode" :disabled="model.status != 1" />
            </a-form-model-item>
          </div>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

import { httpAction, getAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'
import JSelectPrGrp from '@comp/jeecgbiz/JSelectPrGrp'

export default {
  name: 'FamDevCfgMse675cForm',
  components: {
    JSelectPrGrp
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
      openDoorLoading: false,
      setNetWorkLoading: false,
      devPrGrp: '',
      devConfig: {
        id: '',
        devId: '',
        voiceType: 1,
      },
      devConnect: {
        networkType: 2,
        connectType: 2,
        cableStatic: {
          ip: "",
          gateway: "",
          mask: "",
          dns: ""
        },
        wifiInfo: {
          ssid: "",
          password: ""
        }
      },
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
        voiceType: [
          { required: true, message: 'Please enter device volume!' },
        ],
      },
      url: {
        add: "/devConfig/famDevCfgMse675c/add",
        edit: "/devConfig/famDevCfgMse675c/edit",
        queryByDevId: "/devConfig/famDevCfgMse675c/queryByDevId",
        savePrGrp: "/pergrp/famPrDev/save",
        queryPrByDevId: "/pergrp/famPrDev/queryByDevId",
        remoteOpenDoor: "/devConfig/famDevCfgMse675c/remoteOpenDoor"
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
    // Generate QR Code
    handleSetNetwork() {
      // this.setNetWorkLoading = true;
      // getAction(this.url.remoteOpenDoor + `?devId=${this.devConfig.devId}`).then((res) => {

      // }).finally(() => {
      //   this.setNetWorkLoading = false;
      // })
    },
    // Remote Open Door
    handleRemoteOpenDoor() {
      this.openDoorLoading = true;
      getAction(this.url.remoteOpenDoor + `?devId=${this.devConfig.devId}`).then((res) => {
        if (res.success) {
          this.$message.success(res.message);
        } else {
          this.$message.error(res.message);
        }
      }).finally(() => {
        this.openDoorLoading = false;
      })
    },
    edit(record) {
      this.model = Object.assign({}, record);
      this.devConfig.devId = this.model.id
      this.queryPrGrp()
      this.queryConfig()
      this.visible = true;
    },
    queryPrGrp() {
      getAction(this.url.queryPrByDevId + `?devId=${this.devConfig.devId}`).then((res) => {
        if (res.success) {
          let prs = ''
          res.result.forEach(e => {
            if (prs.length == 0) {
              prs = e.prId
            } else {
              prs = prs + "," + e.prId
            }
          });
          this.devPrGrp = prs
        }
      })
    },
    queryConfig() {
      this.confirmLoading = true;
      getAction(this.url.queryByDevId + `?devId=${this.devConfig.devId}`).then((res) => {
        if (res.success) {
          this.devConfig = res.result
        }
      }).finally(() => {
        this.confirmLoading = false;
      })
    },
    submitForm() {
      const that = this;
      if (that.model.status == 1) {
        that.confirmLoading = true;
        httpAction(this.url.savePrGrp, { devId: this.devConfig.devId, prId: this.devPrGrp, voiceType: this.devConfig.voiceType }, "post").then((res) => {
          if (res.success) {
            that.$message.success("Configuration successful!");
            that.$emit('ok');
          } else {
            console.log(res)
            if (res.message.includes("the effective end date should be greater than or equal to the start date")) {
              let prGrpName = res.message.match(/，(.*?):/);
              that.$message.warning(prGrpName[1] + ": Expire Date has expired!");
              return
            }
            that.$message.warning("Configuration failed!");
          }
        }).finally(() => {
          that.confirmLoading = false;
        })
      } else {
        that.$message.warning("Current device offline");
      }
      // const that = this;
      // // Trigger form validation
      // this.$refs.form.validate(valid => {
      //   if (valid) {
      //     that.confirmLoading = true;
      //     let httpurl = '';
      //     let method = '';
      //     if (!this.devConfig.id) {
      //       httpurl += this.url.add;
      //       method = 'post';
      //     } else {
      //       httpurl += this.url.edit;
      //       method = 'put';
      //     }
      //     httpAction(httpurl, this.devConfig, method).then((res) => {
      //       if (res.success) {
      //         that.$message.success("Configuration successful!");
      //         that.$emit('ok');
      //       } else {
      //         that.$message.warning("Configuration failed!");
      //       }
      //     }).finally(() => {
      //       that.confirmLoading = false;
      //     })
      //   }
      // })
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
