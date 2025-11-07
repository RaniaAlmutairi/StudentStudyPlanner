import java.time.*;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final Planner planner = new Planner();
    private static final GradeBook grades = new GradeBook();
    private static final Scheduler scheduler = new Scheduler();
    private static final Analytics analytics = new Analytics();

    public static void main(String[] args) {
        // Optional seed courses for quick testing
        planner.addCourse(new Course("CPCS498", "Graduation Project", 3));
        planner.addCourse(new Course("OS361", "Operating Systems", 4));

        while (true) {
            System.out.println("\n=== Student Study Planner ===");
            System.out.println("1) Add Course");
            System.out.println("2) List Courses");
            System.out.println("3) Add Task");
            System.out.println("4) List All Tasks");
            System.out.println("5) Log Task Progress");
            System.out.println("6) Mark Task Completed");
            System.out.println("7) Postpone Task");
            System.out.println("8) Tasks Due Within N Days");
            System.out.println("9) Detect Workload Conflicts");
            System.out.println("10) Suggest Today Plan");
            System.out.println("11) Record Grade Component");
            System.out.println("12) Show Course Average");
            System.out.println("13) GPA & Needed Score");
            System.out.println("14) Remove Task");
            System.out.println("15) Exit");
            System.out.print("Enter choice: ");
            int ch = readInt();

switch (ch) {
    case 1:
        addCourse();
        break;
    case 2:
        listCourses();
        break;
    case 3:
        addTask();
        break;
    case 4:
        listTasks();
        break;
    case 5:
        logProgress();
        break;
    case 6:
        markCompleted();
        break;
    case 7:
        postponeTask();
        break;
    case 8:
        tasksDueSoon();
        break;
    case 9:
        detectConflicts();
        break;
    case 10:
        suggestTodayPlan();
        break;
    case 11:
        recordGrade();
        break;
    case 12:
        showCourseAverage();
        break;
    case 13:
        showGpaAndNeeded();
        break;
    case 14:
        removeTask();
        break;
    case 15:
        System.out.println("Goodbye 👋");
        return;
    default:
        System.out.println("Invalid choice.");
}

        }
    }

    // ---------- Menu handlers ----------
    private static void addCourse() {
        System.out.print("Course ID (e.g., CPCS498): ");
        String id = readNonEmptyLine();
        System.out.print("Course name: ");
        String name = readNonEmptyLine();
        System.out.print("Credits (>=1): ");
        int credits = readIntMin(1);
        boolean ok = planner.addCourse(new Course(id, name, credits));
        System.out.println(ok ? "✅ Added." : "⚠️ Course already exists.");
    }

    private static void listCourses() {
        List<Course> cs = planner.allCourses();
        if (cs.isEmpty()) { System.out.println("No courses yet."); return; }
        for (Course c : cs) System.out.println("- " + c);
    }

    private static void addTask() {
        System.out.print("Task title: ");
        String title = readNonEmptyLine();
        System.out.print("Course ID (empty if none): ");
        String courseId = sc.nextLine().trim();
        if (!courseId.isEmpty() && planner.findCourseById(courseId) == null) {
            System.out.println("⚠️ Unknown course. Add the course first.");
            return;
        }
        System.out.print("Due date (YYYY-MM-DD): ");
        LocalDate due = readDate();
        System.out.print("Estimated hours (>=0): ");
        int est = readIntMin(0);
        System.out.print("Priority (1=high .. 5=low): ");
        int p = clamp(readInt(), 1, 5);

        Task t = new Task(title, courseId, due, est, p);
        planner.addTask(t);
        System.out.println("✅ Added: " + t);
    }

    private static void listTasks() {
        List<Task> ts = planner.allTasks();
        if (ts.isEmpty()) { System.out.println("No tasks."); return; }
        for (Task t : ts) System.out.println(t);
    }

    private static void logProgress() {
        Task t = askTaskById();
        if (t == null) return;
        System.out.print("Hours to add (>0): ");
        int h = readIntMin(1);
        t.logHours(h);
        System.out.println("✅ Updated: " + t);
    }

    private static void markCompleted() {
        Task t = askTaskById();
        if (t == null) return;
        t.complete();
        System.out.println("✅ Marked completed: " + t);
    }

    private static void postponeTask() {
        Task t = askTaskById();
        if (t == null) return;
        System.out.print("Days to shift (negative=earlier): ");
        int d = readInt();
        t.postponeDays(d);
        System.out.println("✅ New due date: " + t.getDueDate());
    }

    private static void tasksDueSoon() {
        System.out.print("Days from today (>=0): ");
        int d = readIntMin(0);
        List<Task> soon = planner.tasksDueInDays(d, LocalDate.now());
        if (soon.isEmpty()) System.out.println("No tasks due within " + d + " day(s).");
        else soon.forEach(System.out::println);
    }

    private static void detectConflicts() {
        System.out.print("Max daily study hours allowed: ");
        int max = readIntMin(1);
        List<LocalDate> bad = planner.detectConflicts(LocalDate.now(), max);
        if (bad.isEmpty()) System.out.println("✅ No overloaded days.");
        else { System.out.println("⚠️ Overloaded:"); for (LocalDate d : bad) System.out.println("- " + d); }
    }

    private static void suggestTodayPlan() {
        System.out.print("Max hours to study today: ");
        int max = readIntMin(1);
        List<int[]> plan = planner.suggestDailyPlan(LocalDate.now(), max);
        if (plan.isEmpty()) { System.out.println("Nothing to allocate."); return; }
        int total=0;
        for (int[] p : plan) {
            Task t = planner.findTaskById(p[0]);
            System.out.println("• Task #" + p[0] + " (" + (t==null?"?":t.getTitle()) + "): " + p[1] + "h");
            total += p[1];
        }
        System.out.println("Total for today: " + total + "h");
    }

    private static void recordGrade() {
        System.out.print("Course ID: ");
        String cid = readNonEmptyLine();
        if (planner.findCourseById(cid) == null) {
            System.out.println("⚠️ Unknown course.");
            return;
        }
        System.out.print("Score (0..100): ");
        double s = readDoubleRange(0, 100);
        System.out.print("Weight (0..1]: ");
        double w = readDoubleRangeOpen(0, 1); // custom helper below accepts (0,1]
        grades.recordGrade(cid, s, w);
        System.out.println("✅ Recorded.");
    }

    private static void showCourseAverage() {
        System.out.print("Course ID: ");
        String cid = readNonEmptyLine();
        double avg = grades.courseAverage(cid);
        System.out.printf("Average for %s: %.2f%n", cid, avg);
    }

    private static void showGpaAndNeeded() {
        double gpa = grades.overallGPA(planner.allCourses());
        System.out.printf("🎓 GPA: %.2f%n", gpa);
        System.out.print("Course ID to compute needed score: ");
        String cid = readNonEmptyLine();
        System.out.print("Target average (0..100): ");
        double target = readDoubleRange(0, 100);
        System.out.print("Remaining weight (0..1]: ");
        double rw = readDoubleRangeOpen(0, 1);
        double need = grades.neededScoreToReach(cid, target, rw);
        if (Double.isNaN(need)) System.out.println("❌ Impossible or invalid remaining weight.");
        else System.out.printf("You need %.2f on the remaining %.2f of the grade.%n", need, rw);
    }

    private static void removeTask() {
        Task t = askTaskById();
        if (t == null) return;
        boolean ok = planner.removeTaskById(t.getId());
        System.out.println(ok ? "🗑️ Removed." : "❌ Not found.");
    }

    private static Task askTaskById() {
        System.out.print("Task ID: ");
        int id = readInt();
        Task t = planner.findTaskById(id);
        if (t == null) System.out.println("❌ Task not found.");
        return t;
    }

    // ---------- input helpers (robust & clear) ----------
    private static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }

    private static int readInt() {
        while (!sc.hasNextInt()) { System.out.print("Enter a valid integer: "); sc.next(); }
        int v = sc.nextInt(); sc.nextLine(); return v;
    }

    private static int readIntMin(int min) {
        while (true) {
            int v = readInt();
            if (v >= min) return v;
            System.out.print("Must be >= " + min + ". Try again: ");
        }
    }

    private static double readDouble() {
        while (!sc.hasNextDouble()) { System.out.print("Enter a valid number: "); sc.next(); }
        double v = sc.nextDouble(); sc.nextLine(); return v;
    }

    private static double readDoubleRange(double lo, double hi) {
        while (true) {
            double v = readDouble();
            if (v >= lo && v <= hi) return v;
            System.out.print("Enter a number in [" + lo + ", " + hi + "]: ");
        }
    }

    // (0,1] range
    private static double readDoubleRangeOpen(double loExclusive, double hiInclusive) {
        while (true) {
            double v = readDouble();
            if (v > loExclusive && v <= hiInclusive) return v;
            System.out.print("Enter a number in (" + loExclusive + ", " + hiInclusive + "]: ");
        }
    }

    private static String readNonEmptyLine() {
        String s;
        do { s = sc.nextLine().trim(); if (s.isEmpty()) System.out.print("Please enter a value: "); } while (s.isEmpty());
        return s;
    }

    private static LocalDate readDate() {
        while (true) {
            String s = sc.nextLine().trim();
            try { return LocalDate.parse(s); }
            catch (Exception e) { System.out.print("Use format YYYY-MM-DD: "); }
        }
    }
}