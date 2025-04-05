package pjto.SystemMI.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.model.Offer;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmailScheduleService {
    private final EmailService emailService;
    private final InterviewScheduleService interviewScheduleService;
    private final OfferService offerService;

    public EmailScheduleService(EmailService emailService, InterviewScheduleService interviewScheduleService, OfferService offerService) {
        this.emailService = emailService;
        this.interviewScheduleService = interviewScheduleService;
        this.offerService = offerService;
    }

    //Trigger at 8:00 AM everyday
    @Scheduled(cron = "0 0 8 * * ?")
    private void onSchedule() {
        doWork();
    }

    private void doWork() {
        List<Offer> offerList = offerService.getPendingOffers();

        if(!offerList.isEmpty()) {
            for(Offer offer : offerList) {
                //emailService.sendOfferActionReminderEmail();
            }
        }

        List<InterviewSchedule> interviewList = interviewScheduleService.findTodayOpenInterviewSchedules();

        if(!interviewList.isEmpty()) {
            for(InterviewSchedule is : interviewList) {
                //emailService.sendInterviewScheduleReminderEmail();

                //Update status to invited
                is.setStatus("Invited");

                interviewScheduleService.save(is);
            }
        }
    }
}
