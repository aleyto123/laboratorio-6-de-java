package com.tecsup.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.tecsup.service.ProductoService.*(..))")
    public void antes(JoinPoint joinPoint) {
        System.out.println("Ejecutando: " + joinPoint.getSignature().getName());
    }

    @AfterReturning("execution(* com.tecsup.service.ProductoService.*(..))")
    public void despues(JoinPoint joinPoint) {
        System.out.println("Finalizo: " + joinPoint.getSignature().getName());
    }
}
