/**
 * User model represents a registered user/attendee in the database.
 */
public class User {
    private int userId;
    private String name;
    private String email;
    private String phone;
    private String foodCategory;
    private int eventId;
    private String eventName; // Auxiliary field for UI convenience

    public User(int userId, String name, String email, String phone, String foodCategory, int eventId) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.foodCategory = foodCategory;
        this.eventId = eventId;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFoodCategory() {
        return foodCategory;
    }

    public void setFoodCategory(String foodCategory) {
        this.foodCategory = foodCategory;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
}
