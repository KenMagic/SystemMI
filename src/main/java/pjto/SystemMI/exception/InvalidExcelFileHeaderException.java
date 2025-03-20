package pjto.SystemMI.exception;

import java.util.Arrays;

public class InvalidExcelFileHeaderException extends Exception {
    public InvalidExcelFileHeaderException() {
        super("The supplied Excel file does not have correct headers values");
    }

    public InvalidExcelFileHeaderException(String[] headers) {
        super("The supplied Excel file does not have correct headers values. Required headers: " + Arrays.toString(headers));
    }
}
