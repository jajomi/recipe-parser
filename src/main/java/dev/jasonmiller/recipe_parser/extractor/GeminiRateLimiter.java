package dev.jasonmiller.recipe_parser.extractor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class GeminiRateLimiter {

    private final int dailyLimit;
    private int count = 0;
    private LocalDate currentDay = LocalDate.now();

    public GeminiRateLimiter(@Value("${gemini.rate-limit.daily-max:1400}") int dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public synchronized boolean tryAcquire() {
        LocalDate today = LocalDate.now();
        if (!today.equals(currentDay)) {
            currentDay = today;
            count = 0;
        }
        if (count >= dailyLimit) {
            return false;
        }
        count++;
        return true;
    }

    public int getDailyLimit() {
        return dailyLimit;
    }
}
