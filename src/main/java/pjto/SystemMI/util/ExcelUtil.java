package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pjto.SystemMI.exception.InvalidExcelFileHeaderException;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.model.Offer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelUtil {
    private static final String[] OFFER_LIST_HEADER = {"No.", "Candidate name", "Approved by",
            "Contract type", "Position", "Level", "Department", "Recruiter owner", "Interviewer", "Contract start from",
            "Contract to", "Basic salary", "Status", "Interview notes", "Notes"};

    private static final String[] JOB_LIST_HEADER = {"No.", "Job Title", "Required skills", "Start date", "End date",
            "Salary from", "Salary to", "Benefits", "Working address", "Level", "Description"};

    /// Currency format: thousands separator and VND currency symbol (Example: 123,456 ₫)
    private static final String CURRENCY_FORMAT = "#,## [$₫-vi-VN]";

    //Reference:
    //https://stackoverflow.com/questions/18983203/how-to-speed-up-autosizing-columns-in-apache-poi/73571342#73571342
    //https://stackoverflow.com/questions/59817504/how-to-set-cell-width-in-two-decimal-points-in-excel-apache-poi/59818288#59818288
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

        sheet.setDefaultColumnStyle(0, numeroCellStyle);
        sheet.setDefaultColumnStyle(1, textCellStyle);
        sheet.setDefaultColumnStyle(2, textCellStyle);
        sheet.setDefaultColumnStyle(3, textCellStyle);
        sheet.setDefaultColumnStyle(4, textCellStyle);
        sheet.setDefaultColumnStyle(5, textCellStyle);
        sheet.setDefaultColumnStyle(6, textCellStyle);
        sheet.setDefaultColumnStyle(7, textCellStyle);
        sheet.setDefaultColumnStyle(8, textCellStyle);
        sheet.setDefaultColumnStyle(9, dateCellStyle);
        sheet.setDefaultColumnStyle(10, dateCellStyle);
        sheet.setDefaultColumnStyle(11, currencyCellStyle);
        sheet.setDefaultColumnStyle(12, textCellStyle);
        sheet.setDefaultColumnStyle(13, textCellStyle);
        sheet.setDefaultColumnStyle(14, textCellStyle);

        int rowIndex = 1;
        int indexNo = 1;

        //TODO: Add candidate ID
        for (Offer offer : offerList) {
            Row currentRow = sheet.createRow(rowIndex++);

            //Row no - number
            currentRow.createCell(0).setCellValue(indexNo++);
            //Candidate name
            currentRow.createCell(1).setCellValue(offer.getCandidateName());
            //Approved by
            currentRow.createCell(2).setCellValue(offer.getApprover());
            //Contract type
            currentRow.createCell(3).setCellValue(offer.getContractType());
            //Position
            currentRow.createCell(4).setCellValue(offer.getPosition());
            //Level
            currentRow.createCell(5).setCellValue(offer.getLevel());
            //Department
            currentRow.createCell(6).setCellValue(offer.getDepartment());
            //Recruiter owner
            currentRow.createCell(7).setCellValue(offer.getRecruiterOwner());

            //currentRow.createCell(9).setCellValue(String.join(", ", offer.getInterviewSchedule().getInterviewer()));
            currentRow.createCell(8).setCellValue(offer.getInterviewSchedule().getInterviewer());

            currentRow.createCell(9).setCellValue(offer.getContractStart());

            currentRow.createCell(10).setCellValue(offer.getContractEnd());

            currentRow.createCell(11).setCellValue(offer.getBasicSalary());

            currentRow.createCell(12).setCellValue(offer.getStatus());

            currentRow.createCell(13).setCellValue(offer.getInterviewSchedule().getNote());

            currentRow.createCell(14).setCellValue(offer.getNotes());
        }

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

    //TODO: Update this + create example template
    public static ByteArrayInputStream exportCandidateList(List<Candidate> candidateList) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");
        CreationHelper createHelper = workbook.getCreationHelper();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();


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

    public static List<Job> importJobList(InputStream inputStream) throws IOException, InvalidExcelFileHeaderException {
        List<Job> jobList = new ArrayList<>();

        //1: create workbook from inputStream
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        //2: read and confirm whether first row matches template
        if (sheet.getRow(0).getLastCellNum() == JOB_LIST_HEADER.length) {
            for (int i = 0; i < sheet.getRow(0).getLastCellNum(); i++) {
                if (!sheet.getRow(0).getCell(i).getStringCellValue().equals(JOB_LIST_HEADER[i])) {
                    throw new InvalidExcelFileHeaderException(JOB_LIST_HEADER);
                }
            }
        }

        Iterator<Row> rowIterator = sheet.iterator();

        // Skip header row
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            String jobTitle = row.getCell(1).getStringCellValue();
            String[] skills = row.getCell(2).getStringCellValue().trim().split("\\s*,\\s*");
            LocalDate startDate = LocalDate.ofInstant(row.getCell(3).getDateCellValue().toInstant(), ZoneId.systemDefault());
            LocalDate endDate = LocalDate.ofInstant(row.getCell(3).getDateCellValue().toInstant(), ZoneId.systemDefault());
            double salaryFrom = row.getCell(4).getNumericCellValue();
            String salaryTo = row.getCell(5).getStringCellValue();
            String[] benefits = row.getCell(6).getStringCellValue().trim().split("\\s*,\\s*");
            String workingAddress = row.getCell(7).getStringCellValue();
            String level = row.getCell(8).getStringCellValue();
            String description = row.getCell(9).getStringCellValue();
        }


        //Hướng đi:
        //1: Kiểm tra xem hàng đầu tiên có đúng với format ko, sai return
        //2: đi từ hàng tiếp theo đến hàng cuối có dữ liệu
        //2.5: các hàng ko có đầy đủ dữ liệu -> skip
        //3: thêm vào db

        return jobList;
    }

    //Handle resizing columns instead of using autoSizeColumn. While autoSizeColumn is convenient, it's also slow
    //and the result is not really satisfactory as it does not fit the content well.
    private static void autoSizeColumn(Sheet sheet, int columnIndex, int headerLength) {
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
