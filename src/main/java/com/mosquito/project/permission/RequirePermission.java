package com.mosquito.project.permission;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限校验注解
 * 使用示例: @RequirePermission("activity:publish")
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {

    /**
     * 需要的权限代码
     */
    String value();

    /**
     * 权限描述（用于日志）
     */
    String description() default "";
}
