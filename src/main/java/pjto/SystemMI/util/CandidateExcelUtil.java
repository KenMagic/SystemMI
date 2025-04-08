package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pjto.SystemMI.model.Candidate;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class CandidateExcelUtil {
    private static final String[] CANDIDATE_LIST_HEADER = {
            "No.", "Candidate ID", "Full Name", "Email", "Phone", "Date of Birth",
            "Gender", "Status", "Applied Job", "Skills", "Note"
    };

    public static ByteArrayInputStream exportCandidateList(List<Candidate> candidateList) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Candidate List");
            CreationHelper createHelper = workbook.getCreationHelper();

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Date Cell Style
            CellStyle dateCellStyle = workbook.createCellStyle();
            dateCellStyle.setAlignment(HorizontalAlignment.CENTER);
            dateCellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

            // Create Header Row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < CANDIDATE_LIST_HEADER.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(CANDIDATE_LIST_HEADER[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill Candidate Data
            int rowIndex = 1;
            int indexNo = 1;
            for (Candidate candidate : candidateList) {
                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(indexNo++); // No.
                row.createCell(1).setCellValue(candidate.getCandidatesID()); // Candidate ID
                row.createCell(2).setCellValue(candidate.getFullName()); // Full Name
                row.createCell(3).setCellValue(candidate.getEmail()); // Email
                row.createCell(4).setCellValue(candidate.getPhoneNumber()); // Phone

                // Date of Birth
                Cell dobCell = row.createCell(5);
                if (candidate.getDateOfBirth() != null) {
                    dobCell.setCellValue(candidate.getDateOfBirth());
                    dobCell.setCellStyle(dateCellStyle);
                }

                row.createCell(6).setCellValue(candidate.getGender()); // Gender
                row.createCell(7).setCellValue(candidate.getStatus()); // Status
                row.createCell(8).setCellValue(
                        candidate.getJob() != null ? candidate.getJob().getTitle() : "N/A"
                );
                // Skills
                row.createCell(9).setCellValue(
                        candidate.getSkills() != null ? String.join(", ", candidate.getSkills().stream().map(skill -> skill.getSkill().getName()).toList()) : ""
                );

                row.createCell(10).setCellValue(candidate.getNote()); // Note
            }

            // Auto-size columns
            for (int i = 0; i < CANDIDATE_LIST_HEADER.length; i++) {
                //sheet.autoSizeColumn(i);
                ExcelUtil.autoSizeColumn(sheet, i, CANDIDATE_LIST_HEADER[i].length());
            }

            // Enable Filter
            sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, CANDIDATE_LIST_HEADER.length - 1));

            // Write Output
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }
}
