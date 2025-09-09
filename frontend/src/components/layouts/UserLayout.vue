<template>
  <div id="userLayout" :class="['user-layout-wrapper', device]">
    <div class="container">
      <div class="c-left">
        <div class="text-box">
          <p>
            <img src="../../assets/home.png" style="width: 550px; height: auto;" />
            <!-- <span class="text1">FacePass</span> -->
          </p>
        </div>
      </div>
      <div class="c-right">
        <route-view></route-view>
      </div>
    </div>
  </div>
</template>

<script>
import RouteView from '@/components/layouts/RouteView'
import { mixinDevice } from '@/utils/mixin.js'

export default {
  name: 'UserLayout',
  components: { RouteView },
  mixins: [mixinDevice],
  data() {
    return {}
  },
  mounted() {
    document.body.classList.add('userLayout')
  },
  beforeDestroy() {
    document.body.classList.remove('userLayout')
  }
}
</script>

<style lang="less" scoped>
#userLayout.user-layout-wrapper {
  height: 100%;

  &.mobile {
    .container {
      .main {
        max-width: 368px;
        width: 98%;
      }
    }
  }

  .container {
    width: 100%;
    min-height: 100%;
    background: #000000;
    position: relative;
    display: flex;
    .c-left {
      flex: 1;
      position: relative;
      .text-box {
        color: #f0f0f0;
        position: absolute;
        top: 50%;
        right: 20px;
        transform: translateY(-50%);
        width: 76%;
        p {
          margin: 0;
          font-size: 55px;
          letter-spacing: 2px;
          img {
            width: 48px;
            height: 48px;
            margin-right: 10px;
          }
          .text1 {
            color: #3c61ab;
            font-weight: 500;
            font-family:'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
          }
          .text2 {
            color: #c5c5c5;
            font-size: 32px;
          }
          i {
            color: #b2abab69;
            margin: 0 15px;
          }
        }
      }
    }
    .c-right {
      flex: 1;
      position: relative;
      /deep/ .ant-tabs-tab {
        font-size: 24px;
      }
      /deep/ .ant-tabs-ink-bar {
        width: 100px;
      }
    }

    a {
      text-decoration: none;
    }

    .top {
      text-align: center;

      .header {
        height: 44px;
        line-height: 44px;

        .badge {
          position: absolute;
          display: inline-block;
          line-height: 1;
          vertical-align: middle;
          margin-left: -12px;
          margin-top: -10px;
          opacity: 0.8;
        }

        .logo {
          height: 44px;
          vertical-align: top;
          margin-right: 16px;
          border-style: none;
        }

        .title {
          font-size: 33px;
          color: rgba(0, 0, 0, 0.85);
          font-family: 'Chinese Quote', -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB',
            'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji',
            'Segoe UI Symbol';
          font-weight: 600;
          position: relative;
          top: 2px;
        }
      }

      .desc {
        font-size: 14px;
        color: rgba(0, 0, 0, 0.45);
        margin-top: 12px;
        margin-bottom: 40px;
      }
    }

    .main {
      width: 510px;
      padding: 40px 60px;
      background: #ffffff;
      border-radius: 14px;
      box-shadow: 0 0.02667rem 0.05333rem 0 rgba(51, 51, 51, 0.08);
      position: relative;
      top: 50%;
      transform: translateY(-50%);
    }

    .footer {
      position: absolute;
      width: 100%;
      bottom: 0;
      padding: 0 16px;
      margin: 48px 0 24px;
      text-align: center;

      .links {
        margin-bottom: 8px;
        font-size: 14px;

        a {
          color: rgba(0, 0, 0, 0.45);
          transition: all 0.3s;

          &:not(:last-child) {
            margin-right: 40px;
          }
        }
      }

      .copyright {
        color: rgba(0, 0, 0, 0.45);
        font-size: 14px;
      }
    }
  }
}
</style>

