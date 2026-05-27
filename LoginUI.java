import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * LoginUI renders the administrator login GUI screen using AWT components.
 * Validates credentials via JDBC PreparedStatement against the MySQL database.
 */
public class LoginUI extends Frame {
    private TextField txtUsername;
    private TextField txtPassword;
    private Button btnLogin;

    public LoginUI() {
        super("Event Management System - Admin Login");

        // Styling configuration
        setSize(420, 340);
        setResizable(false);
        setBackground(new Color(240, 242, 245)); // Soft grey background
        setLayout(new GridBagLayout()); // Centered alignment container

        // Fonts
        Font titleFont = new Font("Segoe UI", Font.BOLD, 22);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);

        // Core colors
        Color slateText = new Color(15, 23, 42);
        Color indigoBtn = new Color(79, 70, 229);

        // Main Login Card
        Panel loginCard = new Panel() {
            @Override
            public Insets getInsets() {
                return new Insets(20, 25, 20, 25); // Padding inside the card
            }
        };
        loginCard.setBackground(Color.WHITE);
        loginCard.setLayout(new GridLayout(6, 1, 8, 8));

        // Form Title
        Label lblTitle = new Label("Admin Login", Label.CENTER);
        lblTitle.setFont(titleFont);
        lblTitle.setForeground(slateText);
        loginCard.add(lblTitle);

        // Username Label & TextField
        Label lblUsername = new Label("Username:");
        lblUsername.setFont(labelFont);
        lblUsername.setForeground(slateText);
        loginCard.add(lblUsername);

        txtUsername = new TextField(24);
        txtUsername.setFont(inputFont);
        loginCard.add(txtUsername);

        // Password Label & TextField
        Label lblPassword = new Label("Password:");
        lblPassword.setFont(labelFont);
        lblPassword.setForeground(slateText);
        loginCard.add(lblPassword);

        txtPassword = new TextField(24);
        txtPassword.setFont(inputFont);
        txtPassword.setEchoChar('*'); // Mask password inputs
        loginCard.add(txtPassword);

        // Login Submit Button
        btnLogin = new Button("Login");
        btnLogin.setFont(buttonFont);
        btnLogin.setBackground(indigoBtn);
        btnLogin.setForeground(Color.WHITE);

        // Action Listener
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        loginCard.add(btnLogin);

        // Place card in center of the frame
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        add(loginCard, gbc);

        // Center on screen
        setLocationRelativeTo(null);

        // Window close listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        // Make window visible
        setVisible(true);
    }

    /**
     * Validates input values and checks credentials in MySQL.
     */
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        // 1. Inputs validation
        if (username.isEmpty() || password.isEmpty()) {
            MessageDialog alert = new MessageDialog(this, "Input Required", 
                "Please enter both username and password.");
            alert.setVisible(true);
            return;
        }

        // 2. Database validation using PreparedStatement
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Success! Start background automation services and load main screen
                    ReminderService.startService();
                    new DashboardUI();
                    
                    // Close login window
                    dispose();
                } else {
                    // Failed attempt
                    MessageDialog alert = new MessageDialog(this, "Login Failed", 
                        "Invalid username or password credentials.");
                    alert.setVisible(true);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Database Login Check Error: " + ex.getMessage());
            MessageDialog alert = new MessageDialog(this, "Connection Error", 
                "Cannot connect to Database. Please verify MySQL service is running.");
            alert.setVisible(true);
        }
    }

    /**
     * Application Main method.
     */
    public static void main(String[] args) {
        new LoginUI();
    }
}
