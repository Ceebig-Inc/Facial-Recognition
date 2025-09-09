package org.jeecg.modules.utils;

import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Method;

/**
 * @author On1on
 */
@Slf4j
public class AppendStarUtils {
    // 用于字段模糊查询
    private static final String STAR = "*";
    // 前缀get
    private static final String GET = "get";
    // 前缀set
    private static final String SET = "set";

    /**
     * 给属性值前后加*号
     *
     * @param bean 实体对象
     * @param attributeNames 属性名组
     */
    public static void appendStar(Object bean, String... attributeNames) {
        try {
            for (String attributeName : attributeNames) {
                // 属性首字母大写
                String methodName = attributeName.substring(0, 1).toUpperCase() + attributeName.substring(1);
                // 获取属性get方法
                Method getMethod = bean.getClass().getMethod(GET + methodName, null);
                // 获取属性值
                Object value1 = getMethod.invoke(bean, null);
                if (value1 != null) {
                    // 拼接*号
                    String value2 = new StringBuilder(STAR).append(value1.toString()).append(STAR).toString();
                    // 获取属性set方法
                    Method setMethod = bean.getClass().getMethod(SET + methodName, String.class);
                    // 执行set方法
                    setMethod.invoke(bean, value2);
                }
            }
        } catch (Exception e) {
            log.info("拼接*号出错");
            e.printStackTrace();
        }
    }
}
