package com.fintrack.service;

import com.fintrack.dto.ProfileDTO;
import com.fintrack.entity.Profile;
import com.fintrack.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final EmailService emailService;
    private final ExpenseService expenseService;
    private final ProfileRepository profileRepository;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Jakarta")
    public void sendDailyReminder(){
        log.info("Job started: sendDailyReminder()");
        List<Profile> users = profileRepository.findAll();

        for (Profile user : users){
            String body = "Hi "+user.getFullName()+", <br><br>"
                    + "This is reminder for you to write always your income and expense on our lovely app :) ";
            emailService.sendMail(user.getEmail(), "Fintrack Reminder", body);
        }
    }

}
