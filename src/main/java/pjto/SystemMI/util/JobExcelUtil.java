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
import java.util.List;

public class JobExcelUtil {
    private static final String[] JOB_LIST_HEADER = {
            "No.", "Job ID", "Title", "Description", "Start Date", "End Date",
            "Posted By", "Salary Range", "Level", "Working Address", "Benefits", "Skills"
    };

    private static final String CURRENCY_FORMAT = "#,##0 [$₫-vi-VN]";

    public static ByteArrayInputStream exportJobList(List<Job> jobList) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Job List");
        CreationHelper createHelper = workbook.getCreationHelper();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final int[] maxNumCharactersInColumns = new int[JOB_LIST_HEADER.length];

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

        sheet.setDefaultColumnStyle(4, dateCellStyle);
        sheet.setDefaultColumnStyle(5, dateCellStyle);
        sheet.setDefaultColumnStyle(7, currencyCellStyle);

        // Create Header Row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < JOB_LIST_HEADER.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(JOB_LIST_HEADER[i]);
            cell.setCellStyle(headerStyle);
            maxNumCharactersInColumns[i] = JOB_LIST_HEADER[i].length() + 5;
        }

        // Fill Job Data
        int rowIndex = 1;
        int indexNo = 1;
        for (Job job : jobList) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(indexNo++);
            row.createCell(1).setCellValue(job.getId());
            row.createCell(2).setCellValue(job.getTitle());
            row.createCell(3).setCellValue(job.getDescription());
            row.createCell(4).setCellValue(job.getStartDate() != null ? job.getStartDate().toString() : "");
            row.createCell(5).setCellValue(job.getEndDate() != null ? job.getEndDate().toString() : "");
            row.createCell(6).setCellValue(job.getPostedBy());
            row.createCell(7).setCellValue(job.getSalaryRange());
            row.createCell(8).setCellValue(job.getLevel());
            row.createCell(9).setCellValue(job.getWorkingAddress());
            row.createCell(10).setCellValue(job.getBenefits());
            row.createCell(11).setCellValue(
                    job.getSkills() != null ? String.join(", ", job.getSkills().stream().map(skill -> skill.getName()).toList()) : ""
            );
        }

        // Auto-adjust column width
        for (int i = 0; i < JOB_LIST_HEADER.length; i++) {
            int width256 = (int) Math.floor((maxNumCharactersInColumns[i] * Units.DEFAULT_CHARACTER_WIDTH + 5)
                    / Units.DEFAULT_CHARACTER_WIDTH * 256);
            sheet.setColumnWidth(i, Math.min(width256, 255 * 256));
        }

        // Enable Filter
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, JOB_LIST_HEADER.length - 1));

        // Write Output
        try {
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        } finally {
            workbook.close();
            outputStream.close();
        }
    }
}
