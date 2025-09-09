<template>
  <j-modal :title="title" :width="width" :visible="visible" switchFullscreen @cancel="handleCancel" cancelText="Close"
    :footer="null">
    <capture-modal ref="TakePhotos" @refreshData="refreshData" />
  </j-modal>
</template>

<script>

import CaptureModal from './modal/CaptureModal.vue'

export default {
  name: 'Capture',
  components: {
    CaptureModal
  },
  data() {
    return {
      title: '',
      width: 896,
      visible: false,
      disableSubmit: false
    }
  },
  methods: {
    refreshData(src) {
      this.$emit('refreshData', src)
      this.close()
    },
    open() {
      this.visible = true
    },
    close() {
      this.visible = false;
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>