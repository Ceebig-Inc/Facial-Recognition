<template>
  <a-card :bordered="false" class="pr-serach-container">
    <!-- Search Area -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="3" :lg="4" :md="5" :sm="12">
            <j-dict-select-tag placeholder="Please select a search method" v-model="prSerachType"
              dictCode="pr_serach_type" />
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24" v-if="prSerachType == 1">
            <JSelectDev :buttons="false" returnId v-model="serachDev"></JSelectDev>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24" v-if="prSerachType == 2">
            <JSelectMultiUser :buttons="false" returnId v-model="serachUser" />
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24" v-if="prSerachType == 3">
            <j-select-ex-person :buttons="false" returnId v-model="serachUser" />
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">Search</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">Reset</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- Search Area - END -->
    <a-spin class="pr-rst-container" v-if="prSerachType == 1" :spinning="loading">
      <a-form>
        <a-form-item label="Within 7 days" :label-col="labelCol" :wrapper-col="wrapperCol">
          <!-- Name Department Employee ID -->
          <a-table bordered :columns="clsDevUser" :data-source="devUsers"> </a-table>
        </a-form-item>
      </a-form>
    </a-spin>
    <a-spin class="pr-rst-container" v-else :spinning="loading">
      <a-form>
        <a-form-item label="Within 7 days" :label-col="labelCol" :wrapper-col="wrapperCol">
          <a-tabs default-active-key="1" class="form-tabs">
            <a-tab-pane key="1" tab="Devices with Door Access">
              <!-- Device Location Daily Access Plan Holiday Access Plan -->
              <a-table bordered :columns="clsUserDev" :data-source="userDevs"> </a-table>
            </a-tab-pane>
            <a-tab-pane key="2" tab="Associated Permission Groups" force-render>
              <!-- Permission Group Name Daily Access Plan Holiday Access Plan Associated Devices -->
              <a-table bordered :columns="clsUserPr" :data-source="userPrs"> </a-table>
            </a-tab-pane>
          </a-tabs>
        </a-form-item>
      </a-form>
    </a-spin>
  </a-card>
</template>

<script>
import JSelectDev from '@comp/jeecgbiz/JSelectDev'
import JSelectMultiple from '@/components/jeecg/JSelectMultiple'
import { httpAction, getAction } from '@/api/manage'
import JSelectExPerson from '@comp/jeecgbiz/JSelectExPerson'

export default {
  components: {
    JSelectDev, JSelectMultiple, JSelectExPerson
  },
  data() {
    return {
      prSerachType: 1,
      serachUser: '',
      serachDev: '',
      labelCol: { span: 3 },
      wrapperCol: { span: 14 },
      loading: false,
      url: {
        queryPrByUserId: '/pergrp/famPrUser/queryByUserId',
        queryUserByDevId: '/pergrp/famPrUser/queryUserByDevId',
        queryUserIds: '/sys/user/list',
        queryExUserIds: "/personexternal/famPersonExternal/list",
      },
      userPrs: [],
      clsUserPr: [
        {
          title: 'Permission Group Name',
          dataIndex: 'name',
          key: 'name',
        },
        {
          title: 'Daily Access Plan',
          dataIndex: 'normalPlan',
          key: 'normalPlan',
        },
        {
          title: 'Holiday Access Plan',
          dataIndex: 'holidayPlan',
          key: 'holidayPlan',
        },
        {
          title: 'Device Name',
          dataIndex: 'devNameList',
          key: 'devNameList',
        },
      ],
      userDevs: [],
      clsUserDev: [
        {
          title: 'Device Name',
          dataIndex: 'name',
          key: 'name',
        },
        {
          title: 'Daily Access Plan',
          dataIndex: 'normalPlan',
          key: 'normalPlan',
        },
        {
          title: 'Holiday Access Plan',
          dataIndex: 'holidayPlan',
          key: 'holidayPlan',
        }
      ],
      devUsers: [],
      clsDevUser: [
        {
          title: 'Name',
          dataIndex: 'realname',
          key: 'realname',
        },
        {
          title: 'Department',
          dataIndex: 'orgCodeTxt',
          key: 'orgCodeTxt',
        },
      ]
    }
  },
  methods: {
    searchQuery() {
      this.loading = true;
      if (this.prSerachType == 1) {
        if (this.serachDev == "") {
          this.loading = false;
          this.$message.warning("Please select the device you want to query!")
          return
        }
        getAction(this.url.queryUserByDevId + `?devId=${this.serachDev}`).then(res => {
          if (res.success) {
            getAction(this.url.queryUserIds, { id: res.result.join(",") + "," }).then((rtData) => {
              if (rtData.success) {
                this.devUsers = rtData.result.records
              } else {
                this.devUsers = []
              }
            }).then(() => {
              getAction(this.url.queryExUserIds, { id: res.result.join(",") + "," }).then((exData) => {
                if (exData.success) {
                  let exUsers = exData.result.records
                  for (let i = 0; i < exUsers.length; i++) {
                    let exUser = {
                      realname: exUsers[i].name,
                      orgCodeTxt: "Vistor"
                    }
                    this.devUsers.push(exUser)
                  }
                }
              })
            })
          }
        }).finally(() => {
          this.loading = false;
        })
      } else {
        if (this.serachUser == "") {
          this.loading = false;
          this.$message.warning("Please select the user you want to query!")
          return
        } else if (this.serachUser.includes(",")) {
          this.loading = false;
          this.$message.warning("Multiple users are not supported for query!")
          return
        }
        getAction(this.url.queryPrByUserId + `?userId=${this.serachUser}`).then(res => {
          if (res.success) {
            this.userDevs = res.result.devList
            this.userPrs = res.result.grpList
          } else {
            this.userDevs = []
            this.userPrs = []
            this.$message.error(res.message)
          }
        }).finally(() => {
          this.loading = false;
        })
      }

    },
    searchReset() {
      this.prSerachType = 1
      this.serachUser = ''
      this.serachDev = ''
    },
  }
}
</script>

<style lang="less">
@import '~@assets/less/common.less';

.pr-serach-container {
  .ant-form-item {
    margin-bottom: 0px;

    .form-tabs {
      margin-top: -6px;
    }
  }
}
</style>
