<template>
  <div class="page-header-index-wide">
    <a-row :gutter="24">
      <a-col :sm="24" :md="12" :xl="6" :style="{ marginBottom: '24px' }">
        <chart-card :loading="loading" title="Total Users" :total="employeeCount + visitorCount | NumberFormat">
          <div>
            <mini-bar :dataSource=totalPersonList :height="50" />
          </div>
          <template slot="footer">
            <span>
              Employee: <span>{{ employeeCount | NumberFormat }}</span>
            </span>
            <span style="margin-left: 20px;">
              Visitor: <span>{{ visitorCount | NumberFormat }}</span>
            </span>
          </template>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="6" :style="{ marginBottom: '24px' }">
        <chart-card :loading="loading" title="Total Devices" :total="entranceCount + gateCount | NumberFormat">
          <div>
            <mini-progress color="rgb(19, 194, 194)" :target="(entranceCount + gateCount) / 2"
              :percentage="(entranceCount + gateCount) / 2" :height="8" />
          </div>
          <template slot="footer">
            <span>
              Gate: <span>{{ gateCount | NumberFormat }}</span>
            </span>
            <span style="margin-left: 20px;">
              Entrance: <span>{{ entranceCount | NumberFormat }}</span>
            </span>
          </template>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="6" :style="{ marginBottom: '24px' }">
        <chart-card :loading="loading" title="Total Permission Groups"
          :total="expiredPrGroupCount + activePrGroupCount | NumberFormat">
          <div>
            <mini-progress color="red" :target="expiredPoint * 100" :percentage="expiredPoint * 100" :height="8" />
          </div>
          <template slot="footer">expired<span style="color: red;"> {{ expiredPrGroupCount | NumberFormat
              }}</span></template>
        </chart-card>
      </a-col>
      <a-col :sm="24" :md="12" :xl="6" :style="{ marginBottom: '24px' }">
        <chart-card :loading="loading" title="Today's Remote Door Open Count"
          :total="todayRemoteOpenCount | NumberFormat">
          <div>
            <trend v-if="YoYPoint < 0" flag="down">
              <span slot="term">Daily YoY Comparison</span>
              {{ YoYPoint + '%' | NumberFormat }}
            </trend>
            <trend v-else flag="up">
              <span slot="term">Daily YoY Comparison</span>
              {{ YoYPoint + '%' | NumberFormat }}
            </trend>
          </div>
          <template slot="footer">Administrator</template>
        </chart-card>
      </a-col>
    </a-row>

    <a-card :loading="logLoading" :bordered="false" :body-style="{ padding: '0' }">
      <div class="salesCard">
        <a-tabs default-active-key="1" size="large" :tab-bar-style="{ marginBottom: '24px', paddingLeft: '16px' }">
          <div class="extra-wrapper" slot="tabBarExtraContent">
            <div class="extra-item">
              <a @click="selectLogsDate('day')">Week</a>
              <a @click="selectLogsDate('month')">Month</a>
              <a @click="selectLogsDate('year')">Year</a>
            </div>
          </div>
          <a-tab-pane tab="Door Access Logs" key="1">
            <a-row>
              <a-col :xl="16" :lg="12" :md="12" :sm="24" :xs="24">
                <bar title="Trend History" :dataSource="barData" />
              </a-col>
              <a-col :xl="8" :lg="12" :md="12" :sm="24" :xs="24">
                <rank-list title="Device Access Ranking" :list="rankList" />
              </a-col>
            </a-row>
          </a-tab-pane>
        </a-tabs>
      </div>
    </a-card>
  </div>
</template>

<script>
import ChartCard from '@/components/ChartCard'
import ACol from "ant-design-vue/es/grid/Col"
import ATooltip from "ant-design-vue/es/tooltip/Tooltip"
import MiniArea from '@/components/chart/MiniArea'
import MiniBar from '@/components/chart/MiniBar'
import MiniProgress from '@/components/chart/MiniProgress'
import RankList from '@/components/chart/RankList'
import Bar from '@/components/chart/Bar'
import LineChartMultid from '@/components/chart/LineChartMultid'
import HeadInfo from '@/components/tools/HeadInfo.vue'

import Trend from '@/components/Trend'
import { getAction } from '@api/manage'



