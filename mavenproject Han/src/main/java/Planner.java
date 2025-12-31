import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public class Planner {

    private final List<Task> tasks = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    // (8) add course if unique
    public boolean addCourse(Course c) {
        if (findCourseById(c.getId()) != null) {
            return false;
        }
        courses.add(c);
        return true;
    }

    // (9) add task (course optional; if provided, must exist)
    public Task addTask(Task t) {
        if (!t.getCourseId().isEmpty() && findCourseById(t.getCourseId()) == null) {
            throw new IllegalArgumentException("Unknown course: " + t.getCourseId());
        }
        tasks.add(t);
        return t;
    }

    // (10) remove task by id
    public boolean removeTaskById(int id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                tasks.remove(i);
                return true;
            }
        }
        return false;
    }

    // (11) find tasks by course; optionally only open
    public List<Task> findTasksByCourse(String courseId, boolean onlyOpen) {
        List<Task> out = new ArrayList<>();
        for (Task t : tasks) {
            if (courseId.equalsIgnoreCase(t.getCourseId()) && (!onlyOpen || !t.isCompleted())) {
                out.add(t);
            }
        }
        out.sort(Comparator.comparing(Task::getDueDate));
        return out;
    }

    // (12) tasks due within N days (inclusive), excluding completed Rania
    public List<Task> tasksDueInDays(int days, LocalDate today) {
        LocalDate limit = today.plusDays(days);
        List<Task> out = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.isCompleted() && !t.getDueDate().isAfter(limit)) {
                out.add(t);
            }
        }
        out.sort(Comparator.comparing(Task::getDueDate));
        return out;
    }

    // (13) distribute hours fairly across days
    public int[] distributeStudyHours(String courseId, int totalHours, int days) {
        
        if (days <= 0 || totalHours < 0) {
            throw new IllegalArgumentException();
        }
        if (courseId != null && !courseId.isEmpty() && findCourseById(courseId) == null) {
            throw new IllegalArgumentException("Unknown course");
        }
        int base = totalHours / days, rem = totalHours % days;
        int[] plan = new int[days];
        for (int i = 0; i < days; i++) {
            plan[i] = base + (i < rem ? 1 : 0);
        }
        return plan;
    }

    // (14) detect same-day overloads (> max hours
    public List<LocalDate> detectConflicts(LocalDate today, int maxHoursPerDay) {
        Set<LocalDate> dates = new HashSet<>();
        for (Task t : tasks) {
            if (!t.isCompleted() && !t.getDueDate().isBefore(today)) {
                dates.add(t.getDueDate());
            }
        }

        List<LocalDate> conflicts = new ArrayList<>();
        List<LocalDate> sorted = new ArrayList<>(dates);
        Collections.sort(sorted);

        for (LocalDate d : sorted) {
            int sum = 0;
            for (Task t : tasks) {
                if (!t.isCompleted() && d.equals(t.getDueDate())) {
                    sum += t.remainingHours();
                }
            }
            if (sum > maxHoursPerDay) {
                conflicts.add(d);
            }
        }
        return conflicts;
    }

    // (15) suggest allocation for a single date: [taskId, hours]
    public List<int[]> suggestDailyPlan(LocalDate date, int maxHours) {
        if (maxHours <= 0) {
            return Collections.emptyList();
        }
        List<Task> pool = sortTasksByUrgency(date);
        List<int[]> allocation = new ArrayList<>();
        int remaining = maxHours;
        for (Task t : pool) {
           if (remaining <= 0) break;

            int need = t.remainingHours();
            if (need <= 0) continue;

            int give = Math.min(need, Math.max(1, maxHours / 3));// take maxHours then divide be 3 for every task
            give = Math.min(give, remaining);
            allocation.add(new int[]{t.getId(), give});
            remaining -= give;// substract give hours from maxHours
        }
        return allocation;
    }

    // (16) sort open tasks by urgency
    public List<Task> sortTasksByUrgency(LocalDate ref) {
        return tasks.stream()
                .filter(t -> !t.isCompleted())
                .sorted(Comparator.comparingDouble(t -> t.urgencyScore(ref)))
                .collect(Collectors.toList());
    }

    // (17) open tasks
    public List<Task> getOpenTasks() {
        List<Task> out = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.isCompleted()) {
                out.add(t);
            }
        }
        return out;
    }

    // (18) total remaining hours on a specific date
    public int totalRemainingHoursOn(LocalDate date) {
        int sum = 0;
        for (Task t : tasks) {
            if (!t.isCompleted() && date.equals(t.getDueDate())) {// sum total Remaining Hours task with same date that send to method 
                sum += t.remainingHours();
            }
        }
        return sum;
    }

    // (19) find task by id (linear)
    public Task findTaskById(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    // (20) find course by id (linear)
    public Course findCourseById(String id) {
        if (id == null) {
            return null;
        }
        for (Course c : courses) {
            if (id.equalsIgnoreCase(c.getId())) {
                return c;
            }
        }
        return null;
    }

    public List<Task> allTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Course> allCourses() {
        return new ArrayList<>(courses);
    }
}
