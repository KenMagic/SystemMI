package pjto.SystemMI.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {
    private static final String EMAIL_ENCODING = "UTF-8";
    private static final String RESET_PASSWORD_TEMPLATE = "html/ResetPassword";
    private static final String OFFER_ACTION_REMINDER_TEMPLATE = "html/OfferActionReminder";
    private static final String NEW_ACCOUNT_CREATED_TEMPLATE = "html/NewAccountCreated";
    private static final String SCHEDULE_REMINDER_TEMPLATE = "html/ScheduleReminder";

    private final JavaMailSender mailSender;
    private final TemplateEngine emailTemplateEngine;
    @Value("${server.port}")
    private int randomServerPort;

    //Constructor to inject JavaMailSender + TemplateEngine (beans created in config/MailConfig)
    public EmailService(JavaMailSender mailSender, TemplateEngine emailTemplateEngine) {
        this.mailSender = mailSender;
        this.emailTemplateEngine = emailTemplateEngine;
    }

    public void sendResetPasswordEmail(String recipientEmail, String token) throws MessagingException {
        final Context ctx = new Context();
        ctx.setVariable("recipientEmail", recipientEmail);
        ctx.setVariable("token", token);
        // TODO: Fetch URL during runtime instead from application.yml
        ctx.setVariable("homeURL", ServletUriComponentsBuilder.fromCurrentContextPath().toUriString() + ":" + randomServerPort);

        sendHtmlEmail(recipientEmail, "Password Reset Requested", ctx, RESET_PASSWORD_TEMPLATE);
    }

    //TODO: Change method params
    public void sendOfferActionReminderEmail(String recipientEmail) throws MessagingException {
        final Context ctx = new Context();
        //TODO: Add required context variable

        sendHtmlEmail(recipientEmail, "Take action on Job offer", ctx, OFFER_ACTION_REMINDER_TEMPLATE);
    }

    //TODO: Change method params
    public void sendNewUserCreatedEmail(String recipientEmail) throws MessagingException {
        final Context ctx = new Context();
        //TODO: Add required context variable

        sendHtmlEmail(recipientEmail, "Account created", ctx, NEW_ACCOUNT_CREATED_TEMPLATE);
    }

    //TODO: Change method params
    public void sendScheduleReminderEmail(String recipientEmail) throws MessagingException {
        final Context ctx = new Context();
        //TODO: Add required context variable

        sendHtmlEmailWithAttachment(recipientEmail, "Account created", ctx, SCHEDULE_REMINDER_TEMPLATE);
    }

    private void sendHtmlEmail(String to, String subject, Context context, String template) throws MessagingException {
        final MimeMessage mimeMessage = this.mailSender.createMimeMessage();
        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, EMAIL_ENCODING);
        message.setSubject(subject);
        message.setTo(to);

        final String htmlContent = this.emailTemplateEngine.process(template, context);
        message.setText(htmlContent, true);

        this.mailSender.send(mimeMessage);
    }

    //TODO: add attachment to mail
    private void sendHtmlEmailWithAttachment(String to, String subject, Context context, String template) throws MessagingException {
        final MimeMessage mimeMessage = this.mailSender.createMimeMessage();
        final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, EMAIL_ENCODING);
        message.setSubject(subject);
        message.setTo(to);

        final String htmlContent = this.emailTemplateEngine.process(template, context);
        message.setText(htmlContent, true);

        this.mailSender.send(mimeMessage);
    }
}
