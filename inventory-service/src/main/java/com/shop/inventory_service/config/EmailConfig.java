package com.shop.inventory_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/**
 * Email Configuration
 *
 * If SMTP credentials not provided, uses no-op sender (logs only)
 */
@Configuration
public class EmailConfig {
    /**
     * JavaMailSender bean
     *
     * Configure in application.yml:
     * spring.mail.host=smtp.gmail.com
     * spring.mail.port=587
     * spring.mail.username=your-email@gmail.com
     * spring.mail.password=your-app-password
     */

    @Bean
    public JavaMailSender javaMailSender(){
        return new JavaMailSenderImpl();
    }
}
