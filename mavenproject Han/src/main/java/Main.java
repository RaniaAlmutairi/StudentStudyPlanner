
import java.time.*;
import java.util.*;

public class Main {


    private static Scanner sc = new Scanner(System.in);// for fake input
    private static final Planner planner = new Planner();
    private static final GradeBook grades = new GradeBook();
    private static final Scheduler scheduler = new Scheduler();
    private static final Analytics analytics = new Analytics();

   

    public static void main(String[] args) {
        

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
            System.out.println("15) Show Task Urgency Score");
            System.out.println("16) Distribute Study Hours");
            System.out.println("17) Show Task Procrastination Risk");
            System.out.println("18) Show Task Focus Score");
            System.out.println("19) Find Free Study Slots");

            System.out.println("20) Exit");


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
                    showUrgencyScore();
                    break;
                case 16:
                    distributeStudyHours();
                    break;
              case 17:
                    showProcrastinationRisk();
                    break;
                case 18:
                    showFocusScore();
                    break;
                case 19:
                    findFreeStudySlots();
                    break;

                case 20:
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
        if (cs.isEmpty()) {
            System.out.println("No courses yet.");
            return;
        }
        for (Course c : cs) {
            System.out.println("- " + c);
        }
    }

    private static void addTask() {//RANIA's NOTE HERE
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
        //Rania: here i change readIntMin(0); to readIntMin(1); 
        //because in my method Log Hours it is not allowed to log 0 hours (will mark complate)
        //at the same time i need to make the user 
        //not to Enter an Estimation larger than  10 hours 
        System.out.print("Estimated hours (1–10): ");
        int est = readRange(1, 10);
        System.out.print("Priority (1=high .. 5=low): ");
        int p = clamp(readInt(), 1, 5);

        Task t = new Task(title, courseId, due, est, p);
        planner.addTask(t);
        System.out.println("✅ Added: " + t);
    }

    private static void listTasks() {
        List<Task> ts = planner.allTasks();
        if (ts.isEmpty()) {
            System.out.println("No tasks.");
            return;
        }
        for (Task t : ts) {
            System.out.println(t);
        }
    }

    private static void logProgress() {
        Task t = askTaskById();
        if (t == null) {
            return;
        }
        System.out.print("Hours to add: ");
        int h = readInt();

        int before = t.getHoursDone();
        int result = t.logHours(h);

        if (result > before) {
            System.out.println("✅ Updated: " + t);
        }
    }

    private static void markCompleted() {
        Task t = askTaskById();
        if (t == null) {
            return;
        }
        t.complete();
        System.out.println("✅ Marked completed: " + t);
    }

    private static void postponeTask() {
        Task t = askTaskById();
        if (t == null) {
            return;
        }
        System.out.print("Days to shift (negative=earlier): ");
        int d = readInt();
        t.postponeDays(d);
        System.out.println("✅ New due date: " + t.getDueDate());
    }

    private static void tasksDueSoon() {
        System.out.print("Days from today (>=0): ");
        int d = readIntMin(0);
        List<Task> soon = planner.tasksDueInDays(d, LocalDate.now());
        if (soon.isEmpty()) {
            System.out.println("No tasks due within " + d + " day(s).");
        } else {
            soon.forEach(System.out::println);
        }
    }

    
    private static void detectConflicts() {
        System.out.print("Max daily study hours allowed: ");
        int max = readIntMin(1);
        List<LocalDate> bad = planner.detectConflicts(LocalDate.now(), max);
        if (bad.isEmpty()) {
            System.out.println("✅ No overloaded days.");
        } else {
            System.out.println("⚠️ Overloaded:");
            for (LocalDate d : bad) {
                System.out.println("- " + d);
            }
        }
    }

