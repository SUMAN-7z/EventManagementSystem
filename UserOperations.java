import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * UserOperations handles user CRUD operations and email/phone validations.
 */
public class UserOperations {
    
    // Regular expression patterns for user validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[0-9]{10,15}$"
    );

    /**
     * Validates if a string matches the standard email pattern.
     */
    public static boolean isEmailValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates if a string matches a standard 10-15 digit phone format.
     */
    public static boolean isPhoneValid(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Registers a user to an event by storing their details in the users table.
     */
    public static boolean registerUser(String name, String email, String phone, String foodCategory, int eventId) {
        String sql = "INSERT INTO users (name, email, phone, food_category, event_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name.trim());
            pstmt.setString(2, email.trim());
            pstmt.setString(3, phone.trim());
            pstmt.setString(4, foodCategory);
            pstmt.setInt(5, eventId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in registerUser: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returns a list of users registered for a specific event ID.
     */
    public static List<User> getUsersByEventId(int eventId) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT u.*, e.name AS event_name FROM users u " +
                     "JOIN events e ON u.event_id = e.event_id " +
                     "WHERE u.event_id = ? ORDER BY u.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User u = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("food_category"),
                        rs.getInt("event_id")
                    );
                    u.setEventName(rs.getString("event_name"));
                    users.add(u);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in getUsersByEventId: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Removes a user registration by user ID.
     */
    public static boolean removeUserFromEvent(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in removeUserFromEvent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
