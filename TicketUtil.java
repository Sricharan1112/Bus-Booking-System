package util;

import java.util.UUID;

public class TicketUtil {
    public static String generateTicketId() {
        return "TKT-" + UUID.randomUUID().toString().substring(0,8);
    }
}