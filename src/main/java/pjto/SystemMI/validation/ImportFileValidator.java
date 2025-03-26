package pjto.SystemMI.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

public class ImportFileValidator implements ConstraintValidator<ValidImportFile, MultipartFile> {
    private static String XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static String XLS_CONTENT_TYPE = "application/vnd.ms-excel";

    private static String CSV_CONTENT_TYPE = "text/csv";

    @Override
    public void initialize(ValidImportFile constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(MultipartFile multipartFile, ConstraintValidatorContext context) {
        String contentType = multipartFile.getContentType();
        assert contentType != null;
        return contentType.equals(XLSX_CONTENT_TYPE)
                || contentType.equals(XLS_CONTENT_TYPE)
                || contentType.equals(CSV_CONTENT_TYPE);
    }
}