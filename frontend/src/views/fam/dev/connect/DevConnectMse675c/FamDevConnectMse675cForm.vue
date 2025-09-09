<template>
  <a-spin :spinning="confirmLoading" class="fam-dev-cfg">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="devConnect" :rules="validatorRules" slot="detail">
        <a-row>
          <div style="margin-top: 30px; height: full;">
            <div class="title">Brand</div>
            <div class="driver"></div>
            <div style="position: relative;">
              <a-form-model-item label="Brand" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="brandId">
                <j-search-select-tag placeholder="Please select a brand" v-model="devConnect.brandId"
                  dict="fam_brand,name,id" @change="handleBrandChange" />
              </a-form-model-item>
            </div>
          </div>
          <div style="margin-top: 50px; height: full;" v-if="devConnect.brandId == '1835988512603594754'">
            <div class="title">Configuration</div>
            <div class="driver"></div>
            <div style="position: relative;">
              <a-form-model-item label="History Records" :labelCol="labelCol" :wrapperCol="wrapperCol">
                <a-select placeholder="Please select a history record" v-model="devNetName" optionFilterProp="label"
                  allowClear showSearch option-filter-prop="child" :filter-option="filterOption" @change="updateThis"
                  style="width: 50%;" @search="debouncedOnSearch" @select="onSelect">
                  <a-select-option v-for="(item, key) in devConnectList" :key="key" :value="item.id">
                    {{ item.name }}
                  </a-select-option>
                </a-select>
              </a-form-model-item>
              <a-form-model-item label="Network Type" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="networkType">
                <j-dict-select-tag type="radio" v-model="devConnect.networkType" dictCode="dev_network_type"
                  style="width: 50%;" />
              </a-form-model-item>
              <div v-if="devConnect.networkType == 1">
                <a-form-model-item label="Connection Type" :labelCol="labelCol" :wrapperCol="wrapperCol"
                  prop="connectType">
                  <j-dict-select-tag type="radio" v-model="devConnect.connectType" dictCode="dev_connect_type"
                    style="width: 50%;" />
                </a-form-model-item>
                <div v-if="devConnect.connectType == 2">
                  <a-form-model-item label="IP Address" :labelCol="labelCol" :wrapperCol="wrapperCol"
                    prop="cableStatic.ip">
                    <a-input v-model="devConnect.cableStatic.ip" placeholder="Please enter IP address"
                      style="width: 50%;"></a-input>
                  </a-form-model-item>
                  <a-form-model-item label="DNS" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cableStatic.dns">
                    <a-input v-model="devConnect.cableStatic.dns" placeholder="Please enter DNS"
                      style="width: 50%;"></a-input>
                  </a-form-model-item>
                  <a-form-model-item label="Subnet Mask" :labelCol="labelCol" :wrapperCol="wrapperCol"
                    prop="cableStatic.mask">
                    <a-input v-model="devConnect.cableStatic.mask" placeholder="Please enter subnet mask"
                      style="width: 50%;"></a-input>
                  </a-form-model-item>
                  <a-form-model-item label="Default Gateway" :labelCol="labelCol" :wrapperCol="wrapperCol"
                    prop="cableStatic.gateway">
                    <a-input v-model="devConnect.cableStatic.gateway" placeholder="Please enter default gateway"
                      style="width: 50%;"></a-input>
                  </a-form-model-item>
                </div>
              </div>
              <div v-else>
                <a-form-model-item label="WIFI Name" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="wifiInfo.ssid">
                  <a-input v-model="devConnect.wifiInfo.ssid" placeholder="Please enter WIFI name"
                    style="width: 50%;"></a-input>
                </a-form-model-item>
                <a-form-model-item label="WIFI Password" :labelCol="labelCol" :wrapperCol="wrapperCol"
                  prop="wifiInfo.password">
                  <a-input v-model="devConnect.wifiInfo.password" placeholder="Please enter WIFI password"
                    style="width: 50%;"></a-input>
                </a-form-model-item>
              </div>
              <div style="position: relative;bottom: -20px;left: 150px;">
                <a-button @click="handleSetNetwork" :loading="setNetWorkLoading" type="primary"
                  v-has="'mse675c:setNetwork'">
                  Generate QR Code
                </a-button>
              </div>
              <img v-if="devConnect.qrUrl" :src="devConnect.qrUrl" alt="Click to preview"
                style="position: absolute; right: 60px; top: 50px;width: 150px;height: 150px;">
            </div>
          </div>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

