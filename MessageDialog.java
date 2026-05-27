import java.awt.*;
import java.awt.event.*;

/**
 * MessageDialog displays popup messages (success, error, information) 
 * in a modal AWT Dialog.
 */
public class MessageDialog extends Dialog {
    public MessageDialog(Frame parent, String title, String message) {
        super(parent, title, true); // Set modal
        
        // Design colors
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(10, 15));
        
        // Content message label
        Label msgLabel = new Label(message, Label.CENTER);
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        msgLabel.setForeground(new Color(15, 23, 42)); // Slate text
        add(msgLabel, BorderLayout.CENTER);
        
        // OK Button Panel
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        Button okButton = new Button("OK");
        okButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        okButton.setBackground(new Color(79, 70, 229)); // Indigo primary
        okButton.setForeground(Color.WHITE);
        okButton.setPreferredSize(new Dimension(80, 30));
        
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(okButton);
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
        
        // Standard close operation on window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    @Override
    public Insets getInsets() {
        // Provide padding around the dialog contents
        return new Insets(50, 25, 20, 25);
    }
}
