import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * ReminderService runs a periodic background daemon checking for events scheduled for tomorrow.
 * It will send reminders to registered users using EmailService.
 */
public class ReminderService {
    private static ScheduledExecutorService scheduler;
    
    // In-memory registry of notified user IDs in the current session to prevent email spam
    private static final Set<Integer> notifiedUserIds = new HashSet<>();

    /**
     * Spawns the background scheduler executing database checks.
     */
    public static void startService() {
        if (scheduler == null || scheduler.isShutdown()) {
            scheduler = Executors.newSingleThreadScheduledExecutor();
            
            // Runs check immediately, and then every 1 minute for demonstration/testing efficiency
            scheduler.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    try {
                        checkAndSendReminders();
                    } catch (Exception e) {
                        System.err.println("[ReminderService] Exception in background checking task: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }, 0, 1, TimeUnit.MINUTES);
            
            System.out.println("[ReminderService] Scheduled background runner initiated. Checking database for tomorrow's events...");
        }
    }

    /**
     * Gracefully terminates the background scheduler.
     */
    public static void stopService() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            System.out.println("[ReminderService] Background scheduler shutdown completed.");
        }
    }

    /**
     * Queries events scheduled exactly 1 day from now, and dispatches reminders to registered users.
     */
    private static void checkAndSendReminders() {
        // Query to match users with events occurring exactly 1 day from now who haven't been notified yet
        String sql = "SELECT u.user_id, u.name AS user_name, u.email AS user_email, " +
                     "e.name AS event_name, e.date AS event_date, e.time AS event_time, e.location AS event_location " +
                     "FROM users u " +
                     "JOIN events e ON u.event_id = e.event_id " +
                     "WHERE e.date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) AND u.reminder_sent = 0";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int reminderCount = 0;
            while (rs.next()) {
                int userId = rs.getInt("user_id");
                
                // Thread-safe check if user has already been notified in current session (extra safety guard)
                synchronized (notifiedUserIds) {
                    if (notifiedUserIds.contains(userId)) {
                        continue;
                    }
                }

                String userName = rs.getString("user_name");
                String userEmail = rs.getString("user_email");
                String eventName = rs.getString("event_name");
                Date eventDate = rs.getDate("event_date");
                Time eventTime = rs.getTime("event_time");
                String eventLocation = rs.getString("event_location");

                // Dispatch email
                boolean emailSent = EmailService.sendReminderEmail(
                    userEmail,
                    userName,
                    eventName,
                    eventDate.toString(),
                    eventTime.toString(),
                    eventLocation
                );

                if (emailSent) {
                    updateReminderSent(userId);
                    synchronized (notifiedUserIds) {
                        notifiedUserIds.add(userId);
                    }
                    reminderCount++;
                }
            }
            
            if (reminderCount > 0) {
                System.out.println("[ReminderService] Successfully dispatched " + reminderCount + " automatic reminder emails.");
            }
            
        } catch (SQLException e) {
            System.err.println("[ReminderService] Database connection/query error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Persistently updates the reminder_sent column in the database for the user.
     */
    private static void updateReminderSent(int userId) {
        String sql = "UPDATE users SET reminder_sent = 1 WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ReminderService] Error updating reminder_sent status for user_id " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
