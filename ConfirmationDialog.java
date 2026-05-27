import java.awt.*;
import java.awt.event.*;

/**
 * ConfirmationDialog displays a modal dialog with Yes and No buttons 
 * to prompt the admin before proceeding with operations (e.g. deletion).
 */
public class ConfirmationDialog extends Dialog {
    private boolean confirmed = false;

    public ConfirmationDialog(Frame parent, String title, String message) {
        super(parent, title, true); // Set modal
        
        // Design colors
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(10, 15));
        
        // Content message label
        Label msgLabel = new Label(message, Label.CENTER);
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msgLabel.setForeground(new Color(15, 23, 42)); // Slate text
        add(msgLabel, BorderLayout.CENTER);
        
        // Buttons Panel (Yes / No)
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        
        Button yesButton = new Button("Yes");
        yesButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        yesButton.setBackground(new Color(239, 68, 68)); // Red accent for confirm / delete
        yesButton.setForeground(Color.WHITE);
        yesButton.setPreferredSize(new Dimension(85, 30));
        
        Button noButton = new Button("No");
        noButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        noButton.setBackground(new Color(148, 163, 184)); // Muted grey for cancel
        noButton.setForeground(Color.WHITE);
        noButton.setPreferredSize(new Dimension(85, 30));
        
        yesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = true;
                dispose();
            }
        });
        
        noButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = false;
                dispose();
            }
        });
        
        buttonPanel.add(yesButton);
        buttonPanel.add(noButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Set dialog size
        setSize(380, 160);
        setResizable(false);
        
        // Center the dialog relative to parent frame
        if (parent != null) {
            int x = parent.getX() + (parent.getWidth() - getWidth()) / 2;
            int y = parent.getY() + (parent.getHeight() - getHeight()) / 2;
            setLocation(x, y);
        } else {
            setLocationRelativeTo(null);
        }
        
        // Close operation
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmed = false;
                dispose();
            }
        });
    }
    
    /**
     * Checks whether the user clicked "Yes".
     *
     * @return true if Yes was clicked, false otherwise
     */
    public boolean isConfirmed() {
        return confirmed;
    }
    
    @Override
    public Insets getInsets() {
        return new Insets(50, 25, 20, 25);
    }
}
