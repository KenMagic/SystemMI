package pjto.SystemMI.service;

import jakarta.mail.MessagingException;
import org.hibernate.Hibernate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.model.Offer;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    //free online cron generator: https://www.freeformatter.com/cron-expression-generator-quartz.html
    @Scheduled(cron = "0 0 8 * * ?")
    //@Scheduled(cron = "0 * * ? * *") //Test schedule every minute
    private void onSchedule() {
        doWork();
    }

    private void doWork() {
        System.out.println("Email schedule service is now running...");
        System.out.println("Current time: " + LocalDateTime.now());

        System.out.println("Now fetching: offers due tomorrow...");
        //1. Get list of offers that due tomorrow
        //Today + 1 to get tomorrow offers
        List<Offer> offerList = offerService.findOffersByDueDateAndStatus(
                LocalDate.now().plusDays(1),
                "Waiting for approval"
        );

        try {
            //2. Check if offer list is empty or not
            if (!offerList.isEmpty()) {
                System.out.println("Now processing offers...");
                System.out.println("Pending offers: " + offerList.size());

                //2.1. If not empty, send email to manager for each offer
                for (Offer offer : offerList) {
                    emailService.sendOfferActionReminderEmail(offer);
                }
            } else {
                System.out.println("No offers due tomorrow.");
            }
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        //3. Get list of interview schedules that are open today
        System.out.println("Now fetching: today's interviews...");
        List<InterviewSchedule> interviewList = interviewScheduleService.findTodayOpenInterviewSchedules();

        try {
            //4. Check if interview list is empty or not
            if (!interviewList.isEmpty()) {
                System.out.println("Now processing interviews...");
                System.out.println("Pending: " + interviewList.size());
                //4.1. If not empty, send email to interviewers
                for (InterviewSchedule is : interviewList) {
                    //TODO: change this if needed
                    emailService.sendInterviewScheduleReminderEmail(is.getInterviewerEmail(), is.getInterviewer(), is);
                }
            } else {
                System.out.println("No interview today.");
            }
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
