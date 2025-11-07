import java.time.*;

public class Task {
    private static int NEXT_ID = 1;

    private final int id;
    private String title;
    private String courseId;        // may be empty
    private LocalDate dueDate;
    private int estimatedHours;
    private int hoursDone;
    private int priority;           // 1..5 (1 = high)
    private boolean completed;

    public Task(String title, String courseId, LocalDate dueDate, int estimatedHours, int priority) {
        this.id = NEXT_ID++;
        this.title = title;
        this.courseId = courseId == null ? "" : courseId;
        this.dueDate = dueDate;
        this.estimatedHours = Math.max(0, estimatedHours);
        this.priority = Math.max(1, Math.min(priority, 5));
        this.hoursDone = 0;
        this.completed = false;
    }

    // getters/setters (NOT counted)
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCourseId() { return courseId; }
    public LocalDate getDueDate() { return dueDate; }
    public int getEstimatedHours() { return estimatedHours; }
    public int getHoursDone() { return hoursDone; }
    public int getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public void setTitle(String title) { this.title = title; }
    public void setCourseId(String courseId) { this.courseId = courseId == null ? "" : courseId; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setEstimatedHours(int h) { this.estimatedHours = Math.max(0, h); }
    public void setPriority(int p) { this.priority = Math.max(1, Math.min(p, 5)); }

    // (1) mark complete; cap progress
    public void complete() {
        this.completed = true;
        this.hoursDone = Math.min(hoursDone, estimatedHours);
    }

    // (2) log hours safely; returns new hoursDone
    public int logHours(int hours) {
        if (hours <= 0 || completed) return hoursDone;
        hoursDone = Math.min(estimatedHours, hoursDone + hours);
        if (hoursDone == estimatedHours) completed = true;
        return hoursDone;
    }

    // (3) remaining hours
    public int remainingHours() {
        return Math.max(0, estimatedHours - hoursDone);
    }

    // (4) postpone (negative to bring earlier)
    public LocalDate postponeDays(int days) {
        dueDate = dueDate.plusDays(days);
        return dueDate;
    }

    // (5) urgency score (smaller = more urgent)
    public double urgencyScore(LocalDate today) {
        if (completed) return Double.POSITIVE_INFINITY;
        long daysLeft = Math.max(0, Duration.between(today.atStartOfDay(), dueDate.atStartOfDay()).toDays());
        return (daysLeft + 1) * priority;
    }

    // (6) days left (0 if past)
    public long daysLeft(LocalDate today) {
        long d = Duration.between(today.atStartOfDay(), dueDate.atStartOfDay()).toDays();
        return Math.max(0, d);
    }

    // (7) overdue check
    public boolean isOverdue(LocalDate today) {
        return !completed && dueDate.isBefore(today);
    }

    @Override
    public String toString() {
        return String.format(
            "#%d \"%s\" [Course:%s, Due:%s, Est:%dh, Done:%dh, Rem:%dh, P:%d%s]",
            id, title, (courseId.isEmpty() ? "-" : courseId), dueDate,
            estimatedHours, hoursDone, remainingHours(), priority,
            completed ? ", ✅" : ""
        );
    }
}
