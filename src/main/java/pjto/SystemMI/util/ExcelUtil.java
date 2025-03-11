package pjto.SystemMI.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ExcelUtil {
    public static String[] OFFER_LIST_HEADER = {"No.", "Candidate ID", "Candidate name", "Approved by", "Contract type",
            "Position", "Level", "Department", "Recruiter owner", "Interviewer", "Contract start from", "Contract to",
            "Basic salary", "Interview notes", "Notes"};

    //Reference: https://stackoverflow.com/questions/18983203/how-to-speed-up-autosizing-columns-in-apache-poi/73571342#73571342
    public static ByteArrayInputStream exportDemo() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        final int[] maxNumCharactersInColumns = new int[OFFER_LIST_HEADER.length];

        Row headerRow = sheet.createRow(0);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setFont(headerFont);

        for (int i = 0; i < OFFER_LIST_HEADER.length; i++) {
            Cell headerCell = headerRow.createCell(i);
            headerCell.setCellValue(OFFER_LIST_HEADER[i]);
            headerCell.setCellStyle(headerStyle);

            int length = OFFER_LIST_HEADER[i].length();
            if(maxNumCharactersInColumns[i] < length) {
                maxNumCharactersInColumns[i] = length + 2;
            }
        }

        Row currentRow;
        int rowIndex = 1;
        for (int i = 0; i < 10; i++) {
            currentRow = sheet.createRow(rowIndex++);
            currentRow.createCell(0).setCellValue(i);
            currentRow.createCell(1).setCellValue("Candidate ID " + i);
            currentRow.createCell(2).setCellValue("Candidate name " + i);
            currentRow.createCell(3).setCellValue("Approved by " + i);
            currentRow.createCell(4).setCellValue("Contract type " + i);
            currentRow.createCell(5).setCellValue("Position " + i);
            currentRow.createCell(6).setCellValue("Level " + i);
            currentRow.createCell(7).setCellValue("Department " + i);
            currentRow.createCell(8).setCellValue("Recruiter owner " + i);
            currentRow.createCell(9).setCellValue("Interviewer " + i);
            currentRow.createCell(10).setCellValue("Contract start from " + i);
            currentRow.createCell(11).setCellValue("Contract to " + i);
            currentRow.createCell(12).setCellValue("Basic salary " + i);
            currentRow.createCell(13).setCellValue("Interview notes " + i);
            currentRow.createCell(14).setCellValue("Notes " + i);
        }

        currentRow = sheet.createRow(rowIndex++);

        for (int i = 0; i < OFFER_LIST_HEADER.length; i++) {
            //1.14388 is a max character width of the "Serif" font and 256 font units.
            int width = (int) (maxNumCharactersInColumns[i] * 1.45f) * 256; // 1.45f <- you can change this value
            currentRow.createCell(i).setCellValue(width);
            sheet.setColumnWidth(i, Math.max(width, OFFER_LIST_HEADER[i].length() * 256));
        }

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

    public void export() {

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
