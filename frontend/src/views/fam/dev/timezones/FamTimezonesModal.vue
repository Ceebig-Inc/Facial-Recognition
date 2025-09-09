<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :confirmLoading="confirmLoading"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="handleCancel"
    cancelText="Close"
  >
    <fam-timezones-form ref="realForm" @ok="submitCallback" :disabled="disableSubmit"></fam-timezones-form>
  </j-modal>
</template>

<script>
import FamTimezonesForm from './FamTimezonesForm'
export default {
  name: 'FamTimezonesModal',
  components: {
    FamTimezonesForm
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
    edit(record) {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit(record)
      })
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.confirmLoading = true
      this.$refs.realForm.submitForm()
      this.confirmLoading = false
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>
