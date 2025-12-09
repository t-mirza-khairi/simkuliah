package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.config.properties.EmailProperties;
import com.absensi.simkuliahbackend.constant.EmailSubject;
import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Log4j2
public class MailSenderService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final EmailProperties emailConfig;

    private static final String TEMPLATE_USER_VERIFICATION ="verification-user-template";
    private static final String TEMPLATE_CHANGE_PASSWORD = "password-reset-template";

    @Builder
    public record EmailRequest(
        String recipient,
        String templateName,
        String subject,
        Map<String, Object> variables
    ) {
    }

    @Async("asyncTaskExecutor")
    public void sendUserVerification(String recipientEmail, String verificationToken, LocalDateTime tokenExpiredAt, String fullName) throws MessagingException, UnsupportedEncodingException {
        var verificationUrl = emailConfig.applicationUrl() + "/api/v1/auth/activation?token=" + verificationToken;

        var verificationRequest = EmailRequest.builder()
            .recipient(recipientEmail)
            .templateName(TEMPLATE_USER_VERIFICATION)
            .subject(EmailSubject.USER_VERIFICATION)
            .variables(Map.of(
                "verificationUrl", verificationUrl,
                "expiredAt", tokenExpiredAt,
                "namaUser", fullName
            ))
            .build();
        sendTemplatedEmail(verificationRequest);
    }

    @Async("asyncTaskExecutor")
    public void sendChangePassword(String recipientEmail, String changePasswordToken) throws MessagingException, UnsupportedEncodingException {
        var changePasswordRequest = EmailRequest.builder()
            .recipient(recipientEmail)
            .templateName(TEMPLATE_CHANGE_PASSWORD)
            .subject(EmailSubject.CHANGE_PASSWORD)
            .variables(Map.of(
                "appName", emailConfig.applicationName(),
                "resetToken", changePasswordToken
            ))
            .build();
        sendTemplatedEmail(changePasswordRequest);
    }

    private void sendTemplatedEmail(EmailRequest request) throws MessagingException, UnsupportedEncodingException {
        try {
            var message = mailSender.createMimeMessage();
            var helper = prepareEmailBasic(message, request);
            helper.setText(processTemplate(request), true);
            mailSender.send(message);
            log.info("Email send successfully - Type: {}, recipient: {}", request.templateName(), request.recipient());
        } catch (MessagingException | UnsupportedEncodingException e) {
            var errorMessage = String.format("Failed to send %s email to %s. Reason: %s", request.templateName() ,request.recipient(), e.getMessage());
            log.error(errorMessage, e);
            throw new ApiException(ErrorCode.MAIL_SENDING_FAILED, errorMessage, e);
        }
    }

    private MimeMessageHelper prepareEmailBasic(MimeMessage message, EmailRequest request) throws MessagingException, UnsupportedEncodingException {
        var helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
        helper.setFrom(emailConfig.senderAddress(), emailConfig.applicationName());
        helper.setTo(request.recipient());
        helper.setSubject("%s | %s".formatted(emailConfig.applicationName(), request.subject()));
        return helper;
    }

    private String processTemplate(EmailRequest request){
        var ctx = new Context();
        ctx.setVariables(Map.of(
            "appName", emailConfig.applicationName(),
            "supportEmail", emailConfig.supportEmail(),
            "appUrl", emailConfig.applicationUrl()
        ));
        ctx.setVariables(request.variables());
        return templateEngine.process(request.templateName(), ctx);
    }
}
