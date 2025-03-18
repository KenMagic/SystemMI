package pjto.SystemMI.validation;

import jakarta.annotation.PostConstruct;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import pjto.SystemMI.repository.CandidateRepository;

public class UniquePhoneValidator implements ConstraintValidator<UniquePhone, String> {

    private CandidateRepository candidateRepository;

    @Override
    public void initialize(UniquePhone constraintAnnotation) {
        this.candidateRepository = (CandidateRepository) ContextProvider.getBean(CandidateRepository.class);
    }
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        return candidateRepository.findByPhone(s) == null;
    }
}
