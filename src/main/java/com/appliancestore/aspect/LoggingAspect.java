package com.appliancestore.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    
    @Pointcut("execution(* com.appliancestore.service.*.*(..))")
    public void serviceMethods() {}
    
    @Pointcut("execution(* com.appliancestore.controller.*.*(..))")
    public void controllerMethods() {}
    
    @Before("serviceMethods() || controllerMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        String username = getCurrentUsername();
        logger.debug("Method called: {} by user: {}", 
            joinPoint.getSignature().toShortString(), username);
    }
    
    @AfterReturning(pointcut = "serviceMethods() || controllerMethods()", returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        logger.debug("Method completed: {}", joinPoint.getSignature().toShortString());
    }
    
    @AfterThrowing(pointcut = "serviceMethods() || controllerMethods()", throwing = "exception")
    public void logException(JoinPoint joinPoint, Exception exception) {
        String username = getCurrentUsername();
        logger.error("Exception in method: {} by user: {} - Error: {}", 
            joinPoint.getSignature().toShortString(), username, exception.getMessage(), exception);
    }
    
    @Around("serviceMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - start;
            logger.debug("Method {} executed in {} ms", 
                joinPoint.getSignature().toShortString(), executionTime);
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - start;
            logger.error("Method {} failed after {} ms", 
                joinPoint.getSignature().toShortString(), executionTime);
            throw e;
        }
    }
    
    @Before("execution(* com.appliancestore.service.OrderService.createOrder(..))")
    public void logOrderCreation(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            logger.info("Order creation initiated for user ID: {}", args[0]);
        }
    }
    
    @Before("execution(* com.appliancestore.service.UserService.createUser(..))")
    public void logUserCreation(JoinPoint joinPoint) {
        logger.info("User registration attempt");
    }
    
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "anonymous";
    }
}


