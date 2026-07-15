package id.adiputera.demo.pbac.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to specify required PBAC permission codes for invoking a method.
 *
 * @author Yusuf F. Adiputera
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {

    /**
     * The permission code(s) required to execute the annotated method.
     *
     * @return Array of required permission codes.
     */
    String[] value();
}
