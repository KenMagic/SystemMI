package pjto.SystemMI.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.View;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.service.JobService;
import pjto.SystemMI.service.OfferService;
import pjto.SystemMI.util.ExcelUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Controller
public class TestExcelExportFunctionController {
    private final OfferService offerService;

    public TestExcelExportFunctionController(JobService jobService, OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping("export-offer")
    private ModelAndView showExportPage() {
        return new ModelAndView("export-offer");
    }

    //Validating before downloading
    @PostMapping("export-offer")
    private ModelAndView processExportOfferRequest(@RequestParam("startDate") LocalDate startDate,
                                                   @RequestParam("endDate") LocalDate endDate,
                                                   HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView("export-offer");

        if (startDate.isAfter(endDate)) {
            modelAndView.addObject("error", "Start date cannot be after end date !");
            return modelAndView;
        }

        //Before sending to download, check if there is offer between dates first

        //redirect to actual download
        request.setAttribute(
                View.RESPONSE_STATUS_ATTRIBUTE, HttpStatus.TEMPORARY_REDIRECT);
        return new ModelAndView("redirect:/download-offer");
    }

    //The actual download part
    @PostMapping("/download-offer")
    private ResponseEntity<Resource> testDownload(@RequestParam("startDate") LocalDate startDate,
                                                  @RequestParam("endDate") LocalDate endDate) throws IOException {
        //Expected format: OfferList-<startDate>_<endDate>
        String fileName = "OfferList-" + startDate + "_" + endDate + ".xlsx";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType
                .parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") //.xlsx
        );
        headers.setContentDisposition(ContentDisposition
                .attachment()
                .filename(fileName)
                .build()
        );

        ByteArrayResource resource = new ByteArrayResource(
                ExcelUtil.exportOfferList(generateTestOfferList(1000)).readAllBytes()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    private List<Offer> generateTestOfferList(int amount) {
        List<Offer> offers = new ArrayList<>();
        Random random = new Random();

        for (int i = 1; i < amount; i++) {
            Offer offer = new Offer();

            offer.setId((long) i);

            offer.setCandidateName("Candidate name " + i);

            offer.setApprover("Approved by " + i);

            offer.setContractType("Contract type " + i);

            offer.setPosition("Position " + i);

            offer.setLevel("Level " + i);

            offer.setDepartment("Department " + i);

            offer.setRecruiterOwner("Recruiter owner " + i);

            offer.setInterviewInfo("Interviewer " + i);

            //offer.setContractStart(Date.from(LocalDate.now().plusDays(i).atStartOfDay(ZoneId.systemDefault()).toInstant()));

            //offer.setContractEnd(Date.from(LocalDate.now().plusWeeks(i).atStartOfDay(ZoneId.systemDefault()).toInstant()));

            offer.setBasicSalary(random.nextDouble(1_000, 999_999_999));

            offer.setNotes("Notes " + i);

            offers.add(offer);
        }

        return offers;
    }
}
