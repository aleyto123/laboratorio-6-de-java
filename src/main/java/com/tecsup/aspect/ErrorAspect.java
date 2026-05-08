package com.tecsup.aspect;

import com.tecsup.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ErrorAspect {

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private HttpServletRequest request;

    @AfterThrowing(
            pointcut = "execution(* com.tecsup.service.ProductoService.*(..))",
            throwing = "ex"
    )
    public void capturarError(JoinPoint joinPoint, Exception ex) {
        String metodo = joinPoint.getSignature().getName();
        String mensaje = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        String usuario = request.getHeader("Usuario") == null ? "ANONIMO" : request.getHeader("Usuario");

        System.out.println("ERROR AOP: " + mensaje);
        auditoriaService.registrar("ERROR", metodo, "Error en " + metodo + ": " + mensaje, usuario);
    }
}
