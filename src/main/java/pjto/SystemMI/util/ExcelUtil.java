package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Random;

public class ExcelUtil {
    private static final String[] OFFER_LIST_HEADER = {"No.", "Candidate ID", "Candidate name", "Approved by", "Contract type",
            "Position", "Level", "Department", "Recruiter owner", "Interviewer", "Contract start from", "Contract to",
            "Basic salary", "Interview notes", "Notes"};
    ///Currency format: thousands separator and VND currency symbol (Example: 123,456 ₫)
    private static final String CURRENCY_FORMAT = "#,##0 [$₫-vi-VN]";

    //Reference:
    //https://stackoverflow.com/questions/18983203/how-to-speed-up-autosizing-columns-in-apache-poi/73571342#73571342
    //https://stackoverflow.com/questions/59817504/how-to-set-cell-width-in-two-decimal-points-in-excel-apache-poi/59818288#59818288
    public static ByteArrayInputStream exportDemo() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");
        CreationHelper createHelper = workbook.getCreationHelper();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final int[] maxNumCharactersInColumns = new int[OFFER_LIST_HEADER.length];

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

        sheet.setDefaultColumnStyle(0, numeroCellStyle);
        sheet.setDefaultColumnStyle(10, dateCellStyle);
        sheet.setDefaultColumnStyle(11, dateCellStyle);
        sheet.setDefaultColumnStyle(12, currencyCellStyle);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < OFFER_LIST_HEADER.length; i++) {
            Cell headerCell = headerRow.createCell(i);
            headerCell.setCellValue(OFFER_LIST_HEADER[i]);
            headerCell.setCellStyle(headerStyle);

            int length = OFFER_LIST_HEADER[i].length();
            if (maxNumCharactersInColumns[i] < length) {
                maxNumCharactersInColumns[i] = length + 5;//+5 to account for filter
            }

            if(i != 0 && i != 10 && i != 11 && i != 12) {
                sheet.setDefaultColumnStyle(i, textCellStyle);
            }
        }

//        for(Offer offer : offerList) {
//            currentRow = sheet.createRow(rowIndex);
//            Cell currentCell = headerRow.createCell(0);
//            currentCell.setCellValue(rowIndex);
//            currentCell.setCellStyle(headerStyle);
//        }

        Random random = new Random();

        int rowIndex = 1;
        int indexNo = 1;
        //test data
        for (int i = 1; i < 11; i++) {
            Row currentRow = sheet.createRow(rowIndex++);
            Cell currentRowCell;

            currentRowCell = currentRow.createCell(0);
            currentRowCell.setCellValue(indexNo++);

            currentRowCell = currentRow.createCell(1);
            currentRowCell.setCellValue("Candidate ID " + i);

            currentRow.createCell(2).setCellValue("Candidate name " + i);

            currentRow.createCell(3).setCellValue("Approved by " + i);

            currentRow.createCell(4).setCellValue("Contract type " + i);

            currentRow.createCell(5).setCellValue("Position " + i);

            currentRow.createCell(6).setCellValue("Level " + i);

            currentRow.createCell(7).setCellValue("Department " + i);

            currentRow.createCell(8).setCellValue("Recruiter owner " + i);

            currentRow.createCell(9).setCellValue("Interviewer " + i);

            currentRow.createCell(10).setCellValue(LocalDate.now().plusDays(i));

            currentRow.createCell(11).setCellValue(LocalDate.now().plusWeeks(i));

            currentRow.createCell(12).setCellValue(random.nextInt(1000, 100000000));

            currentRow.createCell(13).setCellValue("Interview notes " + i);

            currentRow.createCell(14).setCellValue("Notes " + i);
        }

        for (int i = 0; i < OFFER_LIST_HEADER.length; i++) {
            //The formula is from how Excel compute the actual number of visible character (Section 3.3.1.12 of the OOXML spec):
            //width = Truncate([{Number of Visible Characters} * {Maximum Digit Width} + {5 pixel padding}]/{Maximum Digit Width}*256)/256
            int width256 = (int) Math.floor((maxNumCharactersInColumns[i] * Units.DEFAULT_CHARACTER_WIDTH + 5)
                    / Units.DEFAULT_CHARACTER_WIDTH * 256);

            //Min of calculated width and maximum allowed width
            sheet.setColumnWidth(i, Math.min(width256, 255 * 256));//Maximum column width in Excel is 255 characters
        }

        //Enable filter
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, OFFER_LIST_HEADER.length - 1));

        //5: return new input stream and close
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

    //input sẽ là đường dẫn hoặc là stream
    public void importJobList() {
        //Hướng đi:
        //1: Kiểm tra xem hàng đầu tiên có đúng với format ko, sai return
        //2: đi từ hàng tiếp theo đến hàng cuối có dữ liệu
        //2.5: các hàng ko có đầy đủ dữ liệu -> skip
        //3: thêm vào db
    }
}
