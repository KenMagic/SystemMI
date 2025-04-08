package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Offer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class ExcelUtil {
    private static final String[] OFFER_LIST_HEADER = {"No.", "Candidate Name", "Candidate Email", "Approved By",
            "Contract Type", "Position", "Level", "Department", "Recruiter Owner", "Interviewer", "Contract Start",
            "Contract End", "Basic Salary", "Status", "Due Date", "Interview Notes", "Notes"};

    /// Currency format: thousands separator and VND currency symbol (Example: 123,456 ₫)
    private static final String CURRENCY_FORMAT = "#,## [$₫-vi-VN]";

    public static ByteArrayInputStream exportOfferList(List<Offer> offerList) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");
        CreationHelper createHelper = workbook.getCreationHelper();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        //Header cell style
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        //Normal text cell style
        CellStyle textCellStyle = workbook.createCellStyle();
        textCellStyle.setAlignment(HorizontalAlignment.GENERAL);
        textCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        textCellStyle.setWrapText(true);

        //Numero cell style
        CellStyle numeroCellStyle = workbook.createCellStyle();
        numeroCellStyle.setAlignment(HorizontalAlignment.CENTER);
        numeroCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        //Date cell style
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setAlignment(HorizontalAlignment.CENTER);
        dateCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        dateCellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

        //Currency cell style
        CellStyle currencyCellStyle = workbook.createCellStyle();
        currencyCellStyle.setAlignment(HorizontalAlignment.RIGHT);
        currencyCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        currencyCellStyle.setDataFormat(createHelper.createDataFormat().getFormat(CURRENCY_FORMAT));

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < OFFER_LIST_HEADER.length; i++) {
            Cell headerCell = headerRow.createCell(i);
            headerCell.setCellValue(OFFER_LIST_HEADER[i]);
            headerCell.setCellStyle(headerStyle);
        }

        sheet.setDefaultColumnStyle(0, numeroCellStyle); //No.
        sheet.setDefaultColumnStyle(1, textCellStyle); //Candidate Name
        sheet.setDefaultColumnStyle(2, textCellStyle); //Candidate Email
        sheet.setDefaultColumnStyle(3, textCellStyle); //Approved By
        sheet.setDefaultColumnStyle(4, textCellStyle); // Contract Type
        sheet.setDefaultColumnStyle(5, textCellStyle); //Position
        sheet.setDefaultColumnStyle(6, textCellStyle); //Level
        sheet.setDefaultColumnStyle(7, textCellStyle); //Department
        sheet.setDefaultColumnStyle(8, textCellStyle); //Recruit Owner
        sheet.setDefaultColumnStyle(9, textCellStyle); //Interviewer
        sheet.setDefaultColumnStyle(10, dateCellStyle); //Contract Start
        sheet.setDefaultColumnStyle(11, dateCellStyle); //Contract End
        sheet.setDefaultColumnStyle(12, currencyCellStyle); //Basic Salary
        sheet.setDefaultColumnStyle(13, textCellStyle); //Status
        sheet.setDefaultColumnStyle(14, dateCellStyle); //Due Date
        sheet.setDefaultColumnStyle(15, textCellStyle); //Interview Notes
        sheet.setDefaultColumnStyle(16, textCellStyle); //Notes

        int rowIndex = 1;
        int indexNo = 1;

        for (Offer offer : offerList) {
            Row currentRow = sheet.createRow(rowIndex++);

            //No.
            currentRow.createCell(0).setCellValue(indexNo++);
            //Candidate name
            currentRow.createCell(1).setCellValue(offer.getCandidateName());
            //Candidate's email
            currentRow.createCell(2).setCellValue(offer.getEmail());
            //Approved by
            currentRow.createCell(3).setCellValue(offer.getApprover());
            //Contract type
            currentRow.createCell(4).setCellValue(offer.getContractType());
            //Position
            currentRow.createCell(5).setCellValue(offer.getPosition());
            //Level
            currentRow.createCell(6).setCellValue(offer.getLevel());
            //Department
            currentRow.createCell(7).setCellValue(offer.getDepartment());
            //Recruiter owner
            currentRow.createCell(8).setCellValue(offer.getRecruiterOwner());
            //Interviewer
            currentRow.createCell(9).setCellValue(offer.getInterviewSchedule().getInterviewer());
            //Contract start
            currentRow.createCell(10).setCellValue(offer.getContractStart());
            //Contract end
            currentRow.createCell(11).setCellValue(offer.getContractEnd());
            //Basic salary
            currentRow.createCell(12).setCellValue(offer.getBasicSalary());
            //Status
            currentRow.createCell(13).setCellValue(offer.getStatus());
            //Due date
            currentRow.createCell(14).setCellValue(offer.getDueDate());
            //Interview's notes
            currentRow.createCell(14).setCellValue(offer.getInterviewSchedule().getNote());
            //Notes
            currentRow.createCell(15).setCellValue(offer.getNotes());
        }

        // Auto-size columns
        for (int i = 0; i < OFFER_LIST_HEADER.length; i++) {
            autoSizeColumn(sheet, i, OFFER_LIST_HEADER[i].length());
        }

        //Enable filter
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, OFFER_LIST_HEADER.length - 1));

        try {
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            workbook.close();
            outputStream.close();
        }

        return null;
    }

    //Handle resizing columns instead of using autoSizeColumn. While autoSizeColumn is convenient, it's also slow
    //and the result is not really satisfactory as it does not fit the content well.
    public static void autoSizeColumn(Sheet sheet, int columnIndex, int headerLength) {
        int maxNumCharactersInColumns = headerLength + 5; //+5 to account for filter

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

        //The formula is from how Excel compute the actual number of visible character (Section 3.3.1.12 of the OOXML spec):
        //width = Truncate([{Number of Visible Characters} * {Maximum Digit Width} + {5 pixel padding}]/{Maximum Digit Width}*256)/256
        int width256 = (int) Math.floor((maxNumCharactersInColumns * Units.DEFAULT_CHARACTER_WIDTH + 5)
                / Units.DEFAULT_CHARACTER_WIDTH * 256);

        //Min of calculated width and maximum allowed width
        sheet.setColumnWidth(columnIndex, Math.min(width256, 255 * 256)); //Maximum column width in Excel is 255 characters
    }
}
