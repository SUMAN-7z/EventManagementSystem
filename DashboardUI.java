import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * DashboardUI provides the primary single-frame administrator dashboard.
 * Navigates views dynamically by swapping center panels.
 */
public class DashboardUI extends Frame {
    private Label lblHeaderTitle;
    private Panel centerContentPanel;
    
    // Theme Colors
    private final Color colorBg = new Color(245, 247, 250);         // Off-White
    private final Color colorCard = new Color(255, 255, 255);       // Pure White
    private final Color colorSlate = new Color(15, 23, 42);         // Slate Text
    private final Color colorBorder = new Color(226, 232, 240);     // Border Grey
    private final Color colorIndigo = new Color(79, 70, 229);       // Indigo Primary
    private final Color colorRed = new Color(239, 68, 68);          // Red Danger
    private final Color colorGreen = new Color(34, 197, 94);        // Green Success

    // Fonts
    private final Font fontTitle = new Font("Segoe UI", Font.BOLD, 20);
    private final Font fontHeader = new Font("Segoe UI", Font.BOLD, 18);
    private final Font fontBody = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font fontLabel = new Font("Segoe UI", Font.BOLD, 13);
    private final Font fontButton = new Font("Segoe UI", Font.BOLD, 13);

    public DashboardUI() {
        super("Event Management System - Admin Dashboard");

        setSize(1024, 680);
        setBackground(colorBg);
        setLayout(new BorderLayout());

        // 1. Top Header Panel
        Panel headerPanel = new Panel(new BorderLayout()) {
            @Override
            public Insets getInsets() {
                return new Insets(15, 25, 15, 25);
            }
        };
        headerPanel.setBackground(colorIndigo);
        
        lblHeaderTitle = new Label("Dashboard Overview", Label.LEFT);
        lblHeaderTitle.setFont(fontTitle);
        lblHeaderTitle.setForeground(Color.WHITE);
        headerPanel.add(lblHeaderTitle, BorderLayout.WEST);

        Label lblWelcome = new Label("Logged in as Admin | Active", Label.RIGHT);
        lblWelcome.setFont(fontBody);
        lblWelcome.setForeground(new Color(224, 231, 255)); // Soft blue-white
        headerPanel.add(lblWelcome, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 2. Left Sidebar Panel
        Panel sidebarPanel = new Panel() {
            @Override
            public Insets getInsets() {
                return new Insets(20, 15, 20, 15);
            }
        };
        sidebarPanel.setBackground(colorSlate);
        sidebarPanel.setLayout(new GridLayout(9, 1, 0, 10)); // 9 rows for buttons + spacer

        // Sidebar Navigation Buttons
        Button btnViewEvents = createSidebarButton("View Events");
        Button btnCreateEvent = createSidebarButton("Create Event");
        Button btnRegisterUser = createSidebarButton("Register Attendee");
        Button btnViewUsers = createSidebarButton("View Attendees");
        Button btnEmailNotification = createSidebarButton("Email Broadcast");
        Button btnLogout = createSidebarButton("Logout");

        // Set logout to red
        btnLogout.setBackground(new Color(220, 38, 38));

        sidebarPanel.add(btnViewEvents);
        sidebarPanel.add(btnCreateEvent);
        sidebarPanel.add(btnRegisterUser);
        sidebarPanel.add(btnViewUsers);
        sidebarPanel.add(btnEmailNotification);
        
        // Spacers for alignment
        for (int i = 0; i < 3; i++) {
            sidebarPanel.add(new Label("")); 
        }
        sidebarPanel.add(btnLogout);

        add(sidebarPanel, BorderLayout.WEST);

        // 3. Center Content Panel (Dynamic)
        centerContentPanel = new Panel(new BorderLayout()) {
            @Override
            public Insets getInsets() {
                return new Insets(20, 20, 20, 20);
            }
        };
        add(centerContentPanel, BorderLayout.CENTER);

        // Action Listeners for Sidebar Buttons
        btnViewEvents.addActionListener(e -> showViewEventsPanel());
        btnCreateEvent.addActionListener(e -> showCreateEventPanel());
        btnRegisterUser.addActionListener(e -> showRegisterUserPanel());
        btnViewUsers.addActionListener(e -> showViewUsersPanel());
        btnEmailNotification.addActionListener(e -> showEmailNotificationPanel());
        
        btnLogout.addActionListener(e -> {
            ConfirmationDialog confirm = new ConfirmationDialog(this, "Logout Confirmation", "Are you sure you want to logout?");
            confirm.setVisible(true);
            if (confirm.isConfirmed()) {
                // Shut down scheduler, dispose current frame, and restart LoginUI
                ReminderService.stopService();
                new LoginUI();
                dispose();
            }
        });

        // Load Default View
        showViewEventsPanel();

        // Center on screen
        setLocationRelativeTo(null);

        // Close request
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ReminderService.stopService();
                System.exit(0);
            }
        });

        setVisible(true);
    }

    /**
     * Helper to styled sidebar button construction.
     */
    private Button createSidebarButton(String labelText) {
        Button btn = new Button(labelText);
        btn.setFont(fontButton);
        btn.setBackground(new Color(51, 65, 85)); // Lighter slate grey
        btn.setForeground(Color.WHITE);
        return btn;
    }

    /**
     * Swaps out the content of the center panel.
     */
    private void setContentPanel(Panel newPanel, String title) {
        lblHeaderTitle.setText(title);
        centerContentPanel.removeAll();
        centerContentPanel.add(newPanel, BorderLayout.CENTER);
        centerContentPanel.validate();
        centerContentPanel.repaint();
    }

    // =========================================================================
    // VIEW 1: VIEW EVENTS PANEL
    // =========================================================================
    private void showViewEventsPanel() {
        Panel mainPanel = new Panel(new BorderLayout(0, 15));
        mainPanel.setBackground(colorBg);

        Label title = new Label("All Scheduled Events", Label.LEFT);
        title.setFont(fontHeader);
        title.setForeground(colorSlate);
        mainPanel.add(title, BorderLayout.NORTH);

        List<Event> events = EventOperations.getAllEvents();

        if (events.isEmpty()) {
            Panel emptyPanel = new Panel(new GridBagLayout());
            emptyPanel.setBackground(colorCard);
            Label lblEmpty = new Label("No events registered yet. Click 'Create Event' to start!", Label.CENTER);
            lblEmpty.setFont(fontBody);
            emptyPanel.add(lblEmpty);
            mainPanel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            // Scrollable event grid
            ScrollPane scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
            
            Panel listPanel = new Panel();
            listPanel.setLayout(new GridLayout(0, 1, 0, 8));
            listPanel.setBackground(colorBg);

            // Table headers
            Panel headerRow = new Panel(new GridLayout(1, 6, 10, 0)) {
                @Override
                public Insets getInsets() { return new Insets(10, 15, 10, 15); }
            };
            headerRow.setBackground(new Color(203, 213, 225)); // Slate header row
            
            String[] cols = {"ID", "Event Name", "Date & Time", "Location", "Description", "Actions"};
            for (String col : cols) {
                Label lblCol = new Label(col);
                lblCol.setFont(fontLabel);
                lblCol.setForeground(colorSlate);
                headerRow.add(lblCol);
            }
            listPanel.add(headerRow);

            // Populate rows
            for (Event ev : events) {
                Panel rowPanel = new Panel(new GridLayout(1, 6, 10, 0)) {
                    @Override
                    public Insets getInsets() { return new Insets(12, 15, 12, 15); }
                };
                rowPanel.setBackground(colorCard);

                Label lblId = new Label(String.valueOf(ev.getEventId()));
                lblId.setFont(fontBody);
                
                Label lblName = new Label(ev.getName());
                lblName.setFont(fontLabel);
                
                Label lblDateTime = new Label(ev.getDate().toString() + " @ " + ev.getTime().toString().substring(0, 5));
                lblDateTime.setFont(fontBody);
                
                Label lblLoc = new Label(ev.getLocation());
                lblLoc.setFont(fontBody);
                
                String descShort = ev.getDescription();
                if (descShort.length() > 20) descShort = descShort.substring(0, 18) + "...";
                Label lblDesc = new Label(descShort);
                lblDesc.setFont(fontBody);

                // Row action buttons panel
                Panel actions = new Panel(new FlowLayout(FlowLayout.LEFT, 5, 0));
                
                Button btnEdit = new Button("Edit");
                btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 11));
                btnEdit.setBackground(colorIndigo);
                btnEdit.setForeground(Color.WHITE);
                btnEdit.addActionListener(e -> showUpdateEventPanel(ev));

                Button btnDel = new Button("Delete");
                btnDel.setFont(new Font("Segoe UI", Font.BOLD, 11));
                btnDel.setBackground(colorRed);
                btnDel.setForeground(Color.WHITE);
                btnDel.addActionListener(e -> {
                    ConfirmationDialog confirm = new ConfirmationDialog(this, "Delete Confirmation", 
                        "Are you sure you want to delete event: " + ev.getName() + "?");
                    confirm.setVisible(true);
                    if (confirm.isConfirmed()) {
                        boolean ok = EventOperations.deleteEvent(ev.getEventId());
                        if (ok) {
                            new MessageDialog(this, "Success", "Event deleted successfully!").setVisible(true);
                            showViewEventsPanel();
                        } else {
                            new MessageDialog(this, "Failure", "Could not delete event.").setVisible(true);
                        }
                    }
                });

                actions.add(btnEdit);
                actions.add(btnDel);

                rowPanel.add(lblId);
                rowPanel.add(lblName);
                rowPanel.add(lblDateTime);
                rowPanel.add(lblLoc);
                rowPanel.add(lblDesc);
                rowPanel.add(actions);

                listPanel.add(rowPanel);
            }

            // Set size dynamically to trigger ScrollPane scrollbars
            int rowHeight = 55;
            listPanel.setPreferredSize(new Dimension(750, 60 + (events.size() * rowHeight)));
            
            scrollPane.add(listPanel);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
        }

        setContentPanel(mainPanel, "View Events");
    }

    // =========================================================================
    // VIEW 2: CREATE EVENT PANEL
    // =========================================================================
    private void showCreateEventPanel() {
        Panel formPanel = new Panel(new BorderLayout(0, 15));
        formPanel.setBackground(colorBg);

        Label title = new Label("Create a New Event", Label.LEFT);
        title.setFont(fontHeader);
        title.setForeground(colorSlate);
        formPanel.add(title, BorderLayout.NORTH);

        Panel card = new Panel(new GridBagLayout()) {
            @Override
            public Insets getInsets() { return new Insets(30, 40, 30, 40); }
        };
        card.setBackground(colorCard);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Form Fields
        Label lblName = new Label("Event Name:");
        lblName.setFont(fontLabel);
        TextField txtName = new TextField(30);
        txtName.setFont(fontBody);

        Label lblDate = new Label("Event Date (YYYY-MM-DD):");
        lblDate.setFont(fontLabel);
        TextField txtDate = new TextField(30);
        txtDate.setFont(fontBody);

        Label lblTime = new Label("Event Time (HH:MM:SS):");
        lblTime.setFont(fontLabel);
        TextField txtTime = new TextField(30);
        txtTime.setFont(fontBody);

        Label lblLoc = new Label("Location:");
        lblLoc.setFont(fontLabel);
        TextField txtLoc = new TextField(30);
        txtLoc.setFont(fontBody);

        Label lblDesc = new Label("Description:");
        lblDesc.setFont(fontLabel);
        TextArea txtDesc = new TextArea("", 4, 30, TextArea.SCROLLBARS_VERTICAL_ONLY);
        txtDesc.setFont(fontBody);

        Button btnSave = new Button("Save Event");
        btnSave.setFont(fontButton);
        btnSave.setBackground(colorIndigo);
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(120, 35));

        // Layout mapping
        gbc.gridx = 0; gbc.gridy = 0; card.add(lblName, gbc);
        gbc.gridx = 1; card.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; card.add(lblDate, gbc);
        gbc.gridx = 1; card.add(txtDate, gbc);

        gbc.gridx = 0; gbc.gridy = 2; card.add(lblTime, gbc);
        gbc.gridx = 1; card.add(txtTime, gbc);

        gbc.gridx = 0; gbc.gridy = 3; card.add(lblLoc, gbc);
        gbc.gridx = 1; card.add(txtLoc, gbc);

        gbc.gridx = 0; gbc.gridy = 4; card.add(lblDesc, gbc);
        gbc.gridx = 1; card.add(txtDesc, gbc);

        gbc.gridx = 1; gbc.gridy = 5; gbc.anchor = GridBagConstraints.EAST;
        card.add(btnSave, gbc);

        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtName.getText().trim();
                String dateStr = txtDate.getText().trim();
                String timeStr = txtTime.getText().trim();
                String loc = txtLoc.getText().trim();
                String desc = txtDesc.getText().trim();

                // 1. Check empty
                if (name.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty() || loc.isEmpty() || desc.isEmpty()) {
                    new MessageDialog(DashboardUI.this, "Validation Error", "All fields are required.").setVisible(true);
                    return;
                }

                // 2. Parse Date
                Date sqlDate;
                try {
                    sqlDate = Date.valueOf(dateStr);
                } catch (IllegalArgumentException ex) {
                    new MessageDialog(DashboardUI.this, "Format Error", "Date must be in format YYYY-MM-DD.").setVisible(true);
                    return;
                }

                // 3. Parse Time
                Time sqlTime;
                try {
                    // Append :00 if user typed HH:MM
                    if (timeStr.length() == 5) timeStr += ":00";
                    sqlTime = Time.valueOf(timeStr);
                } catch (IllegalArgumentException ex) {
                    new MessageDialog(DashboardUI.this, "Format Error", "Time must be in format HH:MM:SS.").setVisible(true);
                    return;
                }

                // 4. Save
                boolean ok = EventOperations.createEvent(name, desc, sqlDate, sqlTime, loc);
                if (ok) {
                    new MessageDialog(DashboardUI.this, "Success", "Event created successfully!").setVisible(true);
                    showViewEventsPanel();
                } else {
                    new MessageDialog(DashboardUI.this, "Failure", "Failed to save event to database.").setVisible(true);
                }
            }
        });

        formPanel.add(card, BorderLayout.CENTER);
        setContentPanel(formPanel, "Create Event");
    }

    // =========================================================================
    // VIEW 3: UPDATE EVENT PANEL
    // =========================================================================
    private void showUpdateEventPanel(Event ev) {
        Panel formPanel = new Panel(new BorderLayout(0, 15));
        formPanel.setBackground(colorBg);

        Label title = new Label("Edit Event Details (ID: " + ev.getEventId() + ")", Label.LEFT);
        title.setFont(fontHeader);
        title.setForeground(colorSlate);
        formPanel.add(title, BorderLayout.NORTH);

        Panel card = new Panel(new GridBagLayout()) {
            @Override
            public Insets getInsets() { return new Insets(30, 40, 30, 40); }
        };
        card.setBackground(colorCard);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        Label lblName = new Label("Event Name:");
        lblName.setFont(fontLabel);
        TextField txtName = new TextField(ev.getName(), 30);
        txtName.setFont(fontBody);

        Label lblDate = new Label("Event Date (YYYY-MM-DD):");
        lblDate.setFont(fontLabel);
        TextField txtDate = new TextField(ev.getDate().toString(), 30);
        txtDate.setFont(fontBody);

        Label lblTime = new Label("Event Time (HH:MM:SS):");
        lblTime.setFont(fontLabel);
        TextField txtTime = new TextField(ev.getTime().toString(), 30);
        txtTime.setFont(fontBody);

        Label lblLoc = new Label("Location:");
        lblLoc.setFont(fontLabel);
        TextField txtLoc = new TextField(ev.getLocation(), 30);
        txtLoc.setFont(fontBody);

        Label lblDesc = new Label("Description:");
        lblDesc.setFont(fontLabel);
        TextArea txtDesc = new TextArea(ev.getDescription(), 4, 30, TextArea.SCROLLBARS_VERTICAL_ONLY);
        txtDesc.setFont(fontBody);

        Button btnUpdate = new Button("Update Event");
        btnUpdate.setFont(fontButton);
        btnUpdate.setBackground(colorIndigo);
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setPreferredSize(new Dimension(120, 35));

        Button btnCancel = new Button("Cancel");
        btnCancel.setFont(fontButton);
        btnCancel.setBackground(new Color(148, 163, 184));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(90, 35));

        gbc.gridx = 0; gbc.gridy = 0; card.add(lblName, gbc);
        gbc.gridx = 1; card.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; card.add(lblDate, gbc);
        gbc.gridx = 1; card.add(txtDate, gbc);

        gbc.gridx = 0; gbc.gridy = 2; card.add(lblTime, gbc);
        gbc.gridx = 1; card.add(txtTime, gbc);

        gbc.gridx = 0; gbc.gridy = 3; card.add(lblLoc, gbc);
        gbc.gridx = 1; card.add(txtLoc, gbc);

        gbc.gridx = 0; gbc.gridy = 4; card.add(lblDesc, gbc);
        gbc.gridx = 1; card.add(txtDesc, gbc);

        Panel buttonRow = new Panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.add(btnCancel);
        buttonRow.add(btnUpdate);

        gbc.gridx = 1; gbc.gridy = 5; gbc.anchor = GridBagConstraints.EAST;
        card.add(buttonRow, gbc);

        btnCancel.addActionListener(e -> showViewEventsPanel());

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtName.getText().trim();
                String dateStr = txtDate.getText().trim();
                String timeStr = txtTime.getText().trim();
                String loc = txtLoc.getText().trim();
                String desc = txtDesc.getText().trim();

                if (name.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty() || loc.isEmpty() || desc.isEmpty()) {
                    new MessageDialog(DashboardUI.this, "Validation Error", "All fields are required.").setVisible(true);
                    return;
                }

                Date sqlDate;
                try {
                    sqlDate = Date.valueOf(dateStr);
                } catch (IllegalArgumentException ex) {
                    new MessageDialog(DashboardUI.this, "Format Error", "Date must be in format YYYY-MM-DD.").setVisible(true);
                    return;
                }

                Time sqlTime;
                try {
                    if (timeStr.length() == 5) timeStr += ":00";
                    sqlTime = Time.valueOf(timeStr);
                } catch (IllegalArgumentException ex) {
                    new MessageDialog(DashboardUI.this, "Format Error", "Time must be in format HH:MM:SS.").setVisible(true);
                    return;
                }

                ConfirmationDialog confirm = new ConfirmationDialog(DashboardUI.this, "Save Changes", 
                    "Are you sure you want to update this event?");
                confirm.setVisible(true);
                if (confirm.isConfirmed()) {
                    boolean ok = EventOperations.updateEvent(ev.getEventId(), name, desc, sqlDate, sqlTime, loc);
                    if (ok) {
                        new MessageDialog(DashboardUI.this, "Success", "Event updated successfully!").setVisible(true);
                        showViewEventsPanel();
                    } else {
                        new MessageDialog(DashboardUI.this, "Failure", "Failed to update event details.").setVisible(true);
                    }
                }
            }
        });

        formPanel.add(card, BorderLayout.CENTER);
        setContentPanel(formPanel, "Update Event");
    }

    // =========================================================================
    // VIEW 4: REGISTER USER PANEL
    // =========================================================================
    private void showRegisterUserPanel() {
        Panel formPanel = new Panel(new BorderLayout(0, 15));
        formPanel.setBackground(colorBg);

        Label title = new Label("Register Attendee to Event", Label.LEFT);
        title.setFont(fontHeader);
        title.setForeground(colorSlate);
        formPanel.add(title, BorderLayout.NORTH);

        List<Event> events = EventOperations.getAllEvents();

        if (events.isEmpty()) {
            Panel emptyPanel = new Panel(new GridBagLayout());
            emptyPanel.setBackground(colorCard);
            Label lblEmpty = new Label("No events available to register attendees. Please create an event first.", Label.CENTER);
            lblEmpty.setFont(fontBody);
            emptyPanel.add(lblEmpty);
            formPanel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            Panel card = new Panel(new GridBagLayout()) {
                @Override
                public Insets getInsets() { return new Insets(30, 40, 30, 40); }
            };
            card.setBackground(colorCard);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);

            Label lblEvent = new Label("Select Event:");
            lblEvent.setFont(fontLabel);
            Choice choiceEvent = new Choice();
            choiceEvent.setFont(fontBody);
            for (Event ev : events) {
                // Store mapped event references in Choice item lists
                choiceEvent.add(ev.getName() + " [ID: " + ev.getEventId() + "]");
            }

            Label lblName = new Label("User Name:");
            lblName.setFont(fontLabel);
            TextField txtName = new TextField(30);
            txtName.setFont(fontBody);

            Label lblEmail = new Label("Email Address:");
            lblEmail.setFont(fontLabel);
            TextField txtEmail = new TextField(30);
            txtEmail.setFont(fontBody);

            Label lblPhone = new Label("Phone Number:");
            lblPhone.setFont(fontLabel);
            TextField txtPhone = new TextField(30);
            txtPhone.setFont(fontBody);

            Label lblFood = new Label("Food Category:");
            lblFood.setFont(fontLabel);
            Choice choiceFood = new Choice();
            choiceFood.setFont(fontBody);
            choiceFood.add("Veg");
            choiceFood.add("Non-Veg");
            choiceFood.add("Vegan");
            choiceFood.add("Others");

            Button btnRegister = new Button("Register");
            btnRegister.setFont(fontButton);
            btnRegister.setBackground(colorGreen); // Styled with green for registrations
            btnRegister.setForeground(Color.WHITE);
            btnRegister.setPreferredSize(new Dimension(120, 35));

            gbc.gridx = 0; gbc.gridy = 0; card.add(lblEvent, gbc);
            gbc.gridx = 1; card.add(choiceEvent, gbc);

            gbc.gridx = 0; gbc.gridy = 1; card.add(lblName, gbc);
            gbc.gridx = 1; card.add(txtName, gbc);

            gbc.gridx = 0; gbc.gridy = 2; card.add(lblEmail, gbc);
            gbc.gridx = 1; card.add(txtEmail, gbc);

            gbc.gridx = 0; gbc.gridy = 3; card.add(lblPhone, gbc);
            gbc.gridx = 1; card.add(txtPhone, gbc);

            gbc.gridx = 0; gbc.gridy = 4; card.add(lblFood, gbc);
            gbc.gridx = 1; card.add(choiceFood, gbc);

            gbc.gridx = 1; gbc.gridy = 5; gbc.anchor = GridBagConstraints.EAST;
            card.add(btnRegister, gbc);

            btnRegister.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String name = txtName.getText().trim();
                    String email = txtEmail.getText().trim();
                    String phone = txtPhone.getText().trim();
                    String food = choiceFood.getSelectedItem();
                    
                    int selIndex = choiceEvent.getSelectedIndex();
                    if (selIndex == -1) return;
                    Event targetEv = events.get(selIndex);

                    // 1. Validation Checks
                    if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                        new MessageDialog(DashboardUI.this, "Validation Error", "All fields are required.").setVisible(true);
                        return;
                    }

                    if (!UserOperations.isEmailValid(email)) {
                        new MessageDialog(DashboardUI.this, "Format Error", "Please provide a valid email format.").setVisible(true);
                        return;
                    }

                    if (!UserOperations.isPhoneValid(phone)) {
                        new MessageDialog(DashboardUI.this, "Format Error", "Phone number must contain 10-15 numeric digits.").setVisible(true);
                        return;
                    }

                    // 2. Database Insert
                    boolean registered = UserOperations.registerUser(name, email, phone, food, targetEv.getEventId());
                    
                    if (registered) {
                        new MessageDialog(DashboardUI.this, "Success", "Attendee registered successfully!").setVisible(true);
                        
                        // 3. Dispatch Email confirmation in background to prevent interface freezes
                        new Thread(() -> {
                            EmailService.sendRegistrationEmail(
                                email, name, targetEv.getName(), 
                                targetEv.getDate().toString(), targetEv.getTime().toString(), 
                                targetEv.getLocation(), food
                            );
                        }).start();

                        // Reset input fields
                        txtName.setText("");
                        txtEmail.setText("");
                        txtPhone.setText("");
                    } else {
                        new MessageDialog(DashboardUI.this, "Database Error", "Failed to register attendee.").setVisible(true);
                    }
                }
            });

            formPanel.add(card, BorderLayout.CENTER);
        }

        setContentPanel(formPanel, "Register User");
    }

    // =========================================================================
    // VIEW 5: VIEW USERS PANEL
    // =========================================================================
    private Choice viewUsersEventChoice;
    private Panel usersListWrapperPanel;

    private void showViewUsersPanel() {
        Panel mainPanel = new Panel(new BorderLayout(0, 15));
        mainPanel.setBackground(colorBg);

        // Header Selection Choice Row
        Panel selectionPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        selectionPanel.setBackground(colorCard);

        Label lblChoice = new Label("Select Event:");
        lblChoice.setFont(fontLabel);
        lblChoice.setForeground(colorSlate);
        selectionPanel.add(lblChoice);

        viewUsersEventChoice = new Choice();
        viewUsersEventChoice.setFont(fontBody);

        List<Event> events = EventOperations.getAllEvents();
        for (Event ev : events) {
            viewUsersEventChoice.add(ev.getName() + " [ID: " + ev.getEventId() + "]");
        }

        selectionPanel.add(viewUsersEventChoice);
        mainPanel.add(selectionPanel, BorderLayout.NORTH);

        usersListWrapperPanel = new Panel(new BorderLayout());
        usersListWrapperPanel.setBackground(colorBg);
        mainPanel.add(usersListWrapperPanel, BorderLayout.CENTER);

        // Trigger dynamic listing when different event is selected
        viewUsersEventChoice.addItemListener(e -> refreshAttendeesList(events));

        // Load list initially
        refreshAttendeesList(events);

        setContentPanel(mainPanel, "View Attendees");
    }

    /**
     * Refreshes the display list of registered users for the selected event choice.
     */
    private void refreshAttendeesList(List<Event> events) {
        usersListWrapperPanel.removeAll();
        
        int selIndex = viewUsersEventChoice.getSelectedIndex();
        if (selIndex == -1 || events.isEmpty()) {
            Panel emptyPanel = new Panel(new GridBagLayout());
            emptyPanel.setBackground(colorCard);
            Label lblEmpty = new Label("No event selected or no events available.", Label.CENTER);
            lblEmpty.setFont(fontBody);
            emptyPanel.add(lblEmpty);
            usersListWrapperPanel.add(emptyPanel, BorderLayout.CENTER);
            usersListWrapperPanel.validate();
            usersListWrapperPanel.repaint();
            return;
        }

        Event selectedEvent = events.get(selIndex);
        List<User> users = UserOperations.getUsersByEventId(selectedEvent.getEventId());

        if (users.isEmpty()) {
            Panel emptyPanel = new Panel(new GridBagLayout());
            emptyPanel.setBackground(colorCard);
            Label lblEmpty = new Label("No attendees registered for this event yet.", Label.CENTER);
            lblEmpty.setFont(fontBody);
            emptyPanel.add(lblEmpty);
            usersListWrapperPanel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            ScrollPane scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
            
            Panel listPanel = new Panel();
            listPanel.setLayout(new GridLayout(0, 1, 0, 8));
            listPanel.setBackground(colorBg);

            // Table headers
            Panel headerRow = new Panel(new GridLayout(1, 6, 10, 0)) {
                @Override
                public Insets getInsets() { return new Insets(10, 15, 10, 15); }
            };
            headerRow.setBackground(new Color(203, 213, 225));
            
            String[] cols = {"ID", "Name", "Email Address", "Phone Number", "Food Option", "Actions"};
            for (String col : cols) {
                Label lblCol = new Label(col);
                lblCol.setFont(fontLabel);
                lblCol.setForeground(colorSlate);
                headerRow.add(lblCol);
            }
            listPanel.add(headerRow);

            // Rows
            for (User u : users) {
                Panel rowPanel = new Panel(new GridLayout(1, 6, 10, 0)) {
                    @Override
                    public Insets getInsets() { return new Insets(12, 15, 12, 15); }
                };
                rowPanel.setBackground(colorCard);

                Label lblId = new Label(String.valueOf(u.getUserId()));
                lblId.setFont(fontBody);

                Label lblName = new Label(u.getName());
                lblName.setFont(fontLabel);

                Label lblEmail = new Label(u.getEmail());
                lblEmail.setFont(fontBody);

                Label lblPhone = new Label(u.getPhone());
                lblPhone.setFont(fontBody);

                Label lblFood = new Label(u.getFoodCategory());
                lblFood.setFont(fontBody);

                Button btnRemove = new Button("Remove");
                btnRemove.setFont(new Font("Segoe UI", Font.BOLD, 11));
                btnRemove.setBackground(colorRed);
                btnRemove.setForeground(Color.WHITE);
                
                btnRemove.addActionListener(e -> {
                    ConfirmationDialog confirm = new ConfirmationDialog(this, "Remove Registration", 
                        "Are you sure you want to remove attendee: " + u.getName() + " from this event?");
                    confirm.setVisible(true);
                    if (confirm.isConfirmed()) {
                        boolean ok = UserOperations.removeUserFromEvent(u.getUserId());
                        if (ok) {
                            new MessageDialog(this, "Success", "Attendee registration removed successfully!").setVisible(true);
                            refreshAttendeesList(events);
                        } else {
                            new MessageDialog(this, "Failure", "Could not remove attendee registration.").setVisible(true);
                        }
                    }
                });

                rowPanel.add(lblId);
                rowPanel.add(lblName);
                rowPanel.add(lblEmail);
                rowPanel.add(lblPhone);
                rowPanel.add(lblFood);
                rowPanel.add(btnRemove);

                listPanel.add(rowPanel);
            }

            int rowHeight = 55;
            listPanel.setPreferredSize(new Dimension(750, 60 + (users.size() * rowHeight)));

            scrollPane.add(listPanel);
            usersListWrapperPanel.add(scrollPane, BorderLayout.CENTER);
        }

        usersListWrapperPanel.validate();
        usersListWrapperPanel.repaint();
    }

    // =========================================================================
    // VIEW 6: EMAIL BROADCAST PANEL
    // =========================================================================
    private void showEmailNotificationPanel() {
        Panel mainPanel = new Panel(new BorderLayout(0, 15));
        mainPanel.setBackground(colorBg);

        Label title = new Label("Email Broadcast System", Label.LEFT);
        title.setFont(fontHeader);
        title.setForeground(colorSlate);
        mainPanel.add(title, BorderLayout.NORTH);

        List<Event> events = EventOperations.getAllEvents();

        if (events.isEmpty()) {
            Panel emptyPanel = new Panel(new GridBagLayout());
            emptyPanel.setBackground(colorCard);
            Label lblEmpty = new Label("No events registered. Please create an event before sending broadcasts.", Label.CENTER);
            lblEmpty.setFont(fontBody);
            emptyPanel.add(lblEmpty);
            mainPanel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            Panel card = new Panel(new GridBagLayout()) {
                @Override
                public Insets getInsets() { return new Insets(30, 40, 30, 40); }
            };
            card.setBackground(colorCard);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 10, 10, 10);

            Label lblEvent = new Label("Target Event:");
            lblEvent.setFont(fontLabel);
            Choice choiceEvent = new Choice();
            choiceEvent.setFont(fontBody);
            for (Event ev : events) {
                choiceEvent.add(ev.getName() + " [ID: " + ev.getEventId() + "]");
            }

            Label lblSubject = new Label("Email Subject:");
            lblSubject.setFont(fontLabel);
            TextField txtSubject = new TextField(30);
            txtSubject.setFont(fontBody);

            Label lblBody = new Label("Message Body:");
            lblBody.setFont(fontLabel);
            TextArea txtBody = new TextArea("", 6, 30, TextArea.SCROLLBARS_VERTICAL_ONLY);
            txtBody.setFont(fontBody);

            Button btnSend = new Button("Broadcast Email");
            btnSend.setFont(fontButton);
            btnSend.setBackground(colorIndigo);
            btnSend.setForeground(Color.WHITE);
            btnSend.setPreferredSize(new Dimension(140, 35));

            gbc.gridx = 0; gbc.gridy = 0; card.add(lblEvent, gbc);
            gbc.gridx = 1; card.add(choiceEvent, gbc);

            gbc.gridx = 0; gbc.gridy = 1; card.add(lblSubject, gbc);
            gbc.gridx = 1; card.add(txtSubject, gbc);

            gbc.gridx = 0; gbc.gridy = 2; card.add(lblBody, gbc);
            gbc.gridx = 1; card.add(txtBody, gbc);

            gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
            card.add(btnSend, gbc);

            btnSend.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String subject = txtSubject.getText().trim();
                    String body = txtBody.getText().trim();
                    int selIndex = choiceEvent.getSelectedIndex();
                    
                    if (selIndex == -1) return;
                    Event targetEv = events.get(selIndex);

                    if (subject.isEmpty() || body.isEmpty()) {
                        new MessageDialog(DashboardUI.this, "Validation Error", "Please provide both Subject and Body.").setVisible(true);
                        return;
                    }

                    // Retrieve registered users
                    List<User> recipients = UserOperations.getUsersByEventId(targetEv.getEventId());
                    if (recipients.isEmpty()) {
                        new MessageDialog(DashboardUI.this, "No Recipients", "There are no registered users for this event.").setVisible(true);
                        return;
                    }

                    btnSend.setEnabled(false);
                    btnSend.setLabel("Sending...");

                    // Trigger non-blocking multi-threaded email dispatches
                    new Thread(() -> {
                        int count = 0;
                        for (User recipient : recipients) {
                            boolean sent = EmailService.sendEmail(recipient.getEmail(), subject, body);
                            if (sent) count++;
                        }
                        
                        final int sentCount = count;
                        // Swap UI elements back on the Event Dispatch Thread (EDT)
                        EventQueue.invokeLater(() -> {
                            btnSend.setEnabled(true);
                            btnSend.setLabel("Broadcast Email");
                            txtSubject.setText("");
                            txtBody.setText("");
                            new MessageDialog(DashboardUI.this, "Broadcast Finished", 
                                "Sent emails to " + sentCount + " out of " + recipients.size() + " registered attendees.")
                                .setVisible(true);
                        });
                    }).start();
                }
            });

            mainPanel.add(card, BorderLayout.CENTER);
        }

        setContentPanel(mainPanel, "Broadcast Emails");
    }
}
