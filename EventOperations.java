import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EventOperations manages CRUD operations for the events table in MySQL.
 */
public class EventOperations {

    /**
     * Inserts a new event record into the database.
     */
    public static boolean createEvent(String name, String description, Date date, Time time, String location) {
        String sql = "INSERT INTO events (name, description, date, time, location) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setDate(3, date);
            pstmt.setTime(4, time);
            pstmt.setString(5, location);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in createEvent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all events from the database ordered by date and time.
     */
    public static List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY date ASC, time ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                events.add(new Event(
                    rs.getInt("event_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDate("date"),
                    rs.getTime("time"),
                    rs.getString("location")
                ));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in getAllEvents: " + e.getMessage());
            e.printStackTrace();
        }
        return events;
    }

    /**
     * Fetches a specific event by its ID.
     */
    public static Event getEventById(int eventId) {
        String sql = "SELECT * FROM events WHERE event_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Event(
                        rs.getInt("event_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDate("date"),
                        rs.getTime("time"),
                        rs.getString("location")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in getEventById: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Updates an existing event details.
     */
    public static boolean updateEvent(int eventId, String name, String description, Date date, Time time, String location) {
        String sql = "UPDATE events SET name = ?, description = ?, date = ?, time = ?, location = ? WHERE event_id = ?";
        String resetSql = "UPDATE users SET reminder_sent = 0 WHERE event_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             PreparedStatement resetPstmt = conn.prepareStatement(resetSql)) {
            
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setDate(3, date);
            pstmt.setTime(4, time);
            pstmt.setString(5, location);
            pstmt.setInt(6, eventId);
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                // Reset reminder_sent flag for all users registered to this event
                resetPstmt.setInt(1, eventId);
                resetPstmt.executeUpdate();
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("SQL Error in updateEvent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes an event by its ID. (Child user registrations are deleted due to ON DELETE CASCADE)
     */
    public static boolean deleteEvent(int eventId) {
        String sql = "DELETE FROM events WHERE event_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, eventId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in deleteEvent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
