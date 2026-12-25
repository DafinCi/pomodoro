package pomodoro;

import java.awt.Color;

public class FocusMode extends PomodoroMode {
    public FocusMode() {
        super("Focus", 25, new Color(217, 83, 79));
    }

    @Override
    public String getCompletionMessage() {
        return "Focus session complete! Time to take a break.";
    }

    @Override
    public PomodoroMode getNextMode(int completedFocusCount) {
        if (completedFocusCount > 0 && completedFocusCount % 4 == 0) {
            return new LongBreakMode();
        }
        return new ShortBreakMode();
    }
}
