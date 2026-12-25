package pomodoro;

import java.awt.Color;

public class LongBreakMode extends PomodoroMode {
    public LongBreakMode() {
        super("Long Break", 15, new Color(69, 123, 157));
    }

    @Override
    public String getCompletionMessage() {
        return "Long break finished! Let's start a fresh Pomodoro cycle.";
    }

    @Override
    public PomodoroMode getNextMode(int completedFocusCount) {
        return new FocusMode();
    }
}
