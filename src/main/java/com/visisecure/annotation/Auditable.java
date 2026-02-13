package com.visisecure.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Auditable {
    String action() default "";
    String entityType() default "";
    boolean logParameters() default true;
    boolean logResult() default true;
}
