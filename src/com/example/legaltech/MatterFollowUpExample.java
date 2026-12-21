package com.example.legaltech;

import java.time.LocalDate;

public final class MatterFollowUpExample {
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || args[0].isBlank()) {
            throw new IllegalArgumentException("Usage: MatterFollowUpExample <recipient-email>");
        }
        ServiceConfig config = ServiceConfig.fromEnvironment();
        InfraiClient infrai = new InfraiClient(config);
        MatterFollowUpService service = new MatterFollowUpService(3);
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(2);
        MatterFollowUpService.Decision decision = service.decide("matter-104", deadline, today);

        System.out.println("matter-104 decision: " + decision);
        System.out.println("balance envelope: " + infrai.balance());
        System.out.println("recharge envelope: " + infrai.configureAutorecharge(10.0, 50.0, "matter-104-recharge"));
        String message = service.deliveryMessage("matter-104", "signed-document/matter-104", deadline);
        System.out.println("email envelope: " + infrai.sendEmail(args[0], "Signed document for matter-104", message));
    }
}
