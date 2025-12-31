

import java.time.LocalDate;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 *
 * @author Shrou
 */
public class AnalyticsComponentTest {
    
    public AnalyticsComponentTest() {
    }

    @BeforeClass
    public static void setUpClass() {

    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void resetTaskClassState() throws Exception {
        Field f = Task.class.getDeclaredField("NEXT_ID");
        f.setAccessible(true);
        f.set(null, 1);
    }

    @After
    public void tearDown() {
    }

    private final Analytics analytics = new Analytics();
    private final LocalDate TODAY = LocalDate.of(2025, 11, 10);

    @Test
    public void testRisk_CompletedTask_ReturnsZero() {
        Task t = new Task("Done", "Task1", LocalDate.of(2025, 11, 15), 10, 3);
        t.complete(); //isCompleted() = true
        double result = analytics.procrastinationRisk(t, TODAY);
        assertEquals(0.0, result, 1e-2);
    }

    @Test
    public void testRisk_LowPressure_LowPriority() {
        Task t = new Task("Essay", "Task2", TODAY.plusDays(20), 4, 5); // rem=4, days=20, prio=5
        double result = analytics.procrastinationRisk(t, TODAY);
        assertEquals(0.11, result, 1e-2);
    }

    @Test
    public void testRisk_HighPressure_HighPriority() {
        Task t = new Task("Project", "Task3", TODAY.plusDays(2), 16, 1); // rem=16, days=2, prio=1
        double result = analytics.procrastinationRisk(t, TODAY);
        assertEquals(0.99, result, 1e-2);
    }

    @Test
    public void testRisk_DueToday_MediumPriority() {
        Task t = new Task("Quiz", "Task4", TODAY, 6, 3); // rem = 6, daysLeft = 0 => divide by 1
        double result = analytics.procrastinationRisk(t, TODAY);
        assertEquals(0.81, result, 1e-2);
    }

    @Test
    public void testRisk_ZeroRemaining_NotCompleted() {
        Task t = new Task("Reading", "Task5", TODAY.plusDays(10), 0, 2); // rem = 0, completed = false
        double result = analytics.procrastinationRisk(t, TODAY);
        assertEquals(0.32, result, 1e-2); // 0.4 * priorityFactor(= 0.8) = 0.32
    }

    //------------------------------------------------------------------------
    @Test
    public void testFocus_CompletedTask_ReturnsOne() {
        Task t = new Task("Finished", "Task1", TODAY.plusDays(5), 10, 3);
        t.complete(); // isCompleted() = true

        double result = analytics.focusScore(t, TODAY);
        assertEquals(0.0, result, 1e-2);
    }

    @Test
    public void testFocus_UrgentHighPriority_NoProgress() {
        // Task due in 2 days, priority = 1, not started yet
        Task t = new Task("Senior project", "Task2", TODAY.plusDays(2), 8, 1);

        double result = analytics.focusScore(t, TODAY);
        assertEquals(1.0, result, 1e-2);
    }

    @Test
    public void testFocus_FarLowPriority_LowProgress() {
        // Task due in 20 days, priority = 5
        Task t = new Task("Elective report", "Task3", TODAY.plusDays(20), 10, 5);
        t.logHours(1); // completed 1 out of 10 hours (10% progress)

        double result = analytics.focusScore(t, TODAY);
        assertEquals(0.09, result, 1e-2);
    }

    @Test
    public void testFocus_FarButHighProgress() {
        // Task due in 25 days, priority = 4, almost finished (11 of 12 hours done)
        Task t = new Task("Long research", "Task4", TODAY.plusDays(25), 12, 4);
        t.logHours(11);

        double result = analytics.focusScore(t, TODAY);
        assertEquals(0.04, result, 1e-2);
    }

    @Test
    public void testFocus_Overdue_MediumPriority_MidProgress() {
        // Task was due yesterday, priority = 3, 50% completed
        Task t = new Task("Late homework", "Task5", TODAY.minusDays(1), 6, 3);
        t.logHours(3);

        double result = analytics.focusScore(t, TODAY);
        // change from 1.0 to 0  reflect the idea in Urgency Score (Do not focus on overdue tasks)
        assertEquals(1.0, result, 1e-2);

    }

    @Test
    public void testFocus_HighEstimatedButLowFocus() {

        Task t = new Task("Elective Report V2", "Task9", TODAY.plusDays(21), 12, 5);
        t.logHours(1); // 1 hour done, 11 remaining. Progress = 1/12.

        double result = analytics.focusScore(t, TODAY);
        assertEquals(0.08, result, 1e-2);
    }

    
}