    private static void suggestTodayPlan() {
        System.out.print("Max hours to study today: ");
        int max = readIntMin(1);
        List<int[]> plan = planner.suggestDailyPlan(LocalDate.now(), max);
        if (plan.isEmpty()) {
            System.out.println("Nothing to allocate.");
            return;
        }
        int total = 0;
        for (int[] p : plan) {
            Task t = planner.findTaskById(p[0]);
            System.out.println("• Task #" + p[0] + " (" + (t == null ? "?" : t.getTitle()) + "): " + p[1] + "h");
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

    /*
    // to check only on method not on both main and method
    private static void recordGrade() {
    System.out.print("Course ID: ");
    String cid = readNonEmptyLine();

    if (planner.findCourseById(cid) == null) {
        System.out.println("Unknown course.");
        return;
    }

    System.out.print("Score: ");
    double s = readDouble();   // no validation

    System.out.print("Weight: ");
    double w = readDouble();   // no validation

    try {
        grades.recordGrade(cid, s, w);
        System.out.println("Recorded.");
    } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

     */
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
        if (Double.isNaN(need)) {
            System.out.println("❌ Impossible or invalid remaining weight.");
        } else {
            System.out.printf("You need %.2f on the remaining %.2f of the grade.%n", need, rw);
        }
    }

    private static void removeTask() {
        Task t = askTaskById();
        if (t == null) {
            return;
        }
        boolean ok = planner.removeTaskById(t.getId());
        System.out.println(ok ? "🗑️ Removed." : "❌ Not found.");
    }

    private static Task askTaskById() {
        System.out.print("Task ID: ");
        int id = readInt();
        Task t = planner.findTaskById(id);
        if (t == null) {
            System.out.println("❌ Task not found.");
        }
        return t;
    }
    private static void showUrgencyScore() {
        List<Task> tasks = planner.allTasks();

        if (tasks.isEmpty()) {
            System.out.println("No tasks.");
            return;
        }

        // Sort using urgencyScore() — smaller score = more urgent add this 
        tasks.sort(Comparator.comparingDouble(t -> t.urgencyScore(LocalDate.now())));

        System.out.println("\n=== Tasks Ordered by Urgency (Most Least) ===");

        for (Task t : tasks) {
            double score = t.urgencyScore(LocalDate.now());
            System.out.printf("Task #%d | %s | urgency = %s\n",
                    t.getId(),
                    t.getTitle(),
                    score == Double.POSITIVE_INFINITY ? "not important" : String.format("%.3f", score)
            );
        }
    }
    
    
   private static void distributeStudyHours() {

    String courseId;
    while (true) {
        System.out.print("Course ID (or press ENTER to skip): ");
        courseId = sc.nextLine().trim();

        if (courseId.isEmpty()) {
            courseId = null; 
            break;
        }

        if (planner.findCourseById(courseId) != null) {
            break; // valid course
        }

        System.out.println("⚠️ Course not found! Please enter an existing course.");
    }

    int hours;
    while (true) {
        System.out.print("Total study hours: ");
        hours = readInt();

        if (hours < 0) {
            System.out.println("⚠️ Study hours cannot be negative. Please enter 0 or more.");
        } else {
            break;
        }
    }
    int days;
    while (true) {
        System.out.print("Number of days: ");
        days = readInt();

        if (days == 0) {
            System.out.println("⚠️ Days cannot be zero. Please enter a number greater than 0.");
        } 
        else if (days < 0) {
            System.out.println("⚠️ Days cannot be negative. Please enter a positive number.");
        } 
        else {
            break; 
        }
    }

    
    try {
        int[] plan = planner.distributeStudyHours(courseId, hours, days);

        System.out.println("\nHours Distribution:");
        for (int i = 0; i < plan.length; i++) {
            System.out.println("Day " + (i + 1) + ": " + plan[i] + " hour(s)");
        }

    } catch (IllegalArgumentException e) {
        
    }
}
   
   
    private static void showProcrastinationRisk() {
        Task t = askTaskById();
        if (t == null) {
            return;
        }

        double score = analytics.procrastinationRisk(t, LocalDate.now());

        System.out.printf("Procrastination Risk for Task #%d (%s): %.3f\n",
                t.getId(), t.getTitle(), score);
    }

    private static void showFocusScore() {
        Task t = askTaskById();
        if (t == null) {
            return;
        }

        double score = analytics.focusScore(t, LocalDate.now());

        System.out.printf("Focus Score for Task #%d (%s): %.3f\n",
                t.getId(), t.getTitle(), score);
    }

    private static void findFreeStudySlots() {
        System.out.print("How many study hours do you need? ");
        int needed = readIntMin(1);

        System.out.println("Enter busy hours (8–22). Type -1 to stop:");
        Set<Integer> busy = new HashSet<>();

        while (true) {
            int h = readInt();
            if (h == -1) {
                break;
            }

            if (h < 8 || h > 22) {
                System.out.println("Hour must be between 8 and 22.");
                continue;
            }
            busy.add(h);
        }

        List<Integer> result = scheduler.findFreeSlots(busy, needed);

        if (result.isEmpty()) {
            System.out.println("No free hours available.");
        } else {
            System.out.println("Free study slots:");
            for (int h : result) {
                System.out.println("- " + h + ":00");
            }
        }
    }

    
    // ---------- input helpers (robust & clear) ----------
    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid integer: ");
            sc.next();
        }
        int v = sc.nextInt();
        sc.nextLine();
        return v;
    }

    private static int readIntMin(int min) {
        while (true) {
            int v = readInt();
            if (v >= min) {
                return v;
            }
            System.out.print("Must be >= " + min);
        }
    }

    private static double readDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        double v = sc.nextDouble();
        sc.nextLine();
        return v;
    }

    private static double readDoubleRange(double lo, double hi) {
        while (true) {
            double v = readDouble();
            if (v >= lo && v <= hi) {
                return v;
            }
            System.out.print("Enter a number in [" + lo + ", " + hi + "]: ");
        }
    }

    // (0,1] range
    private static double readDoubleRangeOpen(double loExclusive, double hiInclusive) {
        while (true) {
            double v = readDouble();
            if (v > loExclusive && v <= hiInclusive) {
                return v;
            }
            System.out.print("Enter a number in (" + loExclusive + ", " + hiInclusive + "]: ");
        }
    }

    private static String readNonEmptyLine() {
        String s;
        do {
            s = sc.nextLine().trim();
            if (s.isEmpty()) {
                System.out.print("Please enter a value: ");
            }
        } while (s.isEmpty());
        return s;
    }

    private static LocalDate readDate() {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return LocalDate.parse(s);
            } catch (Exception e) {
                System.out.print("Use format YYYY-MM-DD: ");
            }
        }
    }

    //i add this method for estimation hours must be between 1 and 10 included
    private static int readRange(int min, int max) {
        while (true) {
            int v = readInt();
            if (v >= min && v <= max) {
                return v;
            }
            System.out.print("Must be between " + min + " and " + max + ". Try again: ");
        }
    }

    

}
