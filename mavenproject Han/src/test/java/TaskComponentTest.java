import java.time.LocalDate;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
/**
 *
 * @author Rania
 */
public class TaskComponentTest {
    private Planner planner;  
    private Task task1;
    private Task task2;
    private Task task3;
    private Task task4;
    private Task task5;
    private LocalDate today;
    // -------------------------------------------------------------------------
    @Before
    public void setUp() {
        today = LocalDate.now();

        planner = new Planner();

        Course course1 = new Course("CPIT260", "Operating Systems", 3);
        planner.addCourse(course1);
        
        task1 = new Task("review ", "CPIT260", today.plusDays(3), 5, 2);
        task2 = new Task("Quiz1", "CPIT260", today.minusDays(1), 2, 2); 
        task3 = new Task("Meeting", "CPIT260", today.plusDays(1), 2, 1); 
        task4 = new Task("Project", "CPIT260", today.minusDays(1), 3, 2); 
        task5 = new Task("Quiz2", "CPIT260", today.plusDays(1), 1, 5);  

        planner.addTask(task1);
        planner.addTask(task2);
        planner.addTask(task3);
        planner.addTask(task4);
        planner.addTask(task5);
    }

    // -----------------------------------Log Hours-----------------------------
    @Test
    public void testTaskNormal_Component() {

        assertFalse(task1.isCompleted());
        assertEquals(0, task1.getHoursDone());

        task1.logHours(2);
        assertEquals(2, task1.getHoursDone());
        assertFalse(task1.isCompleted());

        task1.logHours(3);
        assertEquals(5, task1.getHoursDone());
        assertTrue(task1.isCompleted());
    }

    @Test
    public void testLogHours_Unrealistic_Component() {
        int before = task1.getHoursDone();

        task1.logHours(12); // unrealistic input

        assertEquals(before, task1.getHoursDone());
        assertFalse(task1.isCompleted());
    }

    //------------------------Urgency Score ---------------------------
    @Test
    public void testUrgencyScore_Component() {

        task1.setPriority(1);

        double scoreBefore = task1.urgencyScore(today);
        assertTrue(scoreBefore < Double.POSITIVE_INFINITY);

        task1.logHours(5);

        double scoreAfter = task1.urgencyScore(today);
        assertEquals(Double.POSITIVE_INFINITY, scoreAfter, 0.0001);
    }

    //------------------------postponeDays---------------------------

    //------------------------remainingHours + complete() ---------------------------
    @Test
    public void testRemainingAndComplete_Component() {

        task1.logHours(2);
        assertEquals(3, task1.remainingHours());

        task1.complete();

        assertEquals(2, task1.getHoursDone());
        assertEquals(0, task1.remainingHours());
        assertTrue(task1.isCompleted());
    }

    //------------------------isOverdue-----------------------------------------
    //------------------------postponeDays--------------------------------------
    @Test
    public void testPostpone_Component() {

        LocalDate newDate = task1.postponeDays(2);
        assertEquals(today.plusDays(5), newDate);

        newDate = task1.postponeDays(-3);
        assertEquals(today.plusDays(2), newDate);
    } //------------------------isOverdue-----------------------------------------
    @Test
    public void testIsOverdue_AllCases() {

        // Case 1: not completed + overdue
        assertFalse(task2.isCompleted());
        assertTrue(task2.isOverdue(today));

        // Case 2: not completed + not overdue
        assertFalse(task3.isCompleted());
        assertFalse(task3.isOverdue(today));

        // Case 3: overdue but completed later
        task4.logHours(3);
        assertTrue(task4.isCompleted());
        assertFalse(task4.isOverdue(today)); // completed tasks never overdue

        // Case 4: not overdue but completed
        task5.logHours(1);
        assertTrue(task5.isCompleted());
        assertFalse(task5.isOverdue(today));
    }
}
