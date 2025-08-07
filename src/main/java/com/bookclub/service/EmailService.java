package com.bookclub.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtpEmail(String email, String otp){
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("Minnesota Odugara Katte Registration OTP");
        msg.setText("Thank you for registering to me a member of Odugara Katte. Your OTP is : " + otp + " (Expires in 5 Minutes");
        mailSender.send(msg);
    }



}
