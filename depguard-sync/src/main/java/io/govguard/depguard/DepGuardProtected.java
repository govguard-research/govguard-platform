package io.govguard.depguard;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DepGuardProtected {
    String serviceId();
    int estimatedTokens() default 500;
    int maxTokensPerMinute() default 10000;
    int failureThreshold() default 3;
    long openDurationMillis() default 15000L;
}
