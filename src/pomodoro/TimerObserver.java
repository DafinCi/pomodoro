package pomodoro;

public interface TimerObserver {
    void onTick(int remainingSeconds, int totalSeconds);

    void onModeChanged(PomodoroMode newMode);

    void onSessionComplete(PomodoroMode completedMode, PomodoroMode nextMode, int completedFocusCount);
}
