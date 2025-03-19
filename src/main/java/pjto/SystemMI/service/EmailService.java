package pjto.SystemMI.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.util.RequestUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    private static final String EMAIL_ENCODING = "UTF-8";
    private static final String RESET_PASSWORD_TEMPLATE = "html/ResetPassword";
    private static final String OFFER_ACTION_REMINDER_TEMPLATE = "html/OfferActionReminder";
    private static final String NEW_ACCOUNT_CREATED_TEMPLATE = "html/NewAccountCreated";
    private static final String SCHEDULE_REMINDER_TEMPLATE = "html/ScheduleReminder";

    private final JavaMailSender mailSender;
    private final TemplateEngine emailTemplateEngine;

    //Constructor to inject JavaMailSender + TemplateEngine (beans created in config/MailConfig)
    public EmailService(JavaMailSender mailSender, TemplateEngine emailTemplateEngine) {
        this.mailSender = mailSender;
        this.emailTemplateEngine = emailTemplateEngine;
    }

    public void sendResetPasswordEmail(String recipientEmail, String username, String token) throws MessagingException {
        final Context ctx = new Context();
        ctx.setVariable("recipientEmail", recipientEmail);
        ctx.setVariable("username", username);
        ctx.setVariable("tokenUrl", RequestUtil.getBaseUrl() + "/resetPassword?token=" + token);
        ctx.setVariable("currentDate", LocalDateTime.now());

        String subject = "[IMS][User Management] Reset password requested on "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        sendHtmlEmail(recipientEmail, subject, ctx, RESET_PASSWORD_TEMPLATE);
    }

    //TODO: Change method params and implementation
    public void sendOfferActionReminderEmail(String recipientEmail) throws MessagingException {
        final Context ctx = new Context();

        sendHtmlEmail(recipientEmail, "Take action on Job offer", ctx, OFFER_ACTION_REMINDER_TEMPLATE);
    }

    public void sendNewUserCreatedEmail(String recipientEmail,
                                        String fullname,
                                        String username,
                                        String password) throws MessagingException {
        final Context ctx = new Context();
        ctx.setVariable("fullname", fullname);
        ctx.setVariable("recipientEmail", recipientEmail);
        ctx.setVariable("username", username);
        ctx.setVariable("password", password);
        ctx.setVariable("currentDate", LocalDateTime.now());

        String subject = "[IMS][User Management] New account has been created on IMS";

        sendHtmlEmail(recipientEmail, subject, ctx, NEW_ACCOUNT_CREATED_TEMPLATE);
    }

    //TODO: Update params and implementation
    public void sendInterviewScheduleReminderEmail(String recipientEmail,
                                                   String recipientFullname,
                                                   InterviewSchedule interviewSchedule) throws MessagingException, IOException {
        final Context ctx = new Context();
        File resume = new File(interviewSchedule.getCandidate().getResume());
        String resumeName = resume.getName();
        //ByteArrayResource resumeBAR = new ByteArrayResource(FileUtils.readFileToByteArray(resume));

        //Interviewer should be linked directly with table InterviewSchedule
        ctx.setVariable("recipientFullname", recipientFullname);
        ctx.setVariable("interviewSchedule", interviewSchedule);
        ctx.setVariable("interviewDetailUrl",
                RequestUtil.getBaseUrl() + "/interviews/view/" + interviewSchedule.getId());

        String subject = "[IMS][System Reminder] Schedule reminder for: " + interviewSchedule.getTitle()
                + " on " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        //sendHtmlEmailWithAttachment(recipientEmail, subject, ctx, SCHEDULE_REMINDER_TEMPLATE, resumeName, resumeBAR);
        sendHtmlEmailWithAttachment(recipientEmail, subject, ctx, SCHEDULE_REMINDER_TEMPLATE, resumeName, resume);
    }

    private void sendHtmlEmail(String to,
                               String subject,
                               Context context,
                               String template) throws MessagingException {
        final MimeMessage mimeMessage = this.mailSender.createMimeMessage();
        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, EMAIL_ENCODING);
        message.setSubject(subject);
        message.setTo(to);

        final String htmlContent = this.emailTemplateEngine.process(template, context);
        message.setText(htmlContent, true);

        this.mailSender.send(mimeMessage);
    }

    private void sendHtmlEmailWithAttachment(String to,
                                             String subject,
                                             Context context,
                                             String template,
                                             String attachmentName,
                                             File attachment) throws MessagingException {
        final MimeMessage message = this.mailSender.createMimeMessage();
        final MimeMessageHelper messageHelper = new MimeMessageHelper(message, true, EMAIL_ENCODING);
        messageHelper.setSubject(subject);
        messageHelper.setTo(to);
        messageHelper.addAttachment(attachmentName, attachment);

        final String htmlContent = this.emailTemplateEngine.process(template, context);
        messageHelper.setText(htmlContent, true);

        this.mailSender.send(message);
    }

//    private void sendHtmlEmailWithAttachment(String to,
//                                            String subject,
//                                            Context context,
//                                            String template,
//                                            String attachmentName,
//                                            ByteArrayResource bar) throws MessagingException {
//        final MimeMessage message = this.mailSender.createMimeMessage();
//        final MimeMessageHelper messageHelper = new MimeMessageHelper(message, true, EMAIL_ENCODING);
//        messageHelper.setSubject(subject);
//        messageHelper.setTo(to);
//        messageHelper.addAttachment(attachmentName, bar);
//
//        final String htmlContent = this.emailTemplateEngine.process(template, context);
//        messageHelper.setText(htmlContent, true);
//
//        this.mailSender.send(message);
//    }
}