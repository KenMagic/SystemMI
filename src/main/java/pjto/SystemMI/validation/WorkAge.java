package pjto.SystemMI.validation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = WorkAgeValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface WorkAge {
    String message() default "Age must be between 18 and 65 years";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
