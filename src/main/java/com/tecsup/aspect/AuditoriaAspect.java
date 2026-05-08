package com.tecsup.aspect;

import com.tecsup.exception.ForbiddenException;
import com.tecsup.exception.UnauthorizedException;
import com.tecsup.model.Producto;
import com.tecsup.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Aspect
@Component
public class AuditoriaAspect {

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private HttpServletRequest request;

    private final Map<String, String> usuarios = Map.of(
            "Ricardo", "ADMIN",
            "Ana", "USER",
            "Luis", "USER"
    );

    private void validarUsuario() {
        String usuario = request.getHeader("Usuario");
        String rolHeader = request.getHeader("Rol");

        if (usuario == null || rolHeader == null) {
            throw new UnauthorizedException("Debe enviar Usuario y Rol");
        }

        String rolReal = usuarios.get(usuario);

        if (rolReal == null || !rolReal.equals(rolHeader)) {
            throw new ForbiddenException("No tiene permisos");
        }
    }

    private void validarRol(String... rolesPermitidos) {
        validarUsuario();

        String rol = request.getHeader("Rol");

        for (String permitido : rolesPermitidos) {
            if (permitido.equals(rol)) {
                return;
            }
        }

        throw new ForbiddenException("Acceso denegado");
    }

    private String obtenerUsuario() {
        String usuario = request.getHeader("Usuario");

        if (usuario == null) {
            return "ANONIMO";
        }

        String rol = usuarios.get(usuario);

        return rol != null ? usuario + " (" + rol + ")" : "DESCONOCIDO";
    }

    @Before("execution(* com.tecsup.service.ProductoService.guardar(..))")
    public void validarCrear() {
        validarRol("ADMIN");
    }

    @Before("execution(* com.tecsup.service.ProductoService.eliminar(..))")
    public void validarEliminar() {
        validarRol("ADMIN");
    }

    @Before("execution(* com.tecsup.service.ProductoService.actualizar(..))")
    public void validarActualizar() {
        validarRol("ADMIN");
    }

    @Before("execution(* com.tecsup.service.ProductoService.listar(..))")
    public void validarListar() {
        validarRol("ADMIN", "USER");
    }

    @AfterReturning(
            pointcut = "execution(* com.tecsup.service.ProductoService.guardar(..))",
            returning = "resultado"
    )
    public void auditarGuardar(JoinPoint joinPoint, Object resultado) {
        String detalle = "Se registro un producto";

        if (resultado instanceof Producto producto && producto.getId() != null) {
            detalle = "Se registro producto con ID: " + producto.getId();
        }

        auditoriaService.registrar("CREAR", joinPoint.getSignature().getName(), detalle, obtenerUsuario());
    }

    @AfterReturning("execution(* com.tecsup.service.ProductoService.eliminar(..))")
    public void auditarEliminar(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        String detalle = "Se elimino un producto";

        if (args.length > 0) {
            detalle = "Se elimino producto con ID: " + args[0];
        }

        auditoriaService.registrar("ELIMINAR", joinPoint.getSignature().getName(), detalle, obtenerUsuario());
    }

    @AfterReturning("execution(* com.tecsup.service.ProductoService.actualizar(..))")
    public void auditarActualizar(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        String detalle = "Se actualizo un producto";

        if (args.length > 0) {
            detalle = "Se actualizo producto con ID: " + args[0];
        }

        auditoriaService.registrar("ACTUALIZAR", joinPoint.getSignature().getName(), detalle, obtenerUsuario());
    }

    @AfterReturning(
            pointcut = "execution(* com.tecsup.service.ProductoService.listar(..))",
            returning = "resultado"
    )
    public void auditarListar(JoinPoint joinPoint, Object resultado) {
        String detalle = "Se listaron los productos";

        if (resultado instanceof List<?> productos) {
            detalle = "Se obtuvieron " + productos.size() + " registros";
        }

        auditoriaService.registrar("LISTAR", joinPoint.getSignature().getName(), detalle, obtenerUsuario());
    }
}
