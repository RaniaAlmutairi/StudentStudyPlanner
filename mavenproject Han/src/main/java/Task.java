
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
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCourseId() {
        return courseId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public int getHoursDone() {
        return hoursDone;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId == null ? "" : courseId;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setEstimatedHours(int h) {
        this.estimatedHours = Math.max(0, h);
    }

    public void setPriority(int p) {
        this.priority = Math.max(1, Math.min(p, 5));
    }

    // (1) mark complete; cap progress
    public void complete() {
        this.completed = true;
        this.hoursDone = Math.min(hoursDone, estimatedHours);

    }

public int logHours(int hours) {

    // 1. Reject zero or negative input
    if (hours <= 0) {
        System.out.println("Hours must be > 0.");
        return hoursDone;
    }

    // 2. Reject unrealistic input (>= 10)
    if (hours >= 11) {
        System.out.println("Unrealistic input! Hours must be between 1 and 10 included.");
        return hoursDone;
    }

    // 3. Reject if already completed
    if (completed) {
        System.out.println("Task already completed. You cannot log more hours.");
        return hoursDone;
    }

    // 4. Accept valid logging
    hoursDone += hours;

    // 5. Auto-complete if enough hours logged
    if (hoursDone >= estimatedHours) {
        completed = true;
    }

    return hoursDone;
}


    // (3) remaining hours
    public int remainingHours() {
        // here i add this condation when user mark task as complate return the remining hours done 0 
        if (completed) {
            return 0;
        }
        return Math.max(0, estimatedHours - hoursDone);
    }

    // (4) postpone (negative to bring earlier)
    public LocalDate postponeDays(int days) {
        dueDate = dueDate.plusDays(days);
        return dueDate;
    }

    // (5) urgency score (smaller = more urgent)
    public double urgencyScore(LocalDate today) {
        if (completed) {
            return Double.POSITIVE_INFINITY;
        }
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
