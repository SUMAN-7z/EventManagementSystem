import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;


public class EmailService {
    
    // SMTP Credentials (configured by default for Gmail, modify as needed)
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String SENDER_EMAIL = "YOUREMAIL@gmail.com";//     <<=====================================================
    private static final String SENDER_PASSWORD = "YOUR_PASSWORD_OF_THE_EMAIL";//  <<==============================================


    private static final boolean ENABLE_REAL_EMAIL = true;


    private static Session createSession() {
        Properties prop = new Properties();
        prop.put("mail.smtp.host", SMTP_HOST);
        prop.put("mail.smtp.port", SMTP_PORT);
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true"); // Enable TLS

        return Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });
    }

    /**
     * Sends a registration confirmation email.
     */
    public static boolean sendRegistrationEmail(String recipientEmail, String userName, String eventName, 
                                               String date, String time, String location, String foodCategory) {
        String subject = "Registration Confirmed: " + eventName;
        String content = "Dear " + userName + ",\n\n"
                       + "Thank you for registering for the event: \"" + eventName + "\".\n\n"
                       + "Event Details:\n"
                       + "------------------------------------\n"
                       + "Date: " + date + "\n"
                       + "Time: " + time + "\n"
                       + "Location: " + location + "\n"
                       + "Food Category Selected: " + foodCategory + "\n"
                       + "------------------------------------\n\n"
                       + "We look forward to seeing you at the venue!\n\n"
                       + "Best Regards,\n"
                       + "Event Organizer Administration";

        return sendEmail(recipientEmail, subject, content);
    }

    /**
     * Sends a 1-day before event reminder email.
     */
    public static boolean sendReminderEmail(String recipientEmail, String userName, String eventName, 
                                           String date, String time, String location) {
        String subject = "Reminder: \"" + eventName + "\" is Tomorrow!";
        String content = "Dear " + userName + ",\n\n"
                       + "This is a friendly reminder that the event \"" + eventName + "\" is scheduled for tomorrow.\n\n"
                       + "Event Details:\n"
                       + "------------------------------------\n"
                       + "Date: " + date + "\n"
                       + "Time: " + time + "\n"
                       + "Location: " + location + "\n"
                       + "------------------------------------\n\n"
                       + "Please arrive on time. Safe travels!\n\n"
                       + "Best Regards,\n"
                       + "Event Organizer Administration";

        return sendEmail(recipientEmail, subject, content);
    }

    /**
     * Internal method to dispatch email or log simulation context.
     */
    public static boolean sendEmail(String recipientEmail, String subject, String content) {
        System.out.println("\n===== [EMAIL DISPATCH LOG] =====");
        System.out.println("TO: " + recipientEmail);
        System.out.println("SUBJECT: " + subject);
        System.out.println("BODY:\n" + content);
        System.out.println("================================\n");

        if (!ENABLE_REAL_EMAIL) {
            System.out.println("[EmailService] Simulation Mode: SMTP transmission skipped.");
            return true;
        }

        try {
            Message message = new MimeMessage(createSession());
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);
            message.setText(content);

            Transport.send(message);
            System.out.println("[EmailService] Real email dispatched successfully via SMTP to " + recipientEmail);
            return true;
        } catch (MessagingException e) {
            System.err.println("[EmailService] SMTP transmission failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
