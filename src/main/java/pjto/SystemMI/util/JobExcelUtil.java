package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pjto.SystemMI.model.Job;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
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

            // General Text Cell Style
            CellStyle textCellStyle = workbook.createCellStyle();
            textCellStyle.setWrapText(true);
            textCellStyle.setAlignment(HorizontalAlignment.GENERAL);
            textCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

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

            // Set Default Column Styles
            sheet.setDefaultColumnStyle(0, textCellStyle); // No.
            sheet.setDefaultColumnStyle(1, textCellStyle); // Job ID
            sheet.setDefaultColumnStyle(2, textCellStyle); // Title
            sheet.setDefaultColumnStyle(3, textCellStyle); // Description
            sheet.setDefaultColumnStyle(4, dateCellStyle); // Start Date
            sheet.setDefaultColumnStyle(5, dateCellStyle); // End Date
            sheet.setDefaultColumnStyle(6, textCellStyle); // Posted By
            sheet.setDefaultColumnStyle(7, currencyCellStyle); // Salary
            sheet.setDefaultColumnStyle(8, textCellStyle); // Level
            sheet.setDefaultColumnStyle(9, textCellStyle); // Address
            sheet.setDefaultColumnStyle(10, textCellStyle); // Benefits
            sheet.setDefaultColumnStyle(11, textCellStyle); // Skills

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
                row.createCell(10).setCellValue(
                        job.getBenefits() != null ? String.join(", ", job.getBenefits().stream()
                                .map(benefit -> benefit.getName()).toList()) : ""
                );
                // Skills
                row.createCell(11).setCellValue(
                        job.getSkills() != null ? String.join(", ", job.getSkills().stream()
                                .map(skill -> skill.getName()).toList()) : ""
                );
            }

            // Optimize Column Width
            for (int i = 0; i < JOB_LIST_HEADER.length; i++) {
                autoSizeColumn(sheet, i, JOB_LIST_HEADER[i].length());
            }

            // Enable Filter
            sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, JOB_LIST_HEADER.length - 1));

            // Write Output
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

    // Optimized Column Resizing Instead of Auto-Size (Performance Improvement)
    private static void autoSizeColumn(Sheet sheet, int columnIndex, int headerLength) {
        int maxNumCharactersInColumns = headerLength + 5; // Extra padding for filter
        for (int i = sheet.getFirstRowNum(); i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                Cell cell = row.getCell(columnIndex);
                if (cell != null) {
                    int length = cell.toString().length();
                    if (length > maxNumCharactersInColumns) {
                        maxNumCharactersInColumns = length;
                    }
                }
            }
        }
        int width256 = (int) Math.floor((maxNumCharactersInColumns * Units.DEFAULT_CHARACTER_WIDTH + 5)
                / Units.DEFAULT_CHARACTER_WIDTH * 256);
        sheet.setColumnWidth(columnIndex, Math.min(width256, 255 * 256)); // Max width in Excel
    }
}
