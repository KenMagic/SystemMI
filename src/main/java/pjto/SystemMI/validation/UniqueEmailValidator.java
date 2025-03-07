package pjto.SystemMI.validation;

import jakarta.annotation.PostConstruct;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;
import pjto.SystemMI.repository.CandidateRepository;

public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {

    private CandidateRepository candidateRepository;

    @PostConstruct
    private void success()
    {
        System.out.println("loaded");
    }

    @Override
    public void initialize(UniqueEmail constraintAnnotation) {
        this.candidateRepository = (CandidateRepository) ContextProvider.getBean(CandidateRepository.class);
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null || email.isBlank()) {
            return false; // Null or blank emails are invalid
        }
        return !candidateRepository.existsByEmail(email); // Check if email already exists
    }
}
