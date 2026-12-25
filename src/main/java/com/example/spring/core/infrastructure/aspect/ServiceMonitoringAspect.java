package com.example.spring.core.infrastructure.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceMonitoringAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceMonitoringAspect.class);


    @Around("execution(* com.example.spring.core.transfer.service.TransferService.*(..))")
    public Object aroundTransfer(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;
            log.info("{} executed in {} ms", methodName, duration);

            return result;
        }
        catch (Throwable ex) {
            long duration = System.currentTimeMillis() - start;
            log.warn("{} failed after {} ms: {}", methodName, duration, ex.getMessage());
            throw ex;
        }
    }
}
