<template>
  <a-drawer :title="title" :width="width" placement="right" :closable="false" @close="close" destroyOnClose
    :visible="visible">
    <fam-dev-connect-mse675c-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"
      normal></fam-dev-connect-mse675c-form>
    <div class="drawer-footer">
      <a-button @click="handleCancel" style="margin-bottom: 0;">Close</a-button>
    </div>
  </a-drawer>
</template>

<script>

import FamDevConnectMse675cForm from './FamDevConnectMse675cForm'

export default {
  name: 'FamDevConnectMse675cModal',
  components: {
    FamDevConnectMse675cForm
  },
  data() {
    return {
      title: "Actions",
      width: 800,
      visible: false,
      disableSubmit: false,
    }
  },
  methods: {
    add() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.add();
      })
    },
    edit() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit();
      });
    },
    close() {
      this.$emit('close');
      this.visible = false;
    },
    submitCallback() {
      this.$emit('ok');
      this.visible = false;
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>

<style lang="less" scoped>
/** Button按钮间距 */
.ant-btn {
  margin-left: 30px;
  margin-bottom: 30px;
  float: right;
}

.drawer-footer {
  position: absolute;
  bottom: -8px;
  width: 100%;
  border-top: 1px solid #e8e8e8;
  padding: 10px 16px;
  text-align: right;
  left: 0;
  background: #fff;
  border-radius: 0 0 2px 2px;
}
</style>