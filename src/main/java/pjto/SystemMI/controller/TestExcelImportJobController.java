package pjto.SystemMI.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.service.JobService;
import pjto.SystemMI.util.ExcelUtil;

import java.util.List;

@Controller
public class TestExcelImportJobController {
    private final JobService jobService;

    public TestExcelImportJobController(JobService jobService) {
        this.jobService = jobService;
    }

    //Demo import job from excel flow
    @PostMapping("/importJob")
    //1. Get Excel file uploaded by user from form
    public ResponseEntity<String> importExcelFile(@RequestParam("excelJobFile") MultipartFile excelJobFile) {
        try {

            //Parse file to list of job
            //This function should throw exception or return error message to send back to user
            //Alternative flow will send error message to page
            List<Job> jobs = ExcelUtil.importJobList(excelJobFile.getInputStream());

            //Finally save it to db
            //jobService.saveAllJobs(jobs);

            return ResponseEntity.ok("File imported successfully!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error importing file: " + e.getMessage());
        }
    }
}
