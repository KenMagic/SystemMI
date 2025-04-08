package pjto.SystemMI.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Hibernate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.util.RequestUtil;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    private static final String EMAIL_ENCODING = "UTF-8";

    private static final String RESET_PASSWORD_HTML_TEMPLATE = "html/ResetPassword";
    private static final String RESET_PASSWORD_TEXT_TEMPLATE = "text/ResetPassword";

    private static final String OFFER_ACTION_REMINDER_HTML_TEMPLATE = "html/OfferActionReminder";
    private static final String OFFER_ACTION_REMINDER_TEXT_TEMPLATE = "text/OfferActionReminder";

    private static final String NEW_ACCOUNT_CREATED_HTML_TEMPLATE = "html/NewAccountCreated";
    private static final String NEW_ACCOUNT_CREATED_TEXT_TEMPLATE = "text/NewAccountCreated";

    private static final String SCHEDULE_REMINDER_HTML_TEMPLATE = "html/ScheduleReminder";
    private static final String SCHEDULE_REMINDER_TEXT_TEMPLATE = "text/ScheduleReminder";

    private final JavaMailSender mailSender;
    private final TemplateEngine emailTemplateEngine;

    //Constructor to inject JavaMailSender + TemplateEngine (beans created in config/MailConfig)
    public EmailService(JavaMailSender mailSender, TemplateEngine emailTemplateEngine) {
        this.mailSender = mailSender;
        this.emailTemplateEngine = emailTemplateEngine;
    }

    public void sendResetPasswordEmail(String recipientEmail,
                                       String fullname,
                                       String token) throws MessagingException {
        String subject = "[IMS][User Management] Reset password requested for your account on "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        final Context thContext = new Context();
        thContext.setVariable("recipientEmail", recipientEmail);
        thContext.setVariable("fullname", fullname);
        thContext.setVariable("tokenUrl", RequestUtil.getBaseUrl() + "/reset-password?token=" + token);
        thContext.setVariable("currentDate", LocalDateTime.now());

        sendEmail(recipientEmail, subject, thContext, RESET_PASSWORD_HTML_TEMPLATE, RESET_PASSWORD_TEXT_TEMPLATE);
    }

    public void sendNewUserCreatedEmail(String recipientEmail,
                                        String fullname,
                                        String username,
                                        String password) throws MessagingException {
        String subject = "[IMS][User Management] New account has been created for " + fullname + " on "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        final Context thContext = new Context();
        thContext.setVariable("fullname", fullname);
        thContext.setVariable("recipientEmail", recipientEmail);
        thContext.setVariable("username", username);
        thContext.setVariable("password", password);
        thContext.setVariable("currentDate", LocalDateTime.now());

        sendEmail(recipientEmail, subject, thContext, NEW_ACCOUNT_CREATED_HTML_TEMPLATE, NEW_ACCOUNT_CREATED_TEXT_TEMPLATE);
    }

    public void sendOfferActionReminderEmail(Offer offer) throws MessagingException {
        String subject = "[IMS][System Reminder] Reminder about offer for candidate " + offer.getCandidateName() + " on "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        //TODO: Verify with Mạnh if this email is approver/manager's email address
        String recipientEmail = offer.getEmail();

        //Get resume path
        //This is just dumb, straight up dumb, why? You can just add candidate directly to offer...
        //TODO: Confirm with Mạnh if he wants to change this
        String resumePath = offer.getInterviewSchedule().getCandidate().getResume();

        final Context thContext = new Context();
        thContext.setVariable("recipientFullname", offer.getApprover());
        thContext.setVariable("candidateName", offer.getCandidateName());
        thContext.setVariable("position", offer.getPosition());
        thContext.setVariable("dueDate", offer.getDueDate());
        thContext.setVariable("offerLink", RequestUtil.getBaseUrl() + "/offers/" + offer.getId());

        sendEmail(recipientEmail, subject, thContext, OFFER_ACTION_REMINDER_HTML_TEMPLATE, OFFER_ACTION_REMINDER_TEXT_TEMPLATE,
                true, resumePath);
    }

    //TODO: Update params and implementation
    public void sendInterviewScheduleReminderEmail(String recipientEmail,
                                                   String recipientFullname,
                                                   InterviewSchedule interviewSchedule) throws MessagingException{
        String resumePath = interviewSchedule.getCandidate().getResume();

        String subject = "[IMS][System Reminder] Schedule reminder for: " + interviewSchedule.getTitle()
                + " on " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        final Context thContext = new Context();
        //Interviewer should be linked directly with table InterviewSchedule
        thContext.setVariable("recipientFullname", recipientFullname);
        thContext.setVariable("isToday", LocalDate.now().isEqual(interviewSchedule.getScheduleDate()));
        thContext.setVariable("interviewSchedule", interviewSchedule);
        thContext.setVariable("interviewDetailUrl",
                RequestUtil.getBaseUrl() + "/interviews/view/" + interviewSchedule.getId());

        sendEmail(recipientEmail, subject, thContext, SCHEDULE_REMINDER_HTML_TEMPLATE, SCHEDULE_REMINDER_TEXT_TEMPLATE,
                true, resumePath);
    }

    //Send email without attachment
    private void sendEmail(String to,
                           String subject,
                           Context thContext,
                           String htmlTemplate,
                           String textTemplate) throws MessagingException {
        sendEmail(to, subject, thContext, htmlTemplate, textTemplate, false, null);
    }

    //Main email sending method
    private void sendEmail(String to,
                           String subject,
                           Context thContext,
                           String htmlTemplate,
                           String textTemplate,
                           Boolean hasAttachment,
                           String attachmentPath) throws MessagingException {
        final MimeMessage mimeMessage = this.mailSender.createMimeMessage();
        final MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, EMAIL_ENCODING);

        messageHelper.setSubject(subject);
        messageHelper.setTo(to);

        final String htmlBody = this.emailTemplateEngine.process(htmlTemplate, thContext);
        final String textBody = this.emailTemplateEngine.process(textTemplate, thContext);
        messageHelper.setText(textBody, htmlBody);

        //Check if there is attachment
        if (hasAttachment && StringUtils.isNotBlank(attachmentPath)) {
            File attachment = new File("uploads/resumes/" + attachmentPath);

            if (attachment.exists() && attachment.isFile()) {
                messageHelper.addAttachment(attachment.getName(), attachment);
            } else {
                throw new MessagingException("Attachment file does not exist or is not a file: " + attachmentPath);
            }
        }

        this.mailSender.send(mimeMessage);
    }
}