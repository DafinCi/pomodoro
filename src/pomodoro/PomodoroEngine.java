package pomodoro;

import javax.swing.Timer;

public class PomodoroEngine {
    private PomodoroMode currentMode;
    private int remainingSeconds;
    private int completedFocusCount;
    private boolean running;

    private final Timer swingTimer;
    private final TimerObserver observer;

    public PomodoroEngine(TimerObserver observer) {
        this.observer = observer;
        this.currentMode = new FocusMode();
        this.remainingSeconds = currentMode.getDurationSeconds();
        this.completedFocusCount = 0;
        this.running = false;
        this.swingTimer = new Timer(1000, e -> tick());
        this.swingTimer.setInitialDelay(1000);
    }

    public PomodoroMode getCurrentMode() {
        return currentMode;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public int getTotalSeconds() {
        return currentMode.getDurationSeconds();
    }

    public int getCompletedFocusCount() {
        return completedFocusCount;
    }

    public boolean isRunning() {
        return running;
    }

    public void start() {
        if (!running) {
            running = true;
            swingTimer.start();
        }
    }

    public void pause() {
        if (running) {
            running = false;
            swingTimer.stop();
        }
    }

    public void reset() {
        pause();
        remainingSeconds = currentMode.getDurationSeconds();
        notifyTick();
    }

    public void setMode(PomodoroMode mode) {
        pause();
        this.currentMode = mode;
        this.remainingSeconds = mode.getDurationSeconds();
        if (observer != null) {
            observer.onModeChanged(currentMode);
            observer.onTick(remainingSeconds, getTotalSeconds());
        }
    }

    public void updateCurrentDuration(int minutes) throws InvalidDurationException {
        pause();
        currentMode.setDurationMinutes(minutes);
        remainingSeconds = currentMode.getDurationSeconds();
        notifyTick();
    }

    public void skipToNextMode() {
        pause();
        PomodoroMode nextMode = currentMode.getNextMode(completedFocusCount);
        setMode(nextMode);
    }

    private void tick() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            notifyTick();
        }
        if (remainingSeconds <= 0) {
            completeSession();
        }
    }

    private void completeSession() {
        pause();
        PomodoroMode completedMode = currentMode;
        if (completedMode instanceof FocusMode) {
            completedFocusCount++;
        }
        PomodoroMode nextMode = completedMode.getNextMode(completedFocusCount);
        currentMode = nextMode;
        remainingSeconds = nextMode.getDurationSeconds();

        if (observer != null) {
            observer.onModeChanged(nextMode);
            observer.onTick(remainingSeconds, getTotalSeconds());
            observer.onSessionComplete(completedMode, nextMode, completedFocusCount);
        }
    }

    private void notifyTick() {
        if (observer != null) {
            observer.onTick(remainingSeconds, getTotalSeconds());
        }
    }

    public static String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
