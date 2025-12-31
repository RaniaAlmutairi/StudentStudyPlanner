import java.time.LocalDate;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
/**
 *
 * @author Rania
 */
public class TaskTest {

    public TaskTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
    }

    @After
    public void tearDown() {
    }

    //-------------------------------Already Coverd-----------------------------
    //-------------------------------Log Hours Method---------------------------
    //note this test case not make sense. in my opinion merge it with negitve one.
//    @Test
//    public void testLogHours_ZeroInput() {
//        System.out.println("zero input");
//
//        // create task object
//        Task instance = new Task("Quiz", "CPIT-260", LocalDate.now().plusDays(5), 9, 2);
//
//        // the Actual and Expected result.
//        int result = instance.logHours(0);
//        int expResult = instance.getHoursDone();
//
//        assertEquals(expResult, result);
//        //it should not complate it because it is invalid input.
//        assertFalse(instance.isCompleted());
//    }
    //--------------------------------------------------------------------------
    @Test
    public void testLogHours_NegativeInput() {
        System.out.println("negative input");

        // Create Task
        Task instance = new Task("Presntaion", "CPIT-498", LocalDate.now().plusDays(5), 4, 2);

        int result = instance.logHours(-5);
        int expResult = instance.getHoursDone(); // expected: no change (0)

        assertEquals("Negative input should not change hours done", expResult, result);
    }
    //--------------------------------------------------------------------------

    //---------------------------------Bug--------------------------------------
    @Test
    public void testLogHours_UnrealisticLargeInput() {
        //try to log large number of hours.
        System.out.println("unrealistic large input");

        Task instance = new Task("Quiz", "CPIT-456", LocalDate.now(), 1, 2);
        int expResult = instance.getHoursDone(); // expected = 0
        int result = instance.logHours(11); // unrealistic input 
        assertEquals(expResult, result);

        //it should not be complate because it is invalid input.
        assertFalse(instance.isCompleted());
    }
    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testLogHours_AlreadyCompleted() { // not sure 
        System.out.println("already completed task");

        Task instance = new Task("Assignment4", "ASTR", LocalDate.now().plusDays(3), 5, 1);

        instance.logHours(5);
        assertEquals(instance.getHoursDone(), 5);
        assertTrue(instance.isCompleted());

        // the user can't log hours to task that already complated.
        int expResult = instance.getHoursDone(); // expected before logging more
        int result = instance.logHours(2);       // try to add more hours

        assertEquals(expResult, result);
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testLogHours_notComplated() {
        System.out.println("task not complated");

        Task instance = new Task("Assignment1", "CPIT-455", LocalDate.now().plusDays(3), 4, 2);

        int result = instance.logHours(2);
        int expResult = 2; // expected after logging 4 hours

        assertEquals(expResult, result);
        // i just finished 2 hours from the task but i did not complate it yet.
        assertFalse(instance.isCompleted());
    }
    //-------------------------------Already Coverd-----------------------------

    @Test
    public void testLogHours_ReachEstimated() {
        //Reach Estimated Should Mark Completed
        System.out.println("reach estimated hours");

        Task instance = new Task("Meeting", "CPIT-498", LocalDate.now().plusDays(3), 2, 1);

        int result = instance.logHours(2);

        assertEquals(2, result);
        assertTrue(instance.isCompleted());
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testLogHours_TaskDueToday() {
        //Task Due Today Should Be Allowed to log hours
        System.out.println("task due today");

        Task instance = new Task("Report", "CPIT-498", LocalDate.now(), 6, 2);
        int result = instance.logHours(6);
        int expResult = 6;

        assertEquals(expResult, result);
        assertTrue(instance.isCompleted());
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testLogHours_FinishEarlier() {
        // the user estimate to finish the task in 5 hours but it only take 2 hours
        System.out.println("finish earlier than estimate");

        Task task = new Task("meeting project", "CPIT-498", LocalDate.now().plusDays(3), 5, 1);

        //log fewer hours than estimate
        int result = task.logHours(2);

        // complete (the user can do that by call MarkComplate Method in menu
        task.complete();

        // Expected values
        int expectedHoursDone = 2;
        boolean expectedCompleted = true;

        // Assert
        assertEquals(expectedHoursDone, result);
        assertEquals(expectedHoursDone, task.getHoursDone());// make sure that hours done changed (Accepted)
        assertEquals(expectedCompleted, task.isCompleted());// make sure the task mark as complate
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testLogHours_FinishLater() {
        // the user estimate to finish the task in 5 hours but it takes more than 5 hours.
        System.out.println("finish later than estimate (exceed allowed)");

        Task instance = new Task("Project", "CPIT-260", LocalDate.now().plusDays(3), 5, 1);

        int result = instance.logHours(8);

        assertEquals(8, result);
        assertEquals(8, instance.getHoursDone());
        // Task should be marked completed after user logs more than estimated hours.
        assertTrue(instance.isCompleted());
    }

    //-------------------------------END of Log Hours Method---------------------------
    //-----------------------------------urgencyScore---------------------------
    @Test
    public void testUrgencyScore_CompletedTask() {
        System.out.println("completed task should have POSITIVE_INFINITY (not urgent)");

        // today date
        LocalDate today = LocalDate.now();
        //create a task
        Task task = new Task("use case", "CPIT-498", today.plusDays(3), 5, 2);

        //log all estimated hours (task complate)
        task.logHours(5);
        //the score of the task
        double actualResult = task.urgencyScore(today);

        // Expected value (becuse it is complated)
        double expectedResult = Double.POSITIVE_INFINITY;

        //use a delta for double comparison
        assertEquals(expectedResult, actualResult, 0.00001);
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testUrgencyScore_NormalTask() {
        System.out.println("normal task");

        LocalDate today = LocalDate.now();
        Task instance = new Task("ER diagram", "CPIT-498", today.plusDays(3), 2, 2);

        double result = instance.urgencyScore(today);
        /*
            daysLeft = Duration.between(today, today + 3).toDays() = 3
            urgencyScore = (daysLeft + 1) * priority
             = (3 + 1) * 2
             = 4 * 2
             = 8
         */
        double expResult = 8.0;
        assertEquals(expResult, result, 0.001);

    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testUrgencyScore_TaskDueToday() {
        System.out.println("task due today");

        LocalDate today = LocalDate.now();
        Task instance = new Task("Class Diagram", "CPIT-498", today, 5, 3);

        double result = instance.urgencyScore(today);
        double expResult = 3.0;

        assertEquals(expResult, result, 0.001);
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testUrgencyScore_HighLowPriority() {
        System.out.println("high and Low comparison");

        LocalDate today = LocalDate.now();
        Task high = new Task("HighPriority", "CPCS498", today.plusDays(2), 5, 1);
        Task low = new Task("LowPriority", "CPCS498", today.plusDays(2), 5, 5);
        /*
           urgencyScore = (daysLeft + 1) * priority
         */
        double result_high = high.urgencyScore(today); //3
        double result_low = low.urgencyScore(today);//15

        // smaller most urgent 
        double expResultHigh = 3.0;
        double expResultLow = 15.0;

        assertEquals(expResultHigh, result_high, 0.001);
        assertEquals(expResultLow, result_low, 0.001);
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testUrgencyScore_FarDueDate() {
        System.out.println("far due date comparison");

        LocalDate today = LocalDate.now();
        Task soon = new Task("Soon", "CPCS498", today.plusDays(2), 5, 2);
        Task far = new Task("Far", "CPCS498", today.plusDays(10), 5, 2);

        /*
           urgencyScore = (daysLeft + 1) * priority
         */
        double result_soon = soon.urgencyScore(today); //6
        double result_far = far.urgencyScore(today);//22

        // smaller most urgent 
        double expResultSoon = 6.0;
        double expResultFar = 22.0;

        assertEquals(expResultSoon, result_soon, 0.001);
        assertEquals(expResultFar, result_far, 0.001);
    }

    //-------------------------------Already Coverd-----------------------------
    @Test
    public void testUrgencyScore_OverdueTaskWithDifferentPriorities() {
        System.out.println("Overdue tasks with different priorities");

        LocalDate today = LocalDate.now();
        Task lowPriority = new Task("OverdueLow", "CPCS498", today.minusDays(3), 5, 5);
        Task highPriority = new Task("OverdueHigh", "CPCS498", today.minusDays(3), 5, 1);

        double actualLow = lowPriority.urgencyScore(today);
        double actualHigh = highPriority.urgencyScore(today);
        /*
           urgencyScore = (daysLeft + 1) * priority 
         */
        double expectedLow = 5;
        double expectedHigh = 1;

        assertEquals(expectedLow, actualLow, 0.00001);
        assertEquals(expectedHigh, actualHigh, 0.00001);
    }

    //-----------------------------------END of urgencyScore---------------------------
    //-----------------------------------Remining Hours---------------------------
    @Test
    public void testRemainingHours_WhenTaskCompleted() {
        Task t = new Task("Test", "", LocalDate.now().plusDays(1), 5, 3);

        // log all hours makes task completed automatically
        t.logHours(5);

        assertEquals(0, t.remainingHours());
    }

    // this is bug method RemainingHours
    @Test
    public void testRemainingHours_NotCompleted() {
        Task t = new Task("Test", "", LocalDate.now().plusDays(1), 10, 3);

        t.logHours(4);   // not completed yet
        t.complete(); //user make it complate
        assertEquals(0, t.remainingHours());
    }
    //////////////////////////////////////////////////////////////////////////////////
    @Test
public void testIsOverdue_WhenNotCompletedAndPastDue() {
    LocalDate today = LocalDate.now();
    Task t = new Task("Assignment", "CPIT-455", today.minusDays(2), 5, 2);

    // task is not completed and due date already passed
    assertTrue(t.isOverdue(today));
}

 @Test
public void testPostponeDays() {
    LocalDate today = LocalDate.now();
    Task t = new Task("Quiz", "CPIT-260", today, 3, 1);

    LocalDate newDate = t.postponeDays(3);

    assertEquals(today.plusDays(3), newDate);
    assertEquals(today.plusDays(3), t.getDueDate());
}
}
