package pomodoro;

import java.awt.Color;

public abstract class PomodoroMode {
    public static final int MIN_MINUTES = 1;
    public static final int MAX_MINUTES = 180;

    private final String modeName;
    private int durationMinutes;
    private final Color accentColor;

    protected PomodoroMode(String modeName, int durationMinutes, Color accentColor) {
        this.modeName = modeName;
        this.durationMinutes = durationMinutes;
        this.accentColor = accentColor;
    }

    public String getModeName() {
        return modeName;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getDurationSeconds() {
        return durationMinutes * 60;
    }

    public Color getAccentColor() {
        return accentColor;
    }

    /**
     * Validates and updates the duration in minutes for this mode.
     */
    public void setDurationMinutes(int minutes) throws InvalidDurationException {
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
            throw new InvalidDurationException(
                    "Duration must be between " + MIN_MINUTES + " and " + MAX_MINUTES + " minutes.");
        }
        this.durationMinutes = minutes;
    }

    public abstract String getCompletionMessage();

    public abstract PomodoroMode getNextMode(int completedFocusCount);
}
