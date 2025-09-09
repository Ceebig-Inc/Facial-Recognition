package org.jeecg.common.api.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 新接口统一返回对象（仅用于三方硬件返回）
 *
 * @author On1on
 */
@Data
@NoArgsConstructor
@ApiModel(value = "MoredianResult", description = "三方硬件统一返回结构")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MoredianResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码：0-正常；非0-错误 */
    @ApiModelProperty(value = "状态码", example = "0")
    @JsonProperty("result")
    private String result;

    /** 响应信息 */
    @ApiModelProperty(value = "响应信息", example = "OK")
    @JsonProperty("message")
    private String message;

    /** 响应数据 */
    @ApiModelProperty(value = "响应数据")
    @JsonProperty("data")
    private T data;

    /* ========== 快速工厂 ========== */

    public static <T> MoredianResult<T> ok(T data) {
        MoredianResult<T> r = new MoredianResult<>();
        r.setResult("0");
        r.setMessage("OK");
        r.setData(data);
        return r;
    }

    public static <T> MoredianResult<T> fail(String code, String msg) {
        MoredianResult<T> r = new MoredianResult<>();
        r.setResult(code);
        r.setMessage(msg);
        return r;
    }

    /* ========== data 节点内部类 ========== */

    @lombok.Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Data implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "是否开门：0-关闭 1-打开（考勤机不生效）", example = "1")
        @JsonProperty("isOpenDoor")
        private Integer isOpenDoor;

        @ApiModelProperty(value = "是否考勤：0-关闭 1-打开（二维码场景不支持钉钉考勤）", example = "0")
        @JsonProperty("isAttence")
        private Integer isAttence;

        @ApiModelProperty(value = "回显内容（建议 ≤10 个字符）", example = "欢迎")
        @JsonProperty("displayContent")
        private String displayContent;

        @ApiModelProperty(value = "内容背景色：1-蓝色 2-橙色", example = "1")
        @JsonProperty("bgColorType")
        private Integer bgColorType;

        @ApiModelProperty(value = "是否脱敏：0-不脱敏 1-脱敏（考勤机不生效）", example = "0")
        @JsonProperty("isFullName")
        private Integer isFullName;

        @ApiModelProperty(value = "楼层列表（仅梯控场景，云迹最多 8 个）", example = "[\"1\",\"2\"]")
        @JsonProperty("floorNoList")
        private List<String> floorNoList;

        @ApiModelProperty(value = "是否释放全部楼层：0-不释放 1-全部释放（仅梯控场景）", example = "0")
        @JsonProperty("isReleaseAllFloors")
        private Integer isReleaseAllFloors;

        @ApiModelProperty(value = "语音提示内容 ID（新增语音文件时生成）", example = "1801821527738417153")
        @JsonProperty("speakContentId")
        private Long speakContentId;

        @ApiModelProperty(value = "语音提示内容（建议 ≤10 个字符；文化屏 ≤5 个）", example = "欢迎")
        @JsonProperty("speakContent")
        private String speakContent;
    }
}