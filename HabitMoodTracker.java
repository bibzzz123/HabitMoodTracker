package com.mycompany.habitmoodtracker;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * HabitMoodTracker
 * A Java Swing application for tracking daily habits, moods, and journaling.
 * Features:
 * - Dynamic date navigation
 * - Visual mood graphing
 * - Calendar view with heatmap-style indicators
 * - Persistence (In-memory for this version)
 */
public class HabitMoodTracker extends JFrame {

    // ==========================================
    // 1. COLORS & CONSTANTS
    // ==========================================
    // Modern "Flat UI" color palette
    private final Color BG_PRIMARY = new Color(248, 250, 252);     // Main window background
    private final Color BG_SECONDARY = new Color(241, 245, 249);   // Panel backgrounds
    private final Color CARD_BG = new Color(255, 255, 255);        // Cards/Containers
    private final Color ACCENT_PRIMARY = new Color(99, 102, 241);  // Main brand color (Indigo)
    private final Color ACCENT_LIGHT = new Color(165, 180, 252);   // Lighter accent
    private final Color ACCENT_LIGHTER = new Color(224, 231, 255); // Selection highlight
    private final Color SUCCESS = new Color(34, 197, 94);          // Green (Success/Good mood)
    private final Color WARNING = new Color(251, 146, 60);         // Orange (Streak)
    private final Color TEXT_PRIMARY = new Color(15, 23, 42);      // Dark text
    private final Color TEXT_SECONDARY = new Color(100, 116, 139); // Muted text
    private final Color BORDER = new Color(226, 232, 240);         // Light borders

    private final int HISTORY_LIMIT_DAYS = 7; // How far back user can navigate

    // Reflection Questions
    private final String[] Q_MORN = { 
        "What's your main goal for today?", "What are you grateful for?", 
        "How do you want to feel today?", "Who will you connect with today?" 
    };
    private final String[] Q_EVE = { 
        "What was today's highlight?", "What did you learn today?", 
        "What challenge did you overcome?", "What are you looking forward to?" 
    };

    // ==========================================
    // 2. DATA STRUCTURES
    // ==========================================
    private List<Habit> habits = new ArrayList<>();
    // Maps a specific date to a DailyEntry object. Efficient for looking up specific days.
    private Map<LocalDate, DailyEntry> entries = new HashMap<>();
    private LocalDate selectedDate = LocalDate.now();

    // ==========================================
    // 3. UI COMPONENTS
    // ==========================================
    // Panels
    private JPanel pMorn, pEve, pCal, pGraph, pList;
    
    // Inputs
    private JSlider sMorn, sEve;
    private JTextField txtAdd;
    private JButton btnPrevDay, btnNextDay;
    
    // Labels
    private JLabel lDays, lStrk, lHabs, lMood; // Stats
    private JLabel lblMornMood, lblEveMood;    // Dynamic mood labels
    private JLabel lblDateDisplay;             // Header date

