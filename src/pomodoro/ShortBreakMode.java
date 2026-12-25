package pomodoro;

import java.awt.Color;

public class ShortBreakMode extends PomodoroMode {
    public ShortBreakMode() {
        super("Short Break", 5, new Color(42, 157, 143));
    }

    @Override
    public String getCompletionMessage() {
        return "Short break is over! Ready to focus again?";
    }

    @Override
    public PomodoroMode getNextMode(int completedFocusCount) {
        return new FocusMode();
    }
}
