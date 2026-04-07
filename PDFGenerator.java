package util;

import java.io.FileWriter;

public class PDFGenerator {

    public static void generate(String ticketId, String seats, double amount) {
        try {
            FileWriter fw = new FileWriter("Ticket_" + ticketId + ".txt");

            fw.write("===== BUS TICKET =====\n");
            fw.write("Ticket ID: " + ticketId + "\n");
            fw.write("Seats: " + seats + "\n");
            fw.write("Amount: " + amount + "\n");
            fw.write("Status: CONFIRMED\n");

            fw.close();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}