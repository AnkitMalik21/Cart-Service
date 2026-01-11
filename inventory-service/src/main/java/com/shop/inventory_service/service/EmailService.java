package com.shop.inventory_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Email Service - Sends email notifications
 *
 * CONFIGURATION OPTIONS:
 * 1. SMTP Enabled: Sends actual emails via Gmail/SMTP
 * 2. SMTP Disabled: Logs email content to console (for development)
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${email.from}")
    private String fromEmail;

    @Value("${email.enabled:false}")
    private boolean emailEnabled;

    /**
     * Sends purchase confirmation email
     *
     * If SMTP not configured, logs email content instead
     *
     * @param toEmail Customer email
     * @param productName Product name
     * @param quantity Quantity purchased
     * @param remainingStock Remaining stock
     */

     public void sendPurchaseConfirmation(String toEmail,
                                          String productName,
                                          Integer quantity,
                                          Integer remainingStock){
         String subject = "Purchase Successful - Order confirmation";
         String body = buildEmailBody(productName,quantity,remainingStock);

         if(emailEnabled){
             try{
                 sendEmail(toEmail,subject,body);
                 log.info("Email send successfully | To: {}",toEmail);
             } catch (Exception e) {
                 log.error("Failed to send email | To:{} | Error: {}",toEmail,e.getMessage());

                 //Don't throw exception - email failure shouldn't fail entire transaction
                 //In production, you might want to queue for retry
             }
         }else{
             // Development mode - jsut log email content
             logEmailContent(toEmail,subject,body);
         }
     }

    /**
     * Sends email via SMTP
     */
    private void sendEmail(String toEmail,String subject,String body){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(subject);
        message.setText(body);

        mailSender.send(message);
    }

    /**
     * Logs email content to console (development mode)
     */

    private void logEmailContent(String toEmail,String subject,String body){
        log.info("Email simulation (SMTP disabled)");
        System.out.println("EMAIL sent");
        System.out.println("=".repeat(60));
        System.out.println("To: " + subject);
        System.out.println("Subject: " + subject);
        System.out.println("Body: ");
        System.out.println(body);
        System.out.println("=".repeat(60) + "\n");
    }

    private String buildEmailBody(String productName,Integer quantity,Integer remainingStock){
        return String.format(
                """
                Dear Customer,
                Thank you for your purchase!
                
                Order Details:
                - Product: %s
                - QuantityL %d
                - Remaining Stock: %d
                
                Your order has been confirmed and will be processed shortly.
                
                Best regards,
                Shop Team        
                """,
                productName,quantity,remainingStock
        );
    }
}
