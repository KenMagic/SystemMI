package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pjto.SystemMI.model.Job;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class JobExcelUtil {
    private static final String[] JOB_LIST_HEADER = {
            "No.", "Job ID", "Title", "Description", "Start Date", "End Date",
            "Posted By", "Salary Range", "Level", "Working Address", "Benefits", "Skills"
    };

    private static final String CURRENCY_FORMAT = "#,##0 [$₫-vi-VN]";

    public static ByteArrayInputStream exportJobList(List<Job> jobList) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Job List");
            CreationHelper createHelper = workbook.getCreationHelper();

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Text Cell Style
            CellStyle textCellStyle = workbook.createCellStyle();
            textCellStyle.setWrapText(true);

            // Date Cell Style
            CellStyle dateCellStyle = workbook.createCellStyle();
            dateCellStyle.setAlignment(HorizontalAlignment.CENTER);
            dateCellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

            // Currency Cell Style
            CellStyle currencyCellStyle = workbook.createCellStyle();
            currencyCellStyle.setAlignment(HorizontalAlignment.RIGHT);
            currencyCellStyle.setDataFormat(createHelper.createDataFormat().getFormat(CURRENCY_FORMAT));

            // Create Header Row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < JOB_LIST_HEADER.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(JOB_LIST_HEADER[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill Job Data
            int rowIndex = 1;
            int indexNo = 1;
            for (Job job : jobList) {
                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(indexNo++); // No.

                row.createCell(1).setCellValue(job.getId()); // Job ID
                row.createCell(2).setCellValue(job.getTitle()); // Title
                row.createCell(3).setCellValue(job.getDescription()); // Description

                // Start Date
                Cell startDateCell = row.createCell(4);
                if (job.getStartDate() != null) {
                    startDateCell.setCellValue(job.getStartDate());
                    startDateCell.setCellStyle(dateCellStyle);
                }

                // End Date
                Cell endDateCell = row.createCell(5);
                if (job.getEndDate() != null) {
                    endDateCell.setCellValue(job.getEndDate());
                    endDateCell.setCellStyle(dateCellStyle);
                }

                row.createCell(6).setCellValue(job.getPostedBy()); // Posted By

                // Salary Range
                Cell salaryCell = row.createCell(7);
                salaryCell.setCellValue(job.getSalaryRange());
                salaryCell.setCellStyle(currencyCellStyle);

                row.createCell(8).setCellValue(job.getLevel()); // Level
                row.createCell(9).setCellValue(job.getWorkingAddress()); // Address
                row.createCell(10).setCellValue(job.getBenefits()); // Benefits

                // Skills
                row.createCell(11).setCellValue(
                        job.getSkills() != null ? String.join(", ", job.getSkills().stream()
                                .map(skill -> skill.getName()).toList()) : ""
                );
            }

            // Auto-size columns for better readability
            for (int i = 0; i < JOB_LIST_HEADER.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Enable Filter
            sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, JOB_LIST_HEADER.length - 1));

            // Write Output
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }
}