import { postAction, getAction } from '@/api/manage'
import JSelectPrGrp from '@comp/jeecgbiz/JSelectPrGrp'
import { debounce } from 'lodash';

export default {
  name: 'FamDevConnectMse675cForm',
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
      setNetWorkLoading: false,
      devConnectList: [],
      devNetName: "",
      devConnect: {
        qrUrl: null,
        brandId: null,
        networkType: 2,
        connectType: 1,
        cableStatic: {
          ip: null,
          gateway: null,
          mask: null,
          dns: null
        },
        wifiInfo: {
          ssid: null,
          password: null
        }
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
        brandId: [
          { required: true, message: 'Please select a brand!' },
        ],
        networkType: [
          { required: true, message: 'Please select a network type!' },
        ],
        connectType: [
          { required: true, message: 'Please select a connection type!' },
        ],
        'cableStatic.ip': [
          { required: true, message: 'Please enter IP address!' },
        ],
        'cableStatic.dns': [
          { required: true, message: 'Please enter DNS!' },
        ],
        'cableStatic.mask': [
          { required: true, message: 'Please enter subnet mask!' },
        ],
        'cableStatic.gateway': [
          { required: true, message: 'Please enter default gateway!' },
        ],
        'wifiInfo.ssid': [
          { required: true, message: 'Please enter WIFI name!' },
        ],
        'wifiInfo.password': [
          { required: true, message: 'Please enter WIFI password!' },
          { min: 8, message: 'WIFI password must be at least 8 characters!' },
        ],
      },
      url: {
        setNetwork: "/devConfig/famDevCfgMse675c/setNetwork",
        queryNetwork: "/devConfig/famDevCfgMse675c/queryNetworkList",
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    // Debounce the onSearch method, setting the delay to 500ms
    this.debouncedOnSearch = debounce(this.onSearch, 500);
    this.queryNetworkList("");
  },
  methods: {
    handleBrandChange() {
      console.log("Brand changed:", this.devConnect.brandId);
    },
    filterOption(input, option) {
      return (
        option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
      );
    },
    updateThis() {
      this.$forceUpdate();
    },
    onSearch(e) {
      this.queryNetworkList(e);
    },
    onSelect(value) {
      const selectedItem = this.devConnectList.find(item => item.id === value);
      this.devConnect.qrUrl = selectedItem.data.qrCode;
      this.devConnect.networkType = selectedItem.data.networkType;
      this.devConnect.connectType = selectedItem.data.connectType;
      this.devConnect.cableStatic.ip = selectedItem.data.ip;
      this.devConnect.cableStatic.gateway = selectedItem.data.gateway;
      this.devConnect.cableStatic.mask = selectedItem.data.mask;
      this.devConnect.cableStatic.dns = selectedItem.data.dns;
      this.devConnect.wifiInfo.ssid = selectedItem.data.ssid;
      this.devConnect.wifiInfo.password = selectedItem.data.password;
    },
    queryNetworkList(value) {
      getAction(this.url.queryNetwork + `?query=${value}`).then((res) => {
        if (res.success) {
          this.devConnectList = [];
          for (let i = 0; i < res.result.length; i++) {
            let network = {
              id: res.result[i].data.id,
              name: res.result[i].name,
              data: res.result[i].data
            }
            this.devConnectList.push(network)
          }
        } else {
          this.$message.error(res.message)
        }
      });
    },
    // Generate QR Code
    handleSetNetwork() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.setNetWorkLoading = true;
          postAction(this.url.setNetwork, this.devConnect).then(res => {
            if (res.success) {
              this.$message.success(res.message)
              this.devConnect.qrUrl = res.result;
              console.log(this.devConnect.qrUrl)
            } else {
              this.$message.error(res.message)
            }
          }).finally(() => {
            this.setNetWorkLoading = false;
          })
        } else {
          return false;
        }
      });
    },
    edit() {
      this.visible = true;
    }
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
