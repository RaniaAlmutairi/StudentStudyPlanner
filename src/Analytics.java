import java.time.*;

public class Analytics {
    // (27) procrastination risk in [0..1]
    public double procrastinationRisk(Task t, LocalDate today) {
        if (t.isCompleted()) return 0.0;
        int rem = t.remainingHours();
        long daysLeft = Math.max(0, Duration.between(today.atStartOfDay(), t.getDueDate().atStartOfDay()).toDays());
        double timePressure = rem == 0 ? 0.0 : (rem / (double)Math.max(1, daysLeft)); // hours/day needed
        double priorityFactor = (6 - t.getPriority()) / 5.0; // 1 (high) -> 1.0
        return Math.min(1.0, 0.6 * Math.tanh(timePressure / 3.0) + 0.4 * priorityFactor);
    }

    // (28) focus score [0..1], higher is better
    public double focusScore(Task t, LocalDate today) {
        if (t.isCompleted()) return 1.0;
        double urg = t.urgencyScore(today);
        double progress = 1.0 - (t.remainingHours() / (double)Math.max(1, t.getEstimatedHours()));
        double invUrg = urg == 0 ? 1.0 : 1.0 / Math.min(1000.0, urg);
        return Math.min(1.0, 0.5 * invUrg * 10.0 + 0.5 * progress);
    }
}
