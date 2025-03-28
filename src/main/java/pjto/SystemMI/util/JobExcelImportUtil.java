package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pjto.SystemMI.model.Benefit;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.BenefitRepository;
import pjto.SystemMI.repository.SkillRepository;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class JobExcelImportUtil {
    public static List<Job> importJobList(InputStream excelFile,
                                          SkillRepository skillRepository,
                                          BenefitRepository benefitRepository) throws IOException {
        List<Job> jobs = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(excelFile);
        Sheet sheet = workbook.getSheetAt(0);

        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            Job job = new Job();
            job.setTitle(getStringCellValue(row, 1));
            job.setDescription(getStringCellValue(row, 2));
            job.setStartDate(getDateCellValue(row, 3));
            job.setEndDate(getDateCellValue(row, 4));
            job.setSalaryRange(getStringCellValue(row, 6));
            job.setLevel(getStringCellValue(row, 7));
            job.setWorkingAddress(getStringCellValue(row, 8));

            // Benefits
            String allBenefit = getStringCellValue(row, 9);
            List<Benefit> listBenefit = new ArrayList<>();
            for(String name: allBenefit.split(",")) {
                Benefit benefit = benefitRepository.findByName(name.trim());
                listBenefit.add(benefit);
            }
            job.setBenefits(listBenefit);

            // Skills
            String allSkills = getStringCellValue(row, 10);
            List<Skill> skillList = new ArrayList<>();
            for (String name : allSkills.split(",")) {
                Skill skill = skillRepository.findByName(name.trim());
                if (skill != null) {
                    skillList.add(skill);
                }
            }
            job.setSkills(skillList);

            jobs.add(job);
        }
        workbook.close();
        return jobs;
    }

    private static String getStringCellValue(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return (cell != null) ? cell.getStringCellValue().trim() : "";
    }

    private static LocalDate getDateCellValue(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return null;

        switch (cell.getCellType()) {
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) { // Ensure it's a date, not just a number
                    return cell.getLocalDateTimeCellValue().toLocalDate();
                }
                break;
            case STRING:
                try {
                    return LocalDate.parse(cell.getStringCellValue(), DateTimeFormatter.ofPattern("dd/MM/yyyy")); // Adjust format if needed
                } catch (DateTimeParseException e) {
                    System.err.println("Invalid date format: " + cell.getStringCellValue());
                }
                break;
            default:
                System.err.println("Unsupported cell type: " + cell.getCellType());
        }
        return null;
    }

    private static Long getLongCellValue(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            return (long) cell.getNumericCellValue();
        }
        return null;
    }

    private static List<String> splitCellValues(Row row, int colIndex) {
        String value = getStringCellValue(row, colIndex);
        return value.isEmpty() ? List.of() : List.of(value.split(",\\s*"));
    }
}
