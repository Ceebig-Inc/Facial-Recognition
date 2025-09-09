<template>
  <j-modal :title="title" :width="width" :visible="visible" switchFullscreen @ok="handleOk"
    :confirmLoading="confirmLoading" :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }" @cancel="handleCancel"
    cancelText="Close">
    <fam-dev-connect-mse675c-form ref="realForm" @ok="submitCallback"
      :disabled="disableSubmit"></fam-dev-connect-mse675c-form>
  </j-modal>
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
      title: '',
      width: 800,
      visible: false,
      disableSubmit: true
    }
  },
  methods: {
    edit() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit();
      })
    },
    close() {
      this.$emit('close');
      this.visible = false;
    },
    handleOk() {
      this.confirmLoading = true;
      this.$refs.realForm.submitForm();
      this.confirmLoading = false;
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