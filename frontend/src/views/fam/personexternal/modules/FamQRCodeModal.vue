<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    cancelText="Close"
    :confirmLoading="loading"
    :okText="qrText ? 'Send' : 'Generate'"
  >
    <div class="qr-code-container">
      <!-- 人员信息卡片 -->
      <a-card class="person-info-card" size="small">
        <div class="person-header">
          <a-avatar :size="64" icon="user" :src="face" class="person-avatar" />
          <div class="person-details">
            <h3 class="person-name">{{ personRecord.name || 'Unknown' }}</h3>
            <p class="person-email">{{ personRecord.email || 'No email' }}</p>
            <p class="person-phone">{{ formatPhone(personRecord.phone) || 'No phone' }}</p>
          </div>
        </div>
      </a-card>

      <!-- 二维码展示区域 -->
      <a-card class="qr-code-card" size="small">
        <div class="qr-code-section">
          <h4 class="qr-code-title">Access QR Code</h4>
          <div class="qr-code-wrapper">
            <div v-if="qrText" @click="saveQRCode">
              <vue-qr
                ref="qrCode"
                :text="qrText"
                :size="160"
                :margin="10"
                :logoSrc="logo"
                :logoScale="0.2"
                :correctLevel="2"
                colorDark="#4a76b5"
                colorLight="#fff"
              />
            </div>
            <div v-else>
              <a-empty description="No QR code available, please generate first" />
            </div>
          </div>
          <p class="qr-code-description">
            Scan this QR code to grant access permission
          </p>
        </div>
      </a-card>

      <!-- 发送说明 -->
      <a-alert
        v-if="qrText"
        message="Ready to Send"
        description="Click 'Send' to transmit the access QR code to the specified recipient."
        type="info"
        show-icon
        class="send-alert"
      />
    </div>
  </j-modal>
</template>

<script>
import { getFileAccessHttpUrl } from '@/api/manage'
import { httpAction } from '@/api/manage'
import VueQr from 'vue-qr'

export default {
  name: 'FamQRCodeModal',
  components: { VueQr },
  data() {
    return {
      title: 'QR Code - Access Management',
      width: 600,
      visible: false,
      personRecord: {},
      qrText: '',
      face: '',
      logo: require('@/assets/logo.png'),
      loading: false,
      url: {
        generate: '/personexternal/famPersonExternal/qrCode/generate',
        send: '/personexternal/famPersonExternal/qrCode/send'
      }
    }
  },
  methods: {
    open(record) {
      this.personRecord = record || {}
      this.visible = true
      this.face = getFileAccessHttpUrl(this.personRecord.faceUri)
      this.qrText = this.personRecord.qrCode
      this.title = `QR Code - ${record.name || 'External Person'}`
    },
    close() {
      this.$emit('close')
      this.visible = false
      this.personRecord = {}
      this.qrText = ''
    },
    handleSend() {
      this.loading = true
      try {
        const img = this.$refs.qrCode.$el
        if (!img || !img.src) {
          this.$message.error('未找到二维码图片')
          return
        }
        const base64 = img.src

        const params = {
          email: this.personRecord.email,
          qrCode: base64
        }
        httpAction(this.url.send, params, 'post')
          .then(res => {
            if (res.success) {
              this.$message.success('QR Code sent successfully!')
            } else {
              this.$message.warning(res.message)
            }
          })
          .finally(() => {
            this.loading = false
          })
      } catch (error) {
        console.error('Failed to send QR code:', error)
        this.$message.error('Failed to send QR code. Please try again.')
      }
    },
    handleOk() {
      if (this.qrText) {
        this.handleSend()
      } else {
        this.handleGenerate()
      }
    },
    handleGenerate() {
      this.loading = true
      const params = {
        id: this.personRecord.id
      }
      httpAction(this.url.generate, params, 'post')
        .then(res => {
          if (res.success) {
            this.qrText = res.result
            this.personRecord.qrCode = res.result
          } else {
            this.$message.warning(res.message)
          }
        })
        .finally(() => {
          this.loading = false
        })
    },
    saveQRCode() {
      const img = this.$refs.qrCode.$el
      if (!img || !img.src) {
        this.$message.error('未找到二维码图片')
        return
      }
      const link = document.createElement('a')
      link.href = img.src
      link.download = 'qrcode.png'
      link.click()
    },
    handleCancel() {
      this.close()
    },
    formatPhone(phone) {
      if (!phone || phone.length !== 10 || !/^\d+$/.test(phone)) {
        return phone
      }
      return `(${phone.slice(0, 3)}) ${phone.slice(3, 6)}-${phone.slice(6)}`
    }
  }
}
</script>

<style scoped>
.qr-code-container {
  padding: 16px;
}

.person-info-card {
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.person-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.person-avatar {
  flex-shrink: 0;
}

.person-details {
  flex: 1;
}

.person-name {
  margin: 0 0 8px 0;
  color: #1890ff;
  font-size: 18px;
  font-weight: 600;
}

.person-email,
.person-phone {
  margin: 4px 0;
  color: #666;
  font-size: 14px;
}

.qr-code-card {
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.qr-code-section {
  text-align: center;
  padding: 20px;
}

.qr-code-title {
  margin-bottom: 16px;
  color: #333;
  font-size: 16px;
  font-weight: 600;
}

.qr-code-wrapper {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 2px dashed #d9d9d9;
  height: 200px;
}

.qr-code-description {
  margin: 0;
  color: #666;
  font-size: 14px;
  font-style: italic;
}

.send-alert {
  border-radius: 6px;
}
</style>
