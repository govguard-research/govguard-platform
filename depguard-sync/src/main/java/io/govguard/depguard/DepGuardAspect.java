package io.govguard.depguard;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DepGuardAspect {

    private final DependencyGraphRegistry registry;

    public DepGuardAspect(DependencyGraphRegistry registry) {
        this.registry = registry;
    }

    @Around("@annotation(protectedConfig)")
    public Object guardExecution(ProceedingJoinPoint joinPoint, DepGuardProtected protectedConfig) throws Throwable {
        TokenBudgetBreakerState breaker = registry.registerDependency(
                protectedConfig.serviceId(),
                protectedConfig.maxTokensPerMinute(),
                protectedConfig.failureThreshold(),
                protectedConfig.openDurationMillis()
        );

        if (!registry.isPathHealthy(protectedConfig.serviceId(), protectedConfig.estimatedTokens())) {
            throw new IllegalStateException("DepGuard circuit OPEN or token budget exceeded for service: " + protectedConfig.serviceId());
        }

        try {
            Object result = joinPoint.proceed();
            breaker.recordSuccess(0);
            return result;
        } catch (Throwable ex) {
            breaker.recordFailure();
            throw ex;
        }
    }
}
