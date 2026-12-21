package com.example.legaltech;

import java.time.LocalDate;

public final class MatterFollowUpServiceTest {
    public static void main(String[] args) {
        MatterFollowUpService service = new MatterFollowUpService(3);
        LocalDate today = LocalDate.of(2026, 10, 24);
        MatterFollowUpService.Decision result = service.decide("lesson-matter", today.plusDays(2), today);
        if (result != MatterFollowUpService.Decision.FOLLOW_UP_REQUIRED) {
            throw new AssertionError("expected follow-up for a deadline inside the three-day window");
        }
        if (service.decide("later-matter", today.plusDays(4), today)
                != MatterFollowUpService.Decision.MONITORED) {
            throw new AssertionError("expected monitoring beyond the window");
        }
        System.out.println("Matter decision test passed");
    }
}
