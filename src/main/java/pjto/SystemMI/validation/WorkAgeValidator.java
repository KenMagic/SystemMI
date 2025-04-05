package pjto.SystemMI.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.Period;
import java.util.Date;

public class WorkAgeValidator implements ConstraintValidator<WorkAge, Date> {

    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 65;

    @Override
    public boolean isValid(Date dateOfBirth, ConstraintValidatorContext context) {

        LocalDate birthDate = new java.sql.Date(dateOfBirth.getTime()).toLocalDate();
        LocalDate today = LocalDate.now();
        int age = Period.between(birthDate, today).getYears();

        return age >= MIN_AGE && age <= MAX_AGE;
    }
}
