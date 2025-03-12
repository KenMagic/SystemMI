package pjto.SystemMI.controller;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.util.ExcelUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class TestExcelDownloadController {
    @GetMapping("/download")
    private ResponseEntity<InputStreamResource> testDownload() throws IOException {
        List<Offer> offers = new ArrayList<Offer>();

        String fileName ="products.xlsx";
        ByteArrayInputStream inputStream = ExcelUtil.exportDemo();
        InputStreamResource response = new InputStreamResource(inputStream);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment;filename="+fileName)
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel")).body(response);
    }
}
