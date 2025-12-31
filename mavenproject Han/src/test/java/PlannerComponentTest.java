import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Rania
 */
public class PlannerComponentTest {

    private Planner planner;

    private Course Course1, Course2, Course3;

    private Task q1, h1, p1;
    private Task q2, h2, p2;
    private Task q3, h3, p3;

    @Before
    public void setUp() {
        planner = new Planner();

        Course1 = new Course("CPIT260", "Operating Systems", 3);
        Course2 = new Course("CPIT240", "Database Systems", 3);
        Course3 = new Course("CPIT455", "Software Engineering", 3);

        planner.addCourse(Course1);
        planner.addCourse(Course2);
        planner.addCourse(Course3);

        LocalDate today = LocalDate.now();

        q1 = new Task("Quiz", "CPIT260", today.plusDays(1), 2, 2);
        h1 = new Task("HW", "CPIT260", today.plusDays(2), 3, 3);
        p1 = new Task("Project", "CPIT260", today.plusDays(5), 5, 1);

        q2 = new Task("Quiz", "CPIT240", today.plusDays(1), 2, 2);
        h2 = new Task("HW", "CPIT240", today.plusDays(3), 4, 3);
        p2 = new Task("Project", "CPIT240", today.plusDays(7), 6, 1);

        q3 = new Task("Quiz", "CPIT455", today.plusDays(2), 3, 2);
        h3 = new Task("HW", "CPIT455", today.plusDays(4), 4, 3);
        p3 = new Task("Project", "CPIT455", today.plusDays(6), 7, 1);

        planner.addTask(q1);
        planner.addTask(h1);
        planner.addTask(p1);
        planner.addTask(q2);
        planner.addTask(h2);
        planner.addTask(p2);
        planner.addTask(q3);
        planner.addTask(h3);
        planner.addTask(p3);
    }

    @Test
    public void testAddCourseAndTasks() {

        assertEquals(3, planner.allCourses().size());
        assertEquals(9, planner.allTasks().size());

    }

    @Test
    public void testRemoveTaskById() {
        boolean T1 = planner.removeTaskById(h2.getId());
        assertTrue(T1);
        assertNull(planner.findTaskById(h2.getId()));
    }

    @Test
    public void testDistributeStudyHours() {

        int studyHours = 10;// total study hours for Course CPIT455
        int Days = 3; // days to study
        int[] plan = planner.distributeStudyHours("CPIT455", studyHours, Days);
        assertArrayEquals(new int[]{4, 3, 3}, plan);

    }

    @Test
    public void testDetectConflicts() {

        LocalDate today = LocalDate.now();
        int maxHours = 6;
        List<LocalDate> conf = planner.detectConflicts(today, maxHours);
        assertEquals(1, conf.size());
        assertEquals(today.plusDays(6), conf.get(0));

    }

    @Test
    public void testSuggestDailyPlan() {
        LocalDate target = LocalDate.now().plusDays(1);
        List<int[]> plan = planner.suggestDailyPlan(target, 6);
        assertTrue(plan.size() > 0);
//1) q1 → score 2
//2) q2 → score 2
//3) q3 → score 4
//4) p1 → score 5
//5) p3 → score 6
//6) h1 → score 6
//7) p2 → score 7
//8) h2 → score 9
//9) h3 → score 12

// q1
        assertEquals(q1.getId(), plan.get(0)[0]);
        assertEquals(2, plan.get(0)[1]);

// q2
        assertEquals(q2.getId(), plan.get(1)[0]);
        assertEquals(2, plan.get(1)[1]);

// q3
        assertEquals(q3.getId(), plan.get(2)[0]);
        assertEquals(2, plan.get(2)[1]);
    }


    /**
     * Test of tasksDueInDays method, of class Planner.
     *
     * This method returns all active tasks that are due within the specified
     * number of days from today, sorted by the soonest due date.
     */
    //RANIA
// ------------------------ TasksDueInDays  Tests ------------------------
    @Test
    public void testTasksDueInDays_NoTasks() {
        planner = new Planner(); // reset → no tasks
        planner.addCourse(new Course("TEST101", "Test Course", 3)); // valid course to satisfy constructor

        LocalDate today = LocalDate.now();
        List<Task> act = planner.tasksDueInDays(5, today);

        assertTrue(act.isEmpty());
    }

    @Test
    public void testTasksDueInDays_AllCompleted() {
        planner = new Planner(); // reset
        planner.addCourse(new Course("CPIT260", "Operating Systems", 3));

        LocalDate today = LocalDate.now();

        Task t = new Task("Quiz 1", "CPIT260", today.plusDays(1), 2, 2);
        t.logHours(2); // make it completed
        planner.addTask(t);

        List<Task> act = planner.tasksDueInDays(5, today);

        assertTrue(act.isEmpty()); // completed tasks should not appear
    }

    @Test
    public void testTasksDueInDays_AfterLimit() {
        planner = new Planner(); // reset
        planner.addCourse(new Course("CPIT435", "Computer Networks", 3));

        LocalDate today = LocalDate.now();

        Task t = new Task("Assignment 3", "CPIT435", today.plusDays(10), 2, 3); // outside limit
        planner.addTask(t);

        List<Task> act = planner.tasksDueInDays(3, today);

        assertTrue(act.isEmpty());
    }

    @Test
    public void testTasksDueInDays_AtLimit() {
        planner = new Planner(); // reset
        planner.addCourse(new Course("CPIT250", "Web Programming", 3));

        LocalDate today = LocalDate.now();

        Task t = new Task("Lab Report", "CPIT250", today.plusDays(3), 2, 3); // exactly at limit
        planner.addTask(t);

        List<Task> act = planner.tasksDueInDays(3, today);

        assertEquals(1, act.size());
        assertEquals(t, act.get(0));
    }

    @Test
    public void testTasksDueInDays_BeforeLimit() {
        planner = new Planner(); // reset
        planner.addCourse(new Course("CPIT455", "Software Engineering", 3));

        LocalDate today = LocalDate.now();

        Task t = new Task("Project Proposal", "CPIT455", today.plusDays(2), 2, 2); // inside limit
        planner.addTask(t);

        List<Task> act = planner.tasksDueInDays(3, today);

        assertEquals(1, act.size());
        assertEquals(t, act.get(0));
    }

    @Test
    public void testTasksDueInDays_Mixed() {
        planner = new Planner(); // reset
        planner.addCourse(new Course("CPIT252", "OOP II", 3));

        LocalDate today = LocalDate.now();

        Task t1 = new Task("Homework 1", "CPIT252", today.plusDays(2), 2, 2);  // inside limit
        Task t2 = new Task("Term Project", "CPIT252", today.plusDays(10), 2, 1); // outside limit

        planner.addTask(t1);
        planner.addTask(t2);

        List<Task> act = planner.tasksDueInDays(5, today);

        assertEquals(1, act.size());
        assertEquals(t1, act.get(0));
    }

}