export default {
  name: "IndexChart",
  components: {
    ATooltip,
    ACol,
    ChartCard,
    MiniArea,
    MiniBar,
    MiniProgress,
    RankList,
    Bar,
    Trend,
    LineChartMultid,
    HeadInfo
  },
  data() {
    return {
      weekDays: ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'],
      monthNames: ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'],
      currentYear: new Date().getFullYear(),
      weekLogsList: [],
      monthLogsList: [],
      yearLogsList: [],
      weekRankList: [],
      monthRankList: [],
      yearRankList: [],
      totalPersonList: [],
      employeeCount: 0,
      visitorCount: 0,
      entranceCount: 0,
      gateCount: 0,
      expiredPrGroupCount: 0,
      activePrGroupCount: 0,
      expiredPoint: 0,
      todayRemoteOpenCount: 0,
      YoYPoint: 0,
      loading: true,
      logLoading: true,
      center: null,
      rankList: [],
      barData: [],
      loginfo: {},
      visitFields: ['ip', 'visit'],
      visitInfo: [],
      indicator: <a-icon type="loading" style="font-size: 24px" spin />,
      url: {
        queryTotalInfo: "/dashboard/getTotalInfo",
        queryLogsInfo: "/dashboard/getLogsInfo",
      }
    }
  },
  created() {
    this.initInfo();
  },
  methods: {
    initInfo() {
      this.getTotalInfo()
      this.getLogInfo(1)
    },
    getTotalInfo() {
      getAction(this.url.queryTotalInfo).then(res => {
        if (res.success) {
          this.totalPersonList = []
          let data = res.result
          this.employeeCount = data.employeeCount
          this.visitorCount = data.visitorCount
          this.entranceCount = data.entranceCount
          this.gateCount = data.gateCount
          this.expiredPrGroupCount = data.expiredPrGroupCount
          this.activePrGroupCount = data.activePrGroupCount
          this.expiredPoint = this.expiredPrGroupCount / (this.expiredPrGroupCount + this.activePrGroupCount)
          this.todayRemoteOpenCount = data.todayRemoteOpenCount
          if (!data.yesterdayRemoteOpenCount || data.yesterdayRemoteOpenCount === 0) {
            if (data.todayRemoteOpenCount === 0) {
              this.YoYPoint = 0
            } else {
              this.YoYPoint = 100
            }
          } else {
            this.YoYPoint = ((data.todayRemoteOpenCount - data.yesterdayRemoteOpenCount) / data.yesterdayRemoteOpenCount) * 100
          }
          this.totalPersonList.push({
            x: 'Employee',
            total: data.employeeCount
          })
          this.totalPersonList.push({
            x: 'Visitor',
            total: data.visitorCount
          })
        } else {
          this.$message.error(res.message)
        }
      }).finally(() => {
        this.loading = false
      })
    },
    getLogInfo(type) {
      this.logLoading = true
      getAction(this.url.queryLogsInfo, { type: type }).then(res => {
        if (res.success) {
          if (type === 1) {
            this.weekRankList = res.result.devRankList
            this.weekLogsList = res.result.logsList
          } else if (type === 2) {
            this.monthRankList = res.result.devRankList
            this.monthLogsList = res.result.logsList
          } else {
            this.yearRankList = res.result.devRankList
            this.yearLogsList = res.result.logsList
          }
        } else {
          this.$message.error(res.message)
        }
      }).finally(() => {
        this.resetData(type)
        this.logLoading = false
      })
    },
    resetData(type) {
      let tmpRankMap = null
      let that = this
      that.rankList = []
      that.barData = []

      if (type === 1) {
        tmpRankMap = that.weekRankList;
        const processedList = that.weekLogsList.map((total, index) => {
          return {
            x: that.weekDays[index],
            y: total
          };
        });
        that.barData = processedList;
      } else if (type === 2) {
        tmpRankMap = that.monthRankList;
        const processedList = that.monthLogsList.map((total, index) => {
          return {
            x: that.monthNames[index],
            y: total
          };
        });
        that.barData = processedList;
      } else if (type === 3) {
        tmpRankMap = that.yearRankList;
        const years = Array.from({ length: 5 }, (_, index) => that.currentYear - index).reverse(); // 生成最近5年的数组
        const processedList = that.yearLogsList.map((total, index) => {
          return {
            x: years[index],
            y: total
          };
        });
        that.barData = processedList;
      }
      // 确保 tmpRankMap 不为空
      if (tmpRankMap) {
        // 遍历 tmpRankMap，假设是对象或 Map
        Object.entries(tmpRankMap).forEach(([key, value]) => {
          let ranItem = {
            name: key,
            total: value
          }
          that.rankList.push(ranItem);
        });
      }
    },
    selectLogsDate(type = 'day') {
      if (type === 'day') {
        this.getLogInfo(1)
      } else if (type === 'month') {
        this.getLogInfo(2)
      } else if (type === 'year') {
        this.getLogInfo(3)
      }
    }
  }
}
</script>

<style lang="less" scoped>
.circle-cust {
  position: relative;
  top: 28px;
  left: -100%;
}

.extra-wrapper {
  line-height: 55px;
  padding-right: 24px;

  .extra-item {
    display: inline-block;
    margin-right: 24px;

    a {
      margin-left: 24px;
    }
  }
}

/* 首页访问量统计 */
.head-info {
  position: relative;
  text-align: left;
  padding: 0 32px 0 0;
  min-width: 125px;

  &.center {
    text-align: center;
    padding: 0 32px;
  }

  span {
    color: rgba(0, 0, 0, .45);
    display: inline-block;
    font-size: .95rem;
    line-height: 42px;
    margin-bottom: 4px;
  }

  p {
    line-height: 42px;
    margin: 0;

    a {
      font-weight: 600;
      font-size: 1rem;
    }
  }
}
</style>