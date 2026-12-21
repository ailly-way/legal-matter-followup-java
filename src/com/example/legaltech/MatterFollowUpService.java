package com.example.legaltech;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class MatterFollowUpService {
    public enum Decision { FOLLOW_UP_REQUIRED, MONITORED }

    private final int followUpWindowDays;

    public MatterFollowUpService(int followUpWindowDays) {
        if (followUpWindowDays < 0) throw new IllegalArgumentException("window must be non-negative");
        this.followUpWindowDays = followUpWindowDays;
    }

    public Decision decide(String matterId, LocalDate deadline, LocalDate today) {
        if (matterId == null || matterId.isBlank()) throw new IllegalArgumentException("matter id is required");
        long days = ChronoUnit.DAYS.between(today, deadline);
        return days <= followUpWindowDays ? Decision.FOLLOW_UP_REQUIRED : Decision.MONITORED;
    }

    public String deliveryMessage(String matterId, String signedDocumentUrl, LocalDate deadline) {
        return "Matter " + matterId + " has a signed document ready at " + signedDocumentUrl
                + ". Deadline: " + deadline + ". Please review and acknowledge.";
    }
}
