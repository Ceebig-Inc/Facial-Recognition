package org.jeecg.modules.utils;

import org.jeecg.modules.fam.zkteco.service.IFamZKTecoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;


/**
 * @author On1on
 * @Description: 图片压缩工具类
 * @author: On1on
 * @Date: 2024年10月15日 15:15:22
 */
@Component
public class ZKTecoUtils {

    @Autowired
    private IFamZKTecoService famZKTecoService;


    /**
     * 字符串转Map
     */
    public Map<String, String> parseStringToMap(String input) {
        Map<String, String> resultMap = new HashMap<>();

        input = input.replaceAll("\\s+", "");

        String[] keyValuePairs = input.split(",");

        for (String pair : keyValuePairs) {
            String[] keyValue = pair.split("=");

            if (keyValue.length == 2) {
                resultMap.put(keyValue[0], keyValue[1]);
            }
        }

        return resultMap;
    }

    /**
     * 命令转换工具方法
     */
    public void generateCommand(String cmdDesc, String action, String table, Map<String, String> details, String sn) {
        Integer cmdId = famZKTecoService.generateCmdId();

        StringBuilder command = new StringBuilder();
        // 构建命令前缀：C:${CmdID}:DATA ${Operation}
        command.append("C:").append(cmdId).append(":").append(cmdDesc).append(" ").append(action).append(" ").append(table).append(" ");
        // 拼接命令详细内容
        for (Map.Entry<String, String> entry : details.entrySet()) {
            command.append(entry.getKey()).append("=").append(entry.getValue()).append(" ");
        }
        // 添加换行符
        command.append("\n");

        //FamZKTeco zkTecoCmd = new FamZKTeco();
        //zkTecoCmd.setSn(sn);
        //zkTecoCmd.setCmdId(cmdId);
        //zkTecoCmd.setCmd(command.toString());
        //famZKTecoService.save(zkTecoCmd);
    }

    /**
     * 时间规则转换工具方法
     */
    public void generateTimeRule(int timezoneId, int[] days, String[][] timeRanges,
                                 Date startTime, Date endTime) {
        Integer cmdId = famZKTecoService.generateCmdId();

        StringBuilder result = new StringBuilder();
        result.append("C:").append(cmdId).append(":").append("DATA UPDATE timezone TimezoneId=").append(timezoneId).append("\t");

        // 遍历一周（0 到 6，表示星期日到星期六）
        for (int i = 0; i < 7; i++) {
            String prefix = getDayPrefix(i + 1);

            // 判断当前星期是否在 days 数组中
            int finalI = i;
            boolean isDayInDays = Arrays.stream(days).anyMatch(day -> day == (finalI + 1));

            // 生成1, 2, 3时间段
            for (int j = 0; j < 3; j++) {
                if (isDayInDays && j < timeRanges.length) {
                    String[] timeRange = timeRanges[j];
                    String startTimeStr = timeRange[0];
                    String endTimeStr = timeRange[1];

                    // 将时间段转换为相应的时间值
                    int timeValue = convertToTimeFormat(startTimeStr, endTimeStr);
                    result.append(prefix).append(j + 1).append("=").append(timeValue).append("\t");
                } else {
                    // 如果当前星期不在days数组中或者没有时间段，设置为0
                    result.append(prefix).append(j + 1).append("=0").append("\t");
                }
            }
        }

        // 添加节假日时间规则 Hol1, Hol2, Hol3
        for (int k = 1; k <= 3; k++) {
            for (int j = 1; j <= 3; j++) {
                result.append("Hol").append(k).append("Time").append(j).append("=0").append("\t");
            }
        }

        // 如果提供了有效的开始和结束时间，添加它们
        if (endTime != null) {
            int encodedStartTime = encodeDateToTime(startTime);
            int encodedEndTime = encodeDateToTime(endTime);
            result.append("StartTime=").append(encodedStartTime).append("\t").append("EndTime=").append(encodedEndTime);
        } else {
            result.append("StartTime=").append("\t").append("EndTime=");
        }

        // 保存生成的命令
        //FamZKTeco zkTecoCmd = new FamZKTeco();
        //zkTecoCmd.setSn("All");
        //zkTecoCmd.setCmdId(cmdId);
        //zkTecoCmd.setCmd(result.toString());
        //famZKTecoService.save(zkTecoCmd);
    }

    public int convertToTimeFormat(String startTime, String endTime) {
        String[] startParts = startTime.split(":");
        String[] endParts = endTime.split(":");

        int start = Integer.parseInt(startParts[0]) * 100 + Integer.parseInt(startParts[1]);
        int end = Integer.parseInt(endParts[0]) * 100 + Integer.parseInt(endParts[1]);

        return (start << 16) + end;
    }

    private String getDayPrefix(int day) {
        switch (day) {
            case 1:
                return "SunTime";
            case 2:
                return "MonTime";
            case 3:
                return "TueTime";
            case 4:
                return "WedTime";
            case 5:
                return "ThuTime";
            case 6:
                return "FriTime";
            case 7:
                return "SatTime";
            default:
                return "Hol";
        }
    }

    /**
     * Date 类型转换为有效期编码
     */
    public int encodeDateToTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);
        return encodeTime(year, month, day, hour, minute, second);
    }

    // 熵基算法：有效期转换
    public int encodeTime(int year, int mon, int day, int hour, int min, int sec) {
        int tt;
        tt = ((year - 2000) * 12 * 31 + ((mon - 1) * 31) + day - 1) * (24 * 60 * 60)
                + (hour * 60 + min) * 60 + sec;
        return tt;
    }

    public static String calculateTimeDifference() {
        // 获取当前时间的Unix时间戳
        Instant now = Instant.now();
        long currentTimestamp = now.getEpochSecond();

        // 获取当年1月1日00:00:00的Unix时间戳
        LocalDate yearStart = LocalDate.of(now.atZone(ZoneId.systemDefault()).getYear(), 1, 1);
        Instant yearStartInstant = yearStart.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
        long yearStartTimestamp = yearStartInstant.getEpochSecond();

        // 计算两个时间点之间的秒数差
        long differenceInSeconds = currentTimestamp - yearStartTimestamp;

        // 构建结果字符串

        return now.atZone(ZoneId.systemDefault()).getYear() + String.format("%08d", differenceInSeconds);
    }
}