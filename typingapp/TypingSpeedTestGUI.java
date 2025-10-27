import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TypingSpeedTestGUI extends JFrame {
    
    // Components
    private JTextArea sentenceDisplay;
    private JTextField typingInput;
    private JLabel timerLabel, wpmLabel, accuracyLabel;
    private JButton startButton, restartButton;
    private JPanel statsPanel, resultPanel;
    private JLabel resultEmojiLabel, resultTextLabel;
    
    // Game variables
    private String currentSentence = "";
    private long startTime = 0;
    private Timer timer;
    private boolean isTestActive = false;
    
    private static final String[] SENTENCES = {
        "The quick brown fox jumps over the lazy dog near the riverbank.",
        "Programming is the art of telling another human what one wants the computer to do.",
        "Practice makes perfect when learning to type faster and more accurately.",
        "Java Swing is a powerful GUI toolkit for creating desktop applications.",
        "Consistency and dedication are the keys to improving your typing speed.",
        "The beautiful sunset painted the sky with shades of orange and pink.",
        "Technology continues to evolve at an unprecedented rate every single day.",
        "Reading books expands your mind and improves your vocabulary significantly.",
        "A journey of a thousand miles begins with a single step forward.",
        "Success is not final and failure is not fatal in this journey."
    };
    
    public TypingSpeedTestGUI() {
        setTitle("⚡ Typing Speed Test");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        setupLayout();
        
        setVisible(true);
    }
    
    private void initComponents() {
        // Sentence Display
        sentenceDisplay = new JTextArea("Click 'Start Test' to begin!");
        sentenceDisplay.setFont(new Font("Arial", Font.PLAIN, 20));
        sentenceDisplay.setLineWrap(true);
        sentenceDisplay.setWrapStyleWord(true);
        sentenceDisplay.setEditable(false);
        sentenceDisplay.setBackground(new Color(248, 249, 250));
        sentenceDisplay.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(102, 126, 234), 3),
            new EmptyBorder(20, 20, 20, 20)
        ));
        sentenceDisplay.setRows(3);
        
        // Typing Input
        typingInput = new JTextField();
        typingInput.setFont(new Font("Arial", Font.PLAIN, 18));
        typingInput.setEnabled(false);
        typingInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(102, 126, 234), 3),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Stats Panel
        statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBorder(new EmptyBorder(20, 0, 20, 0));
        
        timerLabel = createStatCard("⏱️ Time", "0s");
        wpmLabel = createStatCard("⚡ WPM", "0");
        accuracyLabel = createStatCard("✓ Accuracy", "100%");
        
        statsPanel.add(timerLabel);
        statsPanel.add(wpmLabel);
        statsPanel.add(accuracyLabel);
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        
        startButton = new JButton("Start Test");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setBackground(new Color(102, 126, 234));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(new EmptyBorder(12, 40, 12, 40));
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> startTest());
        
        restartButton = new JButton("Restart");
        restartButton.setFont(new Font("Arial", Font.BOLD, 16));
        restartButton.setBackground(new Color(108, 117, 125));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.setBorder(new EmptyBorder(12, 40, 12, 40));
        restartButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        restartButton.setEnabled(false);
        restartButton.addActionListener(e -> restartTest());
        
        buttonPanel.add(startButton);
        buttonPanel.add(restartButton);
        
        // Result Panel
        resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBackground(new Color(212, 237, 218));
        resultPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(40, 167, 69), 3),
            new EmptyBorder(20, 20, 20, 20)
        ));
        resultPanel.setVisible(false);
        
        resultEmojiLabel = new JLabel("🎉");
        resultEmojiLabel.setFont(new Font("Arial", Font.PLAIN, 48));
        resultEmojiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel resultTitle = new JLabel("Test Complete!");
        resultTitle.setFont(new Font("Arial", Font.BOLD, 24));
        resultTitle.setForeground(new Color(21, 87, 36));
        resultTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        resultTextLabel = new JLabel("");
        resultTextLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        resultTextLabel.setForeground(new Color(21, 87, 36));
        resultTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        resultPanel.add(resultEmojiLabel);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(resultTitle);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(resultTextLabel);
        
        // Input listener
        typingInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (isTestActive) {
                    updateProgress();
                }
            }
        });
        
        // Timer
        timer = new Timer(100, e -> updateTimer());
    }
    
    private JLabel createStatCard(String title, String value) {
        JLabel card = new JLabel("<html><div style='text-align: center;'>" +
            "<p style='font-size: 14px; color: rgba(255,255,255,0.9);'>" + title + "</p>" +
            "<p style='font-size: 32px; font-weight: bold; color: white;'>" + value + "</p>" +
            "</div></html>");
        card.setOpaque(true);
        card.setBackground(new Color(102, 126, 234));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setHorizontalAlignment(SwingConstants.CENTER);
        return card;
    }
    
    private void updateStatCard(JLabel card, String title, String value) {
        card.setText("<html><div style='text-align: center;'>" +
            "<p style='font-size: 14px; color: rgba(255,255,255,0.9);'>" + title + "</p>" +
            "<p style='font-size: 32px; font-weight: bold; color: white;'>" + value + "</p>" +
            "</div></html>");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header Panel (create it here)
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(102, 126, 234));
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("⚡ Typing Speed Test");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Test your typing speed and accuracy!");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.WHITE);
        
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitleLabel);
        
        // Main content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);
        
        contentPanel.add(sentenceDisplay);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(typingInput);
        contentPanel.add(statsPanel);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(startButton);
        buttonPanel.add(restartButton);
        
        contentPanel.add(buttonPanel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(resultPanel);
        
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private void startTest() {
        // Select random sentence
        Random random = new Random();
        currentSentence = SENTENCES[random.nextInt(SENTENCES.length)];
        
        // Reset
        typingInput.setText("");
        typingInput.setEnabled(true);
        typingInput.requestFocus();
        sentenceDisplay.setText(currentSentence);
        sentenceDisplay.setForeground(Color.BLACK);
        
        // Start timer
        startTime = System.currentTimeMillis();
        isTestActive = true;
        timer.start();
        
        // Update UI
        startButton.setEnabled(false);
        restartButton.setEnabled(true);
        resultPanel.setVisible(false);
    }
    
    private void updateTimer() {
        if (!isTestActive) return;
        
        long elapsed = System.currentTimeMillis() - startTime;
        double seconds = elapsed / 1000.0;
        updateStatCard(timerLabel, "⏱️ Time", String.format("%.1fs", seconds));
    }
    
    private void updateProgress() {
        String typed = typingInput.getText();
        
        // Calculate live stats
        long elapsed = System.currentTimeMillis() - startTime;
        double seconds = elapsed / 1000.0;
        
        if (seconds > 0) {
            int wordsTyped = typed.trim().split("\\s+").length;
            int wpm = (int) ((wordsTyped / seconds) * 60);
            updateStatCard(wpmLabel, "⚡ WPM", String.valueOf(wpm));
        }
        
        double accuracy = calculateAccuracy(currentSentence, typed);
        updateStatCard(accuracyLabel, "✓ Accuracy", (int)accuracy + "%");
        
        // Highlight text
        if (typed.length() <= currentSentence.length()) {
            if (currentSentence.startsWith(typed)) {
                sentenceDisplay.setForeground(new Color(40, 167, 69));
            } else {
                sentenceDisplay.setForeground(new Color(220, 53, 69));
            }
        }
        
        // Check if complete
        if (typed.equals(currentSentence)) {
            endTest();
        }
    }
    
    private void endTest() {
        isTestActive = false;
        timer.stop();
        typingInput.setEnabled(false);
        
        long elapsed = System.currentTimeMillis() - startTime;
        double seconds = elapsed / 1000.0;
        
        int wordsTyped = currentSentence.trim().split("\\s+").length;
        int wpm = (int) ((wordsTyped / seconds) * 60);
        double accuracy = calculateAccuracy(currentSentence, typingInput.getText());
        
        showResults(wpm, (int)accuracy);
        startButton.setEnabled(true);
    }
    
    private double calculateAccuracy(String original, String typed) {
        int correct = 0;
        int maxLength = Math.max(original.length(), typed.length());
        
        for (int i = 0; i < Math.min(original.length(), typed.length()); i++) {
            if (original.charAt(i) == typed.charAt(i)) correct++;
        }
        
        return (correct * 100.0) / maxLength;
    }
    
    private void showResults(int wpm, int accuracy) {
        String emoji, message;
        
        if (wpm >= 60 && accuracy >= 95) {
            emoji = "🌟";
            message = String.format("EXCELLENT! You're a typing master with %d WPM and %d%% accuracy!", wpm, accuracy);
        } else if (wpm >= 40 && accuracy >= 90) {
            emoji = "👍";
            message = String.format("GREAT JOB! %d WPM with %d%% accuracy. Keep it up!", wpm, accuracy);
        } else if (wpm >= 25 && accuracy >= 80) {
            emoji = "💪";
            message = String.format("GOOD! %d WPM and %d%% accuracy. Practice more to improve!", wpm, accuracy);
        } else {
            emoji = "📈";
            message = String.format("Keep practicing! %d WPM and %d%% accuracy. You'll get better!", wpm, accuracy);
        }
        
        resultEmojiLabel.setText(emoji);
        resultTextLabel.setText("<html><div style='text-align: center;'>" + message + "</div></html>");
        resultPanel.setVisible(true);
    }
    
    private void restartTest() {
        isTestActive = false;
        timer.stop();
        
        typingInput.setText("");
        typingInput.setEnabled(false);
        sentenceDisplay.setText("Click 'Start Test' to begin!");
        sentenceDisplay.setForeground(Color.BLACK);
        
        updateStatCard(timerLabel, "⏱️ Time", "0s");
        updateStatCard(wpmLabel, "⚡ WPM", "0");
        updateStatCard(accuracyLabel, "✓ Accuracy", "100%");
        
        resultPanel.setVisible(false);
        startButton.setEnabled(true);
        restartButton.setEnabled(false);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new TypingSpeedTestGUI();
        });
    }
}