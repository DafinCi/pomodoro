package pomodoro;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main Swing window for the Pomodoro Timer application.
 * Uses multiple javax.swing components, user inputs, event listeners,
 * and exception handling.
 */
public class PomodoroAppFrame extends JFrame implements TimerObserver {
    private static final Color BG_LIGHT = new Color(248, 249, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 37, 41);
    private static final Color TEXT_MUTED = new Color(108, 117, 125);

    private final PomodoroEngine engine;

    private final JPanel headerPanel;
    private final JLabel modeTitleLabel;
    private final JLabel timerLabel;
    private final JProgressBar progressBar;
    private final JLabel sessionCountLabel;

    private final JButton focusModeButton;
    private final JButton shortBreakButton;
    private final JButton longBreakButton;

    private final JButton startPauseButton;
    private final JButton resetButton;
    private final JButton skipButton;

    private final JTextField taskField;
    private final JTextField minutesField;
    private final JButton applyMinutesButton;

    public PomodoroAppFrame() {
        super("Pomodoro Timer");
        this.engine = new PomodoroEngine(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 14));
        rootPanel.setBackground(BG_LIGHT);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));

        // 1. Header with mode name and mode switcher buttons
        headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        modeTitleLabel = new JLabel("Focus", SwingConstants.CENTER);
        modeTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        modeTitleLabel.setForeground(Color.WHITE);
        modeTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel modeSwitchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        modeSwitchPanel.setOpaque(false);
        focusModeButton = createSmallModeButton("Focus");
        shortBreakButton = createSmallModeButton("Short Break");
        longBreakButton = createSmallModeButton("Long Break");
        modeSwitchPanel.add(focusModeButton);
        modeSwitchPanel.add(shortBreakButton);
        modeSwitchPanel.add(longBreakButton);

        headerPanel.add(modeTitleLabel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(modeSwitchPanel);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Center card: countdown, progress bar, controls, and inputs
        JPanel centerCard = new JPanel();
        centerCard.setLayout(new BoxLayout(centerCard, BoxLayout.Y_AXIS));
        centerCard.setBackground(CARD_BG);
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        timerLabel = new JLabel(PomodoroEngine.formatTime(engine.getRemainingSeconds()), SwingConstants.CENTER);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 62));
        timerLabel.setForeground(TEXT_DARK);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressBar = new JProgressBar(0, engine.getTotalSeconds());
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressBar.setPreferredSize(new Dimension(340, 10));
        progressBar.setMaximumSize(new Dimension(340, 10));

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        controlsPanel.setOpaque(false);
        startPauseButton = new JButton("Start");
        resetButton = new JButton("Reset");
        skipButton = new JButton("Skip");
        styleControlButton(startPauseButton, true);
        styleControlButton(resetButton, false);
        styleControlButton(skipButton, false);
        controlsPanel.add(startPauseButton);
        controlsPanel.add(resetButton);
        controlsPanel.add(skipButton);

        // Task input row
        JPanel taskPanel = new JPanel(new BorderLayout(8, 0));
        taskPanel.setOpaque(false);
        taskPanel.setMaximumSize(new Dimension(360, 32));
        JLabel taskLabel = new JLabel("Task:");
        taskLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        taskLabel.setForeground(TEXT_MUTED);
        taskField = new JTextField("Study Java OOP");
        taskField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        taskPanel.add(taskLabel, BorderLayout.WEST);
        taskPanel.add(taskField, BorderLayout.CENTER);

        // Custom duration input row
        JPanel durationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        durationPanel.setOpaque(false);
        JLabel minutesLabel = new JLabel("Minutes (1-180):");
        minutesLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        minutesLabel.setForeground(TEXT_MUTED);
        minutesField = new JTextField(String.valueOf(engine.getCurrentMode().getDurationMinutes()), 4);
        minutesField.setHorizontalAlignment(SwingConstants.CENTER);
        minutesField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        applyMinutesButton = new JButton("Set");
        applyMinutesButton.setFocusPainted(false);
        durationPanel.add(minutesLabel);
        durationPanel.add(minutesField);
        durationPanel.add(applyMinutesButton);

        centerCard.add(timerLabel);
        centerCard.add(Box.createVerticalStrut(12));
        centerCard.add(progressBar);
        centerCard.add(Box.createVerticalStrut(18));
        centerCard.add(controlsPanel);
        centerCard.add(Box.createVerticalStrut(18));
        centerCard.add(taskPanel);
        centerCard.add(Box.createVerticalStrut(12));
        centerCard.add(durationPanel);

        rootPanel.add(centerCard, BorderLayout.CENTER);

        // 3. Footer status
        sessionCountLabel = new JLabel("Completed Focus Sessions: 0", SwingConstants.CENTER);
        sessionCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sessionCountLabel.setForeground(TEXT_MUTED);
        rootPanel.add(sessionCountLabel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        registerEventHandlers();
        applyModeTheme(engine.getCurrentMode());

        setMinimumSize(new Dimension(420, 440));
        pack();
        setLocationRelativeTo(null);
    }

    private JButton createSmallModeButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_DARK);
        return button;
    }

    private void styleControlButton(JButton button, boolean primary) {
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(95, 36));
        if (primary) {
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(new Color(233, 236, 239));
            button.setForeground(TEXT_DARK);
        }
    }

    private void registerEventHandlers() {
        ActionListener handler = new ControlActionHandler();
        startPauseButton.addActionListener(handler);
        resetButton.addActionListener(handler);
        skipButton.addActionListener(handler);
        focusModeButton.addActionListener(handler);
        shortBreakButton.addActionListener(handler);
        longBreakButton.addActionListener(handler);
        applyMinutesButton.addActionListener(handler);
        minutesField.addActionListener(handler);
    }

    private void toggleStartPause() {
        if (engine.isRunning()) {
            engine.pause();
            startPauseButton.setText("Start");
        } else {
            engine.start();
            startPauseButton.setText("Pause");
        }
    }

    /**
     * Nested class handling Swing action events from buttons and input fields.
     */
    private class ControlActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == startPauseButton) {
                toggleStartPause();
            } else if (source == resetButton) {
                engine.reset();
                startPauseButton.setText("Start");
            } else if (source == skipButton) {
                engine.skipToNextMode();
                startPauseButton.setText("Start");
            } else if (source == focusModeButton) {
                switchMode(new FocusMode());
            } else if (source == shortBreakButton) {
                switchMode(new ShortBreakMode());
            } else if (source == longBreakButton) {
                switchMode(new LongBreakMode());
            } else if (source == applyMinutesButton || source == minutesField) {
                applyCustomMinutes();
            }
        }
    }

    private void switchMode(PomodoroMode mode) {
        engine.setMode(mode);
        startPauseButton.setText("Start");
    }

    private void applyCustomMinutes() {
        String rawInput = minutesField.getText().trim();
        try {
            int minutes = Integer.parseInt(rawInput);
            engine.updateCurrentDuration(minutes);
            startPauseButton.setText("Start");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid whole number (e.g. 25).",
                    "Invalid Number",
                    JOptionPane.ERROR_MESSAGE
            );
            minutesField.setText(String.valueOf(engine.getCurrentMode().getDurationMinutes()));
            minutesField.requestFocusInWindow();
        } catch (InvalidDurationException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Duration Out of Range",
                    JOptionPane.WARNING_MESSAGE
            );
            minutesField.setText(String.valueOf(engine.getCurrentMode().getDurationMinutes()));
            minutesField.requestFocusInWindow();
        }
    }

    private void applyModeTheme(PomodoroMode mode) {
        Color accent = mode.getAccentColor();
        headerPanel.setBackground(accent);
        modeTitleLabel.setText(mode.getModeName());
        progressBar.setForeground(accent);
        startPauseButton.setBackground(accent);
        minutesField.setText(String.valueOf(mode.getDurationMinutes()));
    }

    @Override
    public void onTick(int remainingSeconds, int totalSeconds) {
        timerLabel.setText(PomodoroEngine.formatTime(remainingSeconds));
        progressBar.setMaximum(Math.max(1, totalSeconds));
        progressBar.setValue(totalSeconds - remainingSeconds);
    }

    @Override
    public void onModeChanged(PomodoroMode newMode) {
        applyModeTheme(newMode);
    }

    @Override
    public void onSessionComplete(PomodoroMode completedMode, PomodoroMode nextMode, int completedFocusCount) {
        startPauseButton.setText("Start");
        sessionCountLabel.setText("Completed Focus Sessions: " + completedFocusCount);

        try {
            Toolkit.getDefaultToolkit().beep();
        } catch (Exception ignored) {
            // Audio alert is optional if system audio is unavailable.
        }

        String taskText = taskField.getText().trim();
        String taskSuffix = taskText.isEmpty() ? "" : "\nTask: " + taskText;
        JOptionPane.showMessageDialog(
                this,
                completedMode.getCompletionMessage() + taskSuffix + "\nNext: " + nextMode.getModeName(),
                "Session Finished",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