    // ==========================================
    // 4. CONSTRUCTOR & MAIN SETUP
    // ==========================================
    public HabitMoodTracker() {
        setTitle("Daily Habit & Mood Tracker");
        setSize(1200, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        getContentPane().setBackground(BG_PRIMARY);
        
        loadAppIcon();
        seedData(); // Load initial sample data
        initUI();
        
        setVisible(true);
    }

    private void loadAppIcon() {
        try {
            java.net.URL iconURL = getClass().getResource("logo_app.png");
            if (iconURL != null) {
                setIconImage(new ImageIcon(iconURL).getImage());
            }
        } catch (Exception e) {
            System.err.println("Logo load failed: " + e.getMessage());
        }
    }

    private void seedData() {
        habits.add(new Habit("", "Drink Water", new Color(59, 130, 246)));
        habits.add(new Habit("", "Read 10 Pages", new Color(168, 85, 247)));
        habits.add(new Habit("", "Meditate", new Color(236, 72, 153)));
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG_PRIMARY);

        main.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_PRIMARY);
        content.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));
        
        content.add(createModernTabs(), BorderLayout.CENTER);
        
        main.add(content, BorderLayout.CENTER);
        add(main);
        
        // Initial data refresh
        updateStats();
        updateDateNavigation(); 
    }

    // ==========================================
    // 5. HEADER & NAVIGATION
    // ==========================================
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(25, 30, 25, 30) 
        ));

        // Title and Date Navigation
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(CARD_BG);
        
        JLabel title = new JLabel("Daily Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(TEXT_PRIMARY);
        
        JPanel dateNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dateNavPanel.setBackground(CARD_BG);
        dateNavPanel.setAlignmentX(Component.LEFT_ALIGNMENT); 

        btnPrevDay = createNavButton("<");
        btnPrevDay.addActionListener(e -> changeDate(-1));

        lblDateDisplay = new JLabel();
        lblDateDisplay.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblDateDisplay.setForeground(TEXT_SECONDARY);
        updateDateLabel(); 

        btnNextDay = createNavButton(">");
        btnNextDay.addActionListener(e -> changeDate(1));

        dateNavPanel.add(btnPrevDay);
        dateNavPanel.add(lblDateDisplay);
        dateNavPanel.add(btnNextDay);
        
        leftPanel.add(title);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(dateNavPanel); 
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(createLogoLabel(), BorderLayout.EAST);
        
        return header;
    }

    private JLabel createLogoLabel() {
        try {
            java.net.URL imgURL = getClass().getResource("logo.png");
            if (imgURL != null) {
                // Resize logic for logo
                ImageIcon originalIcon = new ImageIcon(imgURL);
                Image scaledImg = originalIcon.getImage().getScaledInstance(300, 110, Image.SCALE_SMOOTH);
                JLabel label = new JLabel(new ImageIcon(scaledImg));
                label.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
                return label;
            }
        } catch (Exception e) { /* Ignore if no logo */ }
        return new JLabel(""); 
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(ACCENT_PRIMARY);
        btn.setBackground(ACCENT_LIGHT.brighter()); 
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Logic to handle changing the currently selected date
    private void changeDate(int days) {
        selectedDate = selectedDate.plusDays(days);
        updateDateNavigation();
        updateDateLabel();
        refreshAll(); // Reload all data for the new date
    }

    private void updateDateNavigation() {
        LocalDate today = LocalDate.now();
        btnNextDay.setEnabled(!selectedDate.equals(today));
        
        LocalDate limitDate = today.minusDays(HISTORY_LIMIT_DAYS);
        btnPrevDay.setEnabled(!selectedDate.equals(limitDate));
        
        btnNextDay.setForeground(btnNextDay.isEnabled() ? ACCENT_PRIMARY : Color.LIGHT_GRAY);
        btnPrevDay.setForeground(btnPrevDay.isEnabled() ? ACCENT_PRIMARY : Color.LIGHT_GRAY);
    }

    private void updateDateLabel() {
        String dateText = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        if(selectedDate.equals(LocalDate.now())) {
            dateText += " (Today)";
        }
        lblDateDisplay.setText(dateText);
    }

    // ==========================================
    // 6. MAIN TABS CREATION
    // ==========================================
    private JTabbedPane createModernTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tabs.setBackground(BG_PRIMARY);
        tabs.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        tabs.addTab(" Entry ", initDaily());
        tabs.addTab(" Habits ", initManage());
        tabs.addTab(" Calendar ", initMonth());
        tabs.addTab(" Insights ", initInsights());
        
        // Initial population of tab data
        refreshBox("Morning");
        refreshBox("Evening");
        
        return tabs;
    }

    // --- TAB 1: DAILY ENTRY ---
    private JPanel initDaily() {
        JPanel p = new JPanel(new GridLayout(1, 2, 20, 0));
        p.setBackground(BG_PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        p.add(createSessionPanel("Morning", new Color(251, 191, 36)));
        p.add(createSessionPanel("Evening", new Color(139, 92, 246)));
        
        return p;
    }

    private JPanel createSessionPanel(String type, Color accentColor) {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(0, 20));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        // Session Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_BG);
        JLabel titleLabel = new JLabel(type + " Check-in");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Content Scrollable Area
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(CARD_BG);

        // Section: Habits
        JPanel habitsCard = createInnerCard("Your Habits");
        JPanel habitsList = new JPanel();
        habitsList.setLayout(new BoxLayout(habitsList, BoxLayout.Y_AXIS));
        habitsList.setBackground(CARD_BG);
        if(type.equals("Morning")) pMorn = habitsList; else pEve = habitsList;
        habitsCard.add(habitsList, BorderLayout.CENTER);
        content.add(habitsCard);
        content.add(Box.createVerticalStrut(20));

        // Section: Mood
        JPanel moodCard = createInnerCard("How are you feeling?");
        JPanel moodContent = new JPanel();
        moodContent.setLayout(new BoxLayout(moodContent, BoxLayout.Y_AXIS));
        moodContent.setBackground(CARD_BG);
        
        JLabel moodLabel = new JLabel("Okay");
        moodLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        moodLabel.setForeground(accentColor);
        moodLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        if(type.equals("Morning")) lblMornMood = moodLabel; else lblEveMood = moodLabel;
        
        moodContent.add(moodLabel);
        moodContent.add(Box.createVerticalStrut(15));
        
        JSlider slider = createModernSlider();
        // Dynamic slider change listener
        slider.addChangeListener(e -> {
            String[] moods = {"", "Terrible", "Bad", "Okay", "Good", "Great"};
            String[] colors = {"", "#ef4444", "#f97316", "#64748b", "#10b981", "#22c55e"};
            moodLabel.setText(moods[slider.getValue()]);
            moodLabel.setForeground(Color.decode(colors[slider.getValue()]));
        });
        
        if(type.equals("Morning")) sMorn = slider; else sEve = slider;
        
        moodContent.add(slider);
        moodCard.add(moodContent, BorderLayout.CENTER);
        content.add(moodCard);
        content.add(Box.createVerticalStrut(25));

        // Save Button
        JButton saveBtn = createPrimaryButton("Save " + type + " Entry", accentColor);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.addActionListener(e -> saveEntry(type));
        content.add(saveBtn);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // --- TAB 2: MANAGE HABITS ---
    private JPanel initManage() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(BG_PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Add New Habit Section
        JPanel topCard = createCard();
        topCard.setLayout(new BorderLayout(0, 20));
        topCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel header = new JLabel("Add New Habit");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_PRIMARY);
        topCard.add(header, BorderLayout.NORTH);
        
        JPanel inputPanel = new JPanel(new BorderLayout(15, 0));
        inputPanel.setBackground(CARD_BG);
        
        txtAdd = new JTextField();
        txtAdd.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtAdd.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        txtAdd.addActionListener(e -> addHabit());
        
        JButton addBtn = createPrimaryButton("Add Habit", ACCENT_PRIMARY);
        addBtn.addActionListener(e -> addHabit());
        
        inputPanel.add(txtAdd, BorderLayout.CENTER);
        inputPanel.add(addBtn, BorderLayout.EAST);
        topCard.add(inputPanel, BorderLayout.CENTER);
        
        // Quick Add Buttons
        JPanel quickAdd = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        quickAdd.setBackground(CARD_BG);
        quickAdd.add(new JLabel("Quick add: "));
        
        String[][] quickHabits = {
            {"", "Exercise", "#3b82f6"}, {"", "Healthy Meal", "#10b981"},
            {"", "Digital Detox", "#8b5cf6"}, {"", "Sleep Early", "#6366f1"}
        };
        
        for(String[] h : quickHabits) {
            JButton btn = createChipButton(h[1], Color.decode(h[2]));
            btn.addActionListener(e -> {
                habits.add(new Habit(h[0], h[1], Color.decode(h[2])));
                refreshAll();
            });
            quickAdd.add(btn);
        }
        topCard.add(quickAdd, BorderLayout.SOUTH);
        p.add(topCard, BorderLayout.NORTH);

        // List Existing Habits
        pList = new JPanel();
        pList.setLayout(new BoxLayout(pList, BoxLayout.Y_AXIS));
        pList.setBackground(BG_PRIMARY);
        refreshList();
        
        JScrollPane scrollPane = new JScrollPane(pList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_PRIMARY);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        p.add(scrollPane, BorderLayout.CENTER);
        
        return p;
    }

    // --- TAB 3: CALENDAR ---
    private JPanel initMonth() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(BG_PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 20));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel header = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        card.add(header, BorderLayout.NORTH);
        
        pCal = new JPanel(new GridLayout(0, 7, 10, 10));
        pCal.setBackground(CARD_BG);
        refreshCal();
        
        card.add(pCal, BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        
        return p;
    }

    // --- TAB 4: INSIGHTS ---
    private JPanel initInsights() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(BG_PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Stats Row
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setBackground(BG_PRIMARY);
        
        lDays = createStatCard("📆", "Days Tracked", "0", ACCENT_PRIMARY);
        lStrk = createStatCard("🔥", "Current Streak", "0", WARNING);
        lHabs = createStatCard("✅", "Habits Done", "0", SUCCESS);
        lMood = createStatCard("😊", "Avg Mood", "0.0", new Color(236, 72, 153));
        
        statsPanel.add(lDays); statsPanel.add(lStrk);
        statsPanel.add(lHabs); statsPanel.add(lMood);
        p.add(statsPanel, BorderLayout.NORTH);

        // Graph Area
        JPanel graphCard = createCard();
        graphCard.setLayout(new BorderLayout(0, 15));
        graphCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel graphTitle = new JLabel("Mood Trend");
        graphTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        graphTitle.setForeground(TEXT_PRIMARY);
        graphCard.add(graphTitle, BorderLayout.NORTH);
        
        // Custom PaintComponent for the graph
        pGraph = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGraph((Graphics2D) g);
            }
        };
        pGraph.setBackground(CARD_BG);
        pGraph.setPreferredSize(new Dimension(0, 300));
        
        graphCard.add(pGraph, BorderLayout.CENTER);
        p.add(graphCard, BorderLayout.CENTER);
        
        return p;
    }

    // ==========================================
    // 7. HELPER UI METHODS
    // ==========================================
    private JSlider createModernSlider() {
        JSlider slider = new JSlider(1, 5, 3);
        slider.setBackground(CARD_BG);
        slider.setMajorTickSpacing(1);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(1, new JLabel("1"));
        labels.put(5, new JLabel("5"));
        slider.setLabelTable(labels);
        return slider;
    }

    private JLabel createStatCard(String icon, String label, String value, Color color) {
        // Using HTML for simple multi-line formatting in JLabel
        String html = String.format(
            "<html><div style='text-align:center; padding:10px;'>" +
            "<div style='font-size:32px; margin-bottom:8px;'>%s</div>" +
            "<div style='font-size:28px; font-weight:bold; color:rgb(%d,%d,%d); margin-bottom:5px;'>%s</div>" +
            "<div style='font-size:13px; color:#64748b;'>%s</div>" +
            "</div></html>", icon, color.getRed(), color.getGreen(), color.getBlue(), value, label);
        
        JLabel card = new JLabel(html, SwingConstants.CENTER);
        card.setOpaque(true);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        return card;
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        return card;
    }

    private JPanel createInnerCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);
        card.add(titleLabel, BorderLayout.NORTH);
        return card;
    }

    private JButton createPrimaryButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bgColor.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
        return btn;
    }

    private JButton createChipButton(String text, Color color) {
        // Custom button looking like a "Tag" or "Chip"
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(color);
        btn.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20)); // Transparent bg
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50), 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    // ==========================================
    // 8. LOGIC & DATA HANDLING
    // ==========================================
    private void addHabit() {
        String name = txtAdd.getText().trim();
        if(!name.isEmpty()) {
            habits.add(new Habit("", name, ACCENT_PRIMARY));
            txtAdd.setText("");
            refreshAll();
        }
    }

    // Rebuilds the checklist for Morning/Evening based on current habits
    private void refreshBox(String type) {
        JPanel target = type.equals("Morning") ? pMorn : pEve;
        if(target == null) return;
        
        target.removeAll();
        DailyEntry entry = entries.get(selectedDate);
        Set<String> done = (entry != null) ? 
            (type.equals("Morning") ? entry.doneM : entry.doneE) : new HashSet<>();
        
        // Restore mood slider position if data exists
        if(entry != null) {
            int mood = type.equals("Morning") ? entry.moodM : entry.moodE;
            JSlider slider = type.equals("Morning") ? sMorn : sEve;
            if(mood != -1 && slider != null) slider.setValue(mood);
        } else {
            // Reset to default "Okay" if no data
            JSlider slider = type.equals("Morning") ? sMorn : sEve;
            if(slider != null) slider.setValue(3);
        }
        
        // Render habit checkboxes
        for(Habit habit : habits) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBackground(BG_SECONDARY);
            row.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JCheckBox cb = new JCheckBox();
            cb.setBackground(BG_SECONDARY);
            cb.setSelected(done.contains(habit.getFullName()));
            cb.setFocusPainted(false);
            
            JLabel label = new JLabel(habit.name);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            label.setForeground(TEXT_PRIMARY);
            
            JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            leftPanel.setBackground(BG_SECONDARY);
            leftPanel.add(cb);
            leftPanel.add(label);
            
            row.add(leftPanel, BorderLayout.WEST);
            target.add(row);
        }
        target.revalidate();
        target.repaint();
    }

    private void refreshList() {
        pList.removeAll();
        for(Habit habit : habits) {
            JPanel card = createCard();
            card.setLayout(new BorderLayout(15, 0));
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));
            
            JLabel nameLabel = new JLabel(habit.name);
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            
            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setForeground(new Color(239, 68, 68));
            deleteBtn.setBackground(new Color(254, 226, 226));
            deleteBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            deleteBtn.setFocusPainted(false);
            deleteBtn.addActionListener(e -> {
                habits.remove(habit);
                refreshAll();
            });
            
            card.add(nameLabel, BorderLayout.CENTER);
            card.add(deleteBtn, BorderLayout.EAST);
            pList.add(card);
            pList.add(Box.createVerticalStrut(15));
        }
        pList.revalidate();
        pList.repaint();
    }

    private void refreshAll() {
        refreshList();
        refreshBox("Morning");
        refreshBox("Evening");
        updateStats();
        refreshCal();
        pGraph.repaint();
    }

    private void saveEntry(String type) {
        DailyEntry entry = entries.getOrDefault(selectedDate, new DailyEntry(selectedDate));
        
        JPanel source = type.equals("Morning") ? pMorn : pEve;
        Set<String> done = new HashSet<>();
        
        // Walk through the UI components to find checked boxes
        // Note: In a larger app, we would bind data to a model rather than scraping UI
        for(Component comp : source.getComponents()) {
            if(comp instanceof JPanel) {
                JPanel row = (JPanel) comp;
                for(Component inner : row.getComponents()) {
                    if(inner instanceof JPanel) { // The LeftPanel
                        JPanel leftPanel = (JPanel) inner;
                        if(leftPanel.getComponentCount() > 1 && leftPanel.getComponent(0) instanceof JCheckBox) {
                            JCheckBox cb = (JCheckBox) leftPanel.getComponent(0);
                            if(cb.isSelected()) {
                                JLabel lbl = (JLabel) leftPanel.getComponent(1);
                                done.add(lbl.getText());
                            }
                        }
                    }
                }
            }
        }
        
        int mood = (type.equals("Morning") ? sMorn : sEve).getValue();
        
        // Prompt for journal entry
        String[] questions = type.equals("Morning") ? Q_MORN : Q_EVE;
        String question = questions[new Random().nextInt(questions.length)];
        
        String answer = JOptionPane.showInputDialog(this, question, 
            "Quick Reflection", JOptionPane.QUESTION_MESSAGE);
        
        // Save logic
        if(type.equals("Morning")) {
            entry.doneM = done;
            entry.moodM = mood;
            if(answer != null) entry.noteM = "Q: " + question + "\nA: " + answer;
        } else {
            entry.doneE = done;
            entry.moodE = mood;
            if(answer != null) entry.noteE = "Q: " + question + "\nA: " + answer;
        }
        
        entries.put(selectedDate, entry);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Entry saved successfully!");
    }

    private void updateStats() {
        if(entries.isEmpty()) return;
        
        int days = entries.size();
        int habitsDone = 0;
        int moodCount = 0;
        double moodSum = 0;
        
        for(DailyEntry entry : entries.values()) {
            habitsDone += entry.doneM.size() + entry.doneE.size();
            if(entry.moodM != -1) { moodSum += entry.moodM; moodCount++; }
            if(entry.moodE != -1) { moodSum += entry.moodE; moodCount++; }
        }
        
        double avgMood = moodCount > 0 ? moodSum / moodCount : 0;
        
        // Simple streak logic: check consecutive days backwards from today
        int streak = 0;
        LocalDate date = LocalDate.now();
        while(entries.containsKey(date)) {
            streak++;
            date = date.minusDays(1);
        }

        updateStatCard(lDays, "📆", "Days Tracked", String.valueOf(days), ACCENT_PRIMARY);
        updateStatCard(lStrk, "🔥", "Current Streak", String.valueOf(streak), WARNING);
        updateStatCard(lHabs, "✅", "Habits Done", String.valueOf(habitsDone), SUCCESS);
        updateStatCard(lMood, "😊", "Avg Mood", String.format("%.1f", avgMood), new Color(236, 72, 153));
    }

    private void updateStatCard(JLabel card, String icon, String label, String value, Color color) {
        String html = String.format(
            "<html><div style='text-align:center; padding:10px;'>" +
            "<div style='font-size:32px; margin-bottom:8px;'>%s</div>" +
            "<div style='font-size:28px; font-weight:bold; color:rgb(%d,%d,%d); margin-bottom:5px;'>%s</div>" +
            "<div style='font-size:13px; color:#64748b;'>%s</div>" +
            "</div></html>", icon, color.getRed(), color.getGreen(), color.getBlue(), value, label);
        card.setText(html);
    }

    // ==========================================
    // 9. VISUALIZATION (CALENDAR & GRAPH)
    // ==========================================
    private void refreshCal() {
        pCal.removeAll();
        LocalDate now = LocalDate.now();
        LocalDate firstDay = now.withDayOfMonth(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7;
        
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for(String day : days) {
            JLabel header = new JLabel(day, SwingConstants.CENTER);
            header.setFont(new Font("Segoe UI", Font.BOLD, 13));
            header.setForeground(TEXT_SECONDARY);
            pCal.add(header);
        }
        
        for(int i = 0; i < startDay; i++) pCal.add(new JLabel("")); // Spacer
        
        for(int i = 1; i <= now.lengthOfMonth(); i++) {
            LocalDate date = firstDay.withDayOfMonth(i);
            JPanel dayPanel = new JPanel();
            dayPanel.setLayout(new BoxLayout(dayPanel, BoxLayout.Y_AXIS));
            dayPanel.setBackground(CARD_BG);
            dayPanel.setBorder(BorderFactory.createLineBorder(BORDER, 1));
            
            if(date.equals(selectedDate)) {
                 dayPanel.setBorder(BorderFactory.createLineBorder(ACCENT_PRIMARY, 2));
            }

            JLabel dayLabel = new JLabel(String.valueOf(i));
            dayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            // Color Logic
            if(date.equals(now)) {
                dayLabel.setForeground(Color.WHITE);
                dayPanel.setBackground(SUCCESS);
            } else if (date.equals(selectedDate)) {
                dayLabel.setForeground(ACCENT_PRIMARY);
                dayPanel.setBackground(ACCENT_LIGHTER);
            } else {
                dayLabel.setForeground(TEXT_PRIMARY);
            }
            
            dayPanel.add(Box.createVerticalStrut(8));
            dayPanel.add(dayLabel);
            
            // Dots for morning/evening entries
            DailyEntry entry = entries.get(date);
            if(entry != null) {
                JPanel indicators = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 2));
                indicators.setOpaque(false);
                if(entry.moodM != -1) indicators.add(createMiniDot("M", date.equals(now)));
                if(entry.moodE != -1) indicators.add(createMiniDot("E", date.equals(now)));
                dayPanel.add(indicators);
            }
            
            dayPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayPanel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { showDetails(date); }
            });
            pCal.add(dayPanel);
        }
        pCal.revalidate();
        pCal.repaint();
    }
    
    private JLabel createMiniDot(String text, boolean isDarkBg) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        if(isDarkBg) l.setForeground(Color.WHITE);
        return l;
    }

    private void showDetails(LocalDate date) {
        DailyEntry entry = entries.get(date);
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))).append(" ===\n\n");
        
        if (entry == null) {
            sb.append("No data recorded for this day.");
        } else {
            appendSessionDetails(sb, "MORNING", entry.moodM, entry.doneM, entry.noteM);
            sb.append("\n");
            appendSessionDetails(sb, "EVENING", entry.moodE, entry.doneE, entry.noteE);
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setBackground(CARD_BG);
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Daily Summary", JOptionPane.PLAIN_MESSAGE);
    }
    
    private void appendSessionDetails(StringBuilder sb, String title, int mood, Set<String> habits, String note) {
        sb.append(title).append("\n");
        sb.append("Mood: ").append(mood == -1 ? "Not recorded" : getMoodText(mood)).append("\n");
        if(habits != null && !habits.isEmpty()) {
            sb.append("Habits: ").append(String.join(", ", habits)).append("\n");
        }
        if(note != null) sb.append("Journal: ").append(note).append("\n");
    }

    private String getMoodText(int mood) {
        String[] moods = {"", "Terrible", "Bad", "Okay", "Good", "Great"};
        return (mood >= 1 && mood <= 5) ? moods[mood] : "";
    }

    private void drawGraph(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = pGraph.getWidth();
        int h = pGraph.getHeight();
        int padding = 50;
        
        if(entries.isEmpty()) {
            g.setColor(TEXT_SECONDARY);
            g.drawString("No data yet. Start tracking to see your mood trend!", w/2 - 100, h/2);
            return;
        }
        
        // Draw Axes
        g.setColor(BORDER);
        g.setStroke(new BasicStroke(2));
        g.drawLine(padding, h - padding, w - padding, h - padding); // X-axis
        g.drawLine(padding, padding, padding, h - padding);         // Y-axis
        
        // Draw Y-Axis Labels (1 to 5)
        g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g.setColor(TEXT_SECONDARY);
        for(int i = 1; i <= 5; i++) {
            int y = h - padding - (int)((i / 5.0) * (h - 2 * padding));
            g.drawString(String.valueOf(i), padding - 25, y + 5);
            g.setColor(new Color(226, 232, 240, 100)); // Light grid line
            g.drawLine(padding, y, w - padding, y);
            g.setColor(TEXT_SECONDARY);
        }
        
        // Plot Points
        List<LocalDate> dates = new ArrayList<>(entries.keySet());
        Collections.sort(dates);
        // Limit to last 10 entries for cleaner graph
        if(dates.size() > 10) dates = dates.subList(dates.size() - 10, dates.size());
        
        if(dates.size() < 2) return; // Need 2 points to draw a line
        
        g.setColor(ACCENT_PRIMARY);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        int prevX = -1, prevY = -1;
        for(int i = 0; i < dates.size(); i++) {
            DailyEntry entry = entries.get(dates.get(i));
            double avg = entry.avg();
            if(avg == 0) continue;
            
            int x = padding + (i * (w - 2 * padding) / (dates.size() - 1));
            int y = h - padding - (int)((avg / 5.0) * (h - 2 * padding));
            
            if(prevX != -1) g.drawLine(prevX, prevY, x, y);
            
            g.fillOval(x - 6, y - 6, 12, 12); // Data point dot
            
            // X-Axis Date Labels
            g.setColor(TEXT_SECONDARY);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String dateStr = dates.get(i).format(DateTimeFormatter.ofPattern("M/d"));
            g.drawString(dateStr, x - 10, h - padding + 20);
            g.setColor(ACCENT_PRIMARY);
            
            prevX = x;
            prevY = y;
        }
    }

    // ==========================================
    // 10. INNER CLASSES
    // ==========================================
    class Habit {
        String icon; // Optional emoji/icon string
        String name;
        Color color;
        
        Habit(String icon, String name, Color color) {
            this.icon = icon;
            this.name = name;
            this.color = color;
        }
        
        String getFullName() {
            return icon.isEmpty() ? name : icon + "  " + name;
        }
    }

    class DailyEntry {
        LocalDate date;
        Set<String> doneM = new HashSet<>(); // Morning habits done
        Set<String> doneE = new HashSet<>(); // Evening habits done
        int moodM = -1; // -1 means not set
        int moodE = -1;
        String noteM;
        String noteE;
        
        DailyEntry(LocalDate date) { this.date = date; }
        
        double avg() {
            if(moodM == -1 && moodE == -1) return 0;
            if(moodM == -1) return moodE;
            if(moodE == -1) return moodM;
            return (moodM + moodE) / 2.0;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch(Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(HabitMoodTracker::new);
    }
}