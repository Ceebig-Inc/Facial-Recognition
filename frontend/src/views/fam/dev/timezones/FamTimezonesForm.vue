<template>
  <a-spin :spinning="confirmLoading" class="fam-dev-cfg">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="devTimezone" :rules="validatorRules" slot="detail">
        <a-row>
          <div style="margin-top: 30px;">
            <div class="title">Settings</div>
            <div class="driver"></div>
            <a-form-model-item
              label="Timezone"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="timezone"
              style="margin-bottom: 10px;"
            >
              <j-search-select-tag
                placeholder="Please select timezone"
                v-model="devTimezone.timezone"
                dict="fam_timezones,gmt_region,timezone"
                :async="true"
              />
            </a-form-model-item>
            <a-form-model-item
              label="Language"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="language"
              style="margin-bottom: 10px;"
            >
              <a-select v-model="devTimezone.language" placeholder="Please select language">
                <a-select-option value="zh-CN">Chinese</a-select-option>
                <a-select-option value="en-US">English</a-select-option>
              </a-select>
            </a-form-model-item>
            <div class="title" style="margin-top: 50px;">Daylight Saving Time</div>
            <div class="driver">
              <a-form-model-item
                label="Daylight Saving Time"
                :labelCol="labelCol"
                :wrapperCol="wrapperCol"
                prop="daylightSavingTime"
                style="margin-bottom: 10px;"
              >
                <a-radio-group v-model="devTimezone.daylightSavingTime">
                  <a-radio :value="1">Yes</a-radio>
                  <a-radio :value="0">No</a-radio>
                </a-radio-group>
              </a-form-model-item>

              <template v-if="devTimezone.daylightSavingTime === 1">
                <a-form-model-item
                  label="Start Time"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="startTime"
                  style="margin-bottom: 10px;"
                >
                  <a-date-picker
                    v-model="devTimezone.startTime"
                    show-time
                    placeholder="Select start time"
                    style="width: 100%;"
                    @change="handleStartTimeChange"
                  />
                </a-form-model-item>

                <a-form-model-item
                  label="End Time"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="endTime"
                  style="margin-bottom: 10px;"
                >
                  <a-date-picker
                    v-model="devTimezone.endTime"
                    show-time
                    placeholder="Select end time"
                    style="width: 100%;"
                    @change="handleEndTimeChange"
                  />
                </a-form-model-item>

                <a-form-model-item
                  label="Offset (s)"
                  :labelCol="labelCol"
                  :wrapperCol="wrapperCol"
                  prop="offset"
                  style="margin-bottom: 10px;"
                >
                  <a-input-number
                    v-model="devTimezone.offset"
                    :min="0"
                    placeholder="Enter offset in seconds"
                    style="width: 100%;"
                  />
                </a-form-model-item>
              </template>
            </div>
          </div>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import moment from 'moment'

export default {
  name: 'FamDevCfgMse675cForm',
  props: {
    disabled: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      devId: null,
      devSn: null,
      devTimezone: {
        timezone: null,
        language: null,
        daylightSavingTime: 0,
        startTime: null,
        endTime: null,
        offset: null
      },
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        timezone: [{ required: true, message: 'Please select timezone!' }],
        language: [{ required: true, message: 'Please select language!' }],
        daylightSavingTime: [{ required: true, message: 'Please choose whether to enable daylight saving time!' }],
        startTime: [{ required: true, message: 'Please select start time!' }],
        endTime: [{ required: true, message: 'Please select end time!' }],
        offset: [{ required: true, message: 'Please enter offset in seconds!' }]
      },
      url: {
        queryByDevId: '/dev/timezones/queryByDevId',
        update: '/dev/timezones/update'
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  methods: {
    handleStartTimeChange(date) {
      this.devTimezone.startTime = moment(date).format('YYYY-MM-DD HH:mm')
    },
    handleEndTimeChange(date) {
      this.devTimezone.endTime = moment(date).format('YYYY-MM-DD HH:mm')
    },
    edit(record) {
      this.devId = record.id
      this.devSn = record.sn
      this.queryByDevId(this.devId)
    },
    queryByDevId(devId) {
      this.confirmLoading = true
      getAction(this.url.queryByDevId + `?devId=${devId}`)
        .then(res => {
          if (res.success) {
            let data = res.result
            this.devTimezone.timezone = data.timeZone
            this.devTimezone.language = data.languageRange
            this.devTimezone.daylightSavingTime = data.enableDaylightSavingTime
            this.devTimezone.startTime = data.startTime
            this.devTimezone.endTime = data.endTime
            this.devTimezone.offset = data.offset
          }
        })
        .finally(() => {
          this.confirmLoading = false
        })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        console.log('devTimezone:', this.devTimezone)
        if (valid) {
          this.confirmLoading = true
          httpAction(
            this.url.update,
            {
              deviceId: this.devId,
              deviceSn: this.devSn,
              timeZone: this.devTimezone.timezone,
              languageRange: this.devTimezone.language,
              enableDaylightSavingTime: this.devTimezone.daylightSavingTime,
              startTime: this.devTimezone.startTime,
              endTime: this.devTimezone.endTime,
              offset: this.devTimezone.offset
            },
            'post'
          )
            .then(res => {
              if (res.success) {
                this.$message.success('Configuration successful!')
                this.$emit('ok')
              } else {
                this.$message.warning('Configuration failed!')
              }
            })
            .finally(() => {
              this.confirmLoading = false
            })
        } else {
          console.log('Validation failed')
        }
      })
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
    background-color: #ddd;
    margin-bottom: 8px;
  }

  .ant-form-item {
    margin-bottom: 0px;

    .ant-form-item-label > label {
      font-weight: 600;
    }
  }
}
</style>

