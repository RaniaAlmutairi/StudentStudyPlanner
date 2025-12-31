
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 *
 * @author rania
 */
public class PlannerTest {

    private Planner planner;

    public PlannerTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {

        planner = new Planner();

        // mock objects for Coureses
        Course Course1 = mock(Course.class);
        when(Course1.getId()).thenReturn("CPIT498");
        when(Course1.getName()).thenReturn("Graduation Project");
        when(Course1.getCredits()).thenReturn(3);

        Course Course2 = mock(Course.class);
        when(Course2.getId()).thenReturn("CPIT260");
        when(Course2.getName()).thenReturn("Operating Systems");
        when(Course2.getCredits()).thenReturn(3);

        Course Course3 = mock(Course.class);
        when(Course3.getId()).thenReturn("CPIT435");
        when(Course3.getName()).thenReturn("Need Asisment");
        when(Course3.getCredits()).thenReturn(3);

        Course Course4 = mock(Course.class);
        when(Course4.getId()).thenReturn("CPIT455");
        when(Course4.getName()).thenReturn("Software Engineering");
        when(Course4.getCredits()).thenReturn(3);

        planner.addCourse(Course1);
        planner.addCourse(Course2);
        planner.addCourse(Course3);
        planner.addCourse(Course4);
    }

    @After
    public void tearDown() {
    }

    //This method take the study hours you want study for Course,then distribute in N days 
    @Test
    public void testDistributeStudyHours_NoRemainder() {//try vaild input
        String course = "CPIT260";
        int studyHours = 9;
        int days = 3;
        int[] expected = {3, 3, 3};
        int[] actual = planner.distributeStudyHours(course, studyHours, days);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testDistributeStudyHours_WithRemainder() {
       
        String course = "";   // not necessary to be for a specific course
        int studyHours = 10;
        int days = 3;
        int[] expected = {4, 3, 3};
        int[] actual = planner.distributeStudyHours(course, studyHours, days);
        assertArrayEquals(expected, actual);
    }

    //the null acceptence because no need to sepicifiy Cours for study
    @Test
    public void testDistributeStudyHours_NullCourse() {
        String course = null;
        int studyHours = 6;
        int days = 3;
        int[] expected = {2, 2, 2};
        int[] actual = planner.distributeStudyHours(course, studyHours, days);
        assertArrayEquals(expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDistributeStudyHours_DivideByZeroDays() {
        String course = "CPIT260";
        int studyHours = 6;
        int days = 0;//can not divide by zero
        planner.distributeStudyHours(course, studyHours, days);
    }

    @Test
    public void testDistributeStudyHours_ZeroHours() {
        String course = "CPIT260";
        int studyHours = 0;//study hours can be zero
        int days = 2;
        int[] expected = {0, 0};
        int[] actual = planner.distributeStudyHours(course, studyHours, days);
        assertArrayEquals(expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDistributeStudyHours_UnknownCourse() {
        String course = "CPIT261";  // course not exit in list of course
        int studyHours = 9;
        int days = 3;
        planner.distributeStudyHours(course, studyHours, days);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDistributeStudyHours_NegativeHours() {
        String course = "CPIT260";
        int studyHours = -8;//hours must >= 0 
        int days = 2;
        planner.distributeStudyHours(course, studyHours, days);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDistributeStudyHours_NegativeDays() {
        String course = "CPIT260";
        int studyHours = 11;
        int days = -5; // the days should not be Negative number
        planner.distributeStudyHours(course, studyHours, days);
    }

    /*   The detectConflicts() method checks which days have unfinished tasks 
    whose total remaining hours exceed the allowed daily limit for the same day.
    It returns a list of all dates where this overload or scheduling conflict occurs
     */
    ////////////////////////////////////////////////////////////////////////
    @Test
    public void testDetectConflicts_NoTasks() {// there is no task in list of task
        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 5;

        List<LocalDate> expected = Collections.emptyList();
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);

    }

    @Test
    public void testDetectConflicts_AllTaskComplete() {// all task finished 

        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 6;

        Task t1 = mock(Task.class);

        when(t1.getCourseId()).thenReturn("CPIT435");
        when(t1.getTitle()).thenReturn("Lab");
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getEstimatedHours()).thenReturn(4);
        when(t1.remainingHours()).thenReturn(0);
        when(t1.isCompleted()).thenReturn(true);

        Task t2 = mock(Task.class);
        when(t2.getCourseId()).thenReturn("CPIT435");
        when(t2.getTitle()).thenReturn("Case Study");
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getEstimatedHours()).thenReturn(3);
        when(t2.remainingHours()).thenReturn(0);
        when(t2.isCompleted()).thenReturn(true);

        Task t3 = mock(Task.class);
        when(t3.getDueDate()).thenReturn(today.plusDays(1));
        when(t3.getCourseId()).thenReturn("CPIT260");
        when(t3.getTitle()).thenReturn("HW");
        when(t3.getEstimatedHours()).thenReturn(3);
        when(t3.remainingHours()).thenReturn(0);
        when(t3.isCompleted()).thenReturn(true);

        planner.addTask(t1);
        planner.addTask(t2);
        planner.addTask(t3);

        List<LocalDate> expected = Collections.emptyList();
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    @Test
    public void testDetectConflicts_AllPastTasks() {//All Taak due date before today

        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 8;

        Task t1 = mock(Task.class);
        when(t1.getDueDate()).thenReturn(today.minusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("HW1");
        when(t1.isCompleted()).thenReturn(true);

        Task t2 = mock(Task.class);
        when(t2.getDueDate()).thenReturn(today.minusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT435");
        when(t2.getTitle()).thenReturn("Project");
        when(t2.isCompleted()).thenReturn(true);

        Task t3 = mock(Task.class);
        when(t3.getDueDate()).thenReturn(today.minusDays(1));
        when(t3.getCourseId()).thenReturn("CPIT260");
        when(t3.getTitle()).thenReturn("Project");
        when(t3.isCompleted()).thenReturn(true);

        planner.addTask(t1);
        planner.addTask(t2);
        planner.addTask(t3);

        List<LocalDate> expected = Collections.emptyList();
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    @Test
    public void testDetectConflicts_SingleTaskBelowLimitHours() {

        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 10;

        Task t1 = mock(Task.class);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT435");
        when(t1.getTitle()).thenReturn("Project");
        when(t1.getEstimatedHours()).thenReturn(4);
        when(t1.remainingHours()).thenReturn(4);
        when(t1.isCompleted()).thenReturn(false);

        planner.addTask(t1);

        List<LocalDate> expected = Collections.emptyList();// becuse is under total hours 10, and the task need 4 hours
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    @Test
    public void testDetectConflicts_TwoTaskNoOverload() {

        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 6;

        Task t1 = mock(Task.class);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Quiz2");
        when(t1.getEstimatedHours()).thenReturn(4);
        when(t1.remainingHours()).thenReturn(2);
        when(t1.isCompleted()).thenReturn(false);

        Task t2 = mock(Task.class);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT260");
        when(t2.getTitle()).thenReturn("Lab");
        when(t2.getEstimatedHours()).thenReturn(3);
        when(t2.remainingHours()).thenReturn(3);
        when(t2.isCompleted()).thenReturn(false);

        planner.addTask(t1);
        planner.addTask(t2);

        List<LocalDate> expected = Collections.emptyList();
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    //two task ,one day has conflict because total it max than hours 
    @Test
    public void testDetectConflicts_OneConflictDay() {

        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 5;

        Task t1 = mock(Task.class);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT455");
        when(t1.getTitle()).thenReturn("Project");
        when(t1.getEstimatedHours()).thenReturn(6);
        when(t1.remainingHours()).thenReturn(6);
        when(t1.isCompleted()).thenReturn(false);

        Task t2 = mock(Task.class);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT455");
        when(t2.getTitle()).thenReturn("HW2");
        when(t2.getEstimatedHours()).thenReturn(3);
        when(t2.remainingHours()).thenReturn(3);
        when(t2.isCompleted()).thenReturn(false);

        planner.addTask(t1);
        planner.addTask(t2);

        List<LocalDate> expected = Arrays.asList(today.plusDays(1));
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    @Test
    public void testDetectConflicts_TwoConflictDays() {

        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 4;

        Task t1 = mock(Task.class);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT455");
        when(t1.getTitle()).thenReturn("Project");
        when(t1.getEstimatedHours()).thenReturn(5);
        when(t1.remainingHours()).thenReturn(5);
        when(t1.isCompleted()).thenReturn(false);

        Task t2 = mock(Task.class);
        when(t2.getDueDate()).thenReturn(today.plusDays(2));
        when(t2.getCourseId()).thenReturn("CPIT455");
        when(t2.getTitle()).thenReturn("HW2");
        when(t2.getEstimatedHours()).thenReturn(6);
        when(t2.remainingHours()).thenReturn(6);
        when(t2.isCompleted()).thenReturn(false);

        planner.addTask(t1);
        planner.addTask(t2);

        List<LocalDate> expected = Arrays.asList(today.plusDays(1), today.plusDays(2));
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    @Test
    public void testDetectConflicts_IncompletePastTask() {
        LocalDate today = LocalDate.now();
        int maxHoursPerDay = 5;

        Task t1 = mock(Task.class);
        when(t1.getDueDate()).thenReturn(today.minusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Lab");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.remainingHours()).thenReturn(1);
        when(t1.isCompleted()).thenReturn(false);

        planner.addTask(t1);

        List<LocalDate> expected = Collections.emptyList();
        List<LocalDate> actual = planner.detectConflicts(today, maxHoursPerDay);

        assertEquals(expected, actual);
    }

    @Test
    public void testDetectConflicts_DayInDatesButNoTasksMatchingIt() {

        LocalDate today = LocalDate.now();
        int maxHours = 5;

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Project");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.remainingHours()).thenReturn(0);

        planner.addTask(t1);

        Task t2 = mock(Task.class);
        when(t2.isCompleted()).thenReturn(true);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT260");
        when(t2.getTitle()).thenReturn("Lab");
        when(t2.getEstimatedHours()).thenReturn(3);
        when(t2.remainingHours()).thenReturn(3);

        planner.addTask(t2);

        List<LocalDate> expected = Collections.emptyList();
        List<LocalDate> actual = planner.detectConflicts(today, maxHours);

        assertEquals(expected, actual);
    }
//
////    ///////////////////////////////////////////////////////////////////
//    
//  /**
//     * Test of suggestDailyPlan method, of class Planner.
//     */
// the method put paln to do task for day base on Urgency
    @Test
    public void testSuggestDailyPlan_NoTasks() {// no task to do

        LocalDate today = LocalDate.now();
        int maxHours = 5;

        List<int[]> expected = Collections.emptyList();
        List<int[]> actual = planner.suggestDailyPlan(today, maxHours);

        assertEquals(expected, actual);
    }

    @Test
    public void testSuggestDailyPlan_MaxHoursZero() {

        LocalDate today = LocalDate.now();
        int maxHours = 0;

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Project");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.remainingHours()).thenReturn(3);

        planner.addTask(t1);

        List<int[]> expected = Collections.emptyList();
        List<int[]> actual = planner.suggestDailyPlan(today, maxHours);

        assertEquals(expected, actual);
    }

    @Test
    public void testSuggestDailyPlan_ThreeTasksWithMaxHours8() {

        LocalDate today = LocalDate.now();
        int maxHours = 8;

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Lab");
        when(t1.getEstimatedHours()).thenReturn(2);
        when(t1.remainingHours()).thenReturn(2);
        when(t1.getId()).thenReturn(1);

        Task t2 = mock(Task.class);
        when(t2.isCompleted()).thenReturn(false);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT455");
        when(t2.getTitle()).thenReturn("Project");
        when(t2.getEstimatedHours()).thenReturn(2);
        when(t2.remainingHours()).thenReturn(2);
        when(t2.getId()).thenReturn(2);

        Task t3 = mock(Task.class);
        when(t3.isCompleted()).thenReturn(false);
        when(t3.getDueDate()).thenReturn(today.plusDays(1));
        when(t3.getCourseId()).thenReturn("CPIT435");
        when(t3.getTitle()).thenReturn("Case Study");
        when(t3.getEstimatedHours()).thenReturn(2);
        when(t3.remainingHours()).thenReturn(2);
        when(t3.getId()).thenReturn(3);

        planner.addTask(t1);
        planner.addTask(t2);
        planner.addTask(t3);

        List<Task> pool = planner.sortTasksByUrgency(today);
        System.out.println("POOL SIZE = " + pool.size());

        List<int[]> expected = Arrays.asList(
                new int[]{1, 2},
                new int[]{2, 2},
                new int[]{3, 2}
        );

        List<int[]> actualResult = planner.suggestDailyPlan(today, maxHours);

        assertEquals(expected.size(), actualResult.size());
        assertArrayEquals(expected.get(0), actualResult.get(0));
        assertArrayEquals(expected.get(1), actualResult.get(1));
        assertArrayEquals(expected.get(2), actualResult.get(2));
    }

    @Test
    public void testSuggestDailyPlan_ThreeTasksWithMaxHours6() {

        LocalDate today = LocalDate.now();
        int maxHours = 6;

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getTitle()).thenReturn("Quiz2");
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.remainingHours()).thenReturn(3);
        when(t1.getId()).thenReturn(1);
        when(t1.getPriority()).thenReturn(1);

        Task t2 = mock(Task.class);
        when(t2.isCompleted()).thenReturn(false);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT260");
        when(t2.getTitle()).thenReturn("Project");
        when(t2.getEstimatedHours()).thenReturn(2);
        when(t2.remainingHours()).thenReturn(2);
        when(t2.getId()).thenReturn(2);
        when(t2.getPriority()).thenReturn(2);

        Task t3 = mock(Task.class);
        when(t3.isCompleted()).thenReturn(false);
        when(t3.getDueDate()).thenReturn(today.plusDays(1));
        when(t3.getCourseId()).thenReturn("CPIT260");
        when(t3.getTitle()).thenReturn("HW2");
        when(t3.getEstimatedHours()).thenReturn(2);
        when(t3.remainingHours()).thenReturn(2);
        when(t3.getId()).thenReturn(3);
        when(t3.getPriority()).thenReturn(3);

        planner.addTask(t1);
        planner.addTask(t2);
        planner.addTask(t3);

        List<Task> pool = planner.sortTasksByUrgency(today);

        List<int[]> expResult = Arrays.asList(
                new int[]{t1.getId(), 2},
                new int[]{t2.getId(), 2},
                new int[]{t3.getId(), 2}
        );

        List<int[]> actualResult = planner.suggestDailyPlan(today, maxHours);

        assertEquals(expResult.size(), actualResult.size());
        assertArrayEquals(expResult.get(0), actualResult.get(0));
        assertArrayEquals(expResult.get(1), actualResult.get(1));
        assertArrayEquals(expResult.get(2), actualResult.get(2));
    }

    @Test
    public void testSuggestDailyPlan_remainingHoursZeroForTask() {

        LocalDate today = LocalDate.now();
        int maxHours = 6;

        Task t1 = mock(Task.class);

        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.remainingHours()).thenReturn(0);
        when(t1.getId()).thenReturn(1);
        when(t1.getTitle()).thenReturn("Lab");
        when(t1.getPriority()).thenReturn(3);

        when(t1.isCompleted()).thenReturn(true);
        planner.addTask(t1);

        List<int[]> expected = Collections.emptyList();
        List<int[]> actual = planner.suggestDailyPlan(today, maxHours);

        assertEquals(expected, actual);
    }

    @Test
    public void testSuggestDailyPlan_CompletedTask() {

        LocalDate today = LocalDate.now();
        int maxHours = 6;

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(true);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.getId()).thenReturn(1);
        when(t1.getTitle()).thenReturn("HW1");
        when(t1.getPriority()).thenReturn(3);

        Task t2 = mock(Task.class);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT260");
        when(t2.getEstimatedHours()).thenReturn(2);
        when(t2.remainingHours()).thenReturn(2);
        when(t2.getId()).thenReturn(2);
        when(t2.getTitle()).thenReturn("Quiz");
        when(t2.getPriority()).thenReturn(3);

        when(t2.isCompleted()).thenReturn(false);

        planner.addTask(t1);
        planner.addTask(t2);

        // expected
        List<int[]> expected = Arrays.asList(
                new int[]{t2.getId(), 2}
        );

        // actual
        List<int[]> actual = planner.suggestDailyPlan(today, maxHours);

        assertEquals(expected.size(), actual.size());
        assertArrayEquals(expected.get(0), actual.get(0));
    }

    @Test
    public void testSuggestDailyPlan_MaxHoursOne() {
        LocalDate today = LocalDate.now();
        int maxHours = 1;

        Task t1 = mock(Task.class);

        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Quiz");
        when(t1.getEstimatedHours()).thenReturn(5);
        when(t1.remainingHours()).thenReturn(5);
        when(t1.getId()).thenReturn(1);
        when(t1.getPriority()).thenReturn(1);

        planner.addTask(t1);

        List<int[]> actualResult = planner.suggestDailyPlan(today, maxHours);

        List<int[]> expected = Arrays.asList(
                new int[]{t1.getId(), 1}
        );
        assertEquals(expected.size(), actualResult.size());
        assertArrayEquals(expected.get(0), actualResult.get(0));

    }

    @Test
    public void testSuggestDailyPlan_MaxHoursTwo()
 {

        LocalDate today = LocalDate.now();
        int maxHours = 2;

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getEstimatedHours()).thenReturn(5);
        when(t1.remainingHours()).thenReturn(5);
        when(t1.getId()).thenReturn(1);
        when(t1.getPriority()).thenReturn(1);

        planner.addTask(t1);

        List<int[]> result = planner.suggestDailyPlan(today, maxHours);

        List<int[]> expected = Arrays.asList(
                new int[]{1, 1} 
        );

        assertEquals(expected.size(), result.size());
        assertArrayEquals(expected.get(0), result.get(0));
    }

    @Test
    public void testSuggestDailyPlan_TaskWithZeroNeed() {

        LocalDate today = LocalDate.now();
        int maxHours = 5;

        
        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);      
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getEstimatedHours()).thenReturn(3);
        when(t1.remainingHours()).thenReturn(0);      
        when(t1.getId()).thenReturn(1);
        when(t1.getPriority()).thenReturn(1);

       
        Task t2 = mock(Task.class);
        when(t2.isCompleted()).thenReturn(false);
        when(t2.getDueDate()).thenReturn(today.plusDays(1));
        when(t2.getCourseId()).thenReturn("CPIT260");
        when(t2.getEstimatedHours()).thenReturn(4);
        when(t2.remainingHours()).thenReturn(4);       
        when(t2.getId()).thenReturn(2);
        when(t2.getPriority()).thenReturn(2);

        planner.addTask(t1);
        planner.addTask(t2);

        List<int[]> actual = planner.suggestDailyPlan(today, maxHours);

        // maxHours = 5 → maxHours/3 = 1
        // t1 skipped (need=0)
        // t2 gets 1 hour
        List<int[]> expected = Arrays.asList(
                new int[]{2, 1}
        );

        assertEquals(expected.size(), actual.size());
        assertArrayEquals(expected.get(0), actual.get(0));
    }
    /////////////////////////////////////////////////////////////////////

//    /**
//     * Test of tasksDueInDays method, of class Planner. RANIA
//     *
//     * This method returns all active tasks that are due within the specified
//     * number of days from today, sorted by the soonest due date.
//     */
    @Test
    public void testTasksDueInDays_NoTasks() {

        LocalDate today = LocalDate.now();

        // it suppused to return empty list
        List<Task> exp = Collections.emptyList();

        //Find the tasks whose deadlines will be within 5 days
        List<Task> act = planner.tasksDueInDays(5, today);

        assertEquals(exp, act);
    }

    @Test
    public void testTasksDueInDays_AllCompleted() {

        LocalDate today = LocalDate.now();

        Task t = mock(Task.class);

        when(t.getTitle()).thenReturn("Task1");
        when(t.getCourseId()).thenReturn("CPIT260");
        when(t.getDueDate()).thenReturn(today.plusDays(1));
        when(t.getEstimatedHours()).thenReturn(2);
        when(t.getPriority()).thenReturn(3);
        when(t.isCompleted()).thenReturn(true);

        planner.addTask(t);

        List<Task> exp = Collections.emptyList();
        List<Task> act = planner.tasksDueInDays(5, today);

        assertEquals(exp, act);

    }

    @Test
    public void testTasksDueInDays_AfterLimit() {

        LocalDate today = LocalDate.now();

        Task t = mock(Task.class);
        when(t.getTitle()).thenReturn("Task1");
        when(t.getCourseId()).thenReturn("CPIT435");
        when(t.getDueDate()).thenReturn(today.plusDays(10));
        when(t.getEstimatedHours()).thenReturn(2);
        when(t.getPriority()).thenReturn(3);

        planner.addTask(t);

        List<Task> exp = Collections.emptyList();
        List<Task> act = planner.tasksDueInDays(3, today);

        assertEquals(exp, act);
    }

    @Test
    public void testTasksDueInDays_AtLimit() {

        LocalDate today = LocalDate.now();

        Task t = mock(Task.class);

        when(t.getTitle()).thenReturn("Task1");
        when(t.getCourseId()).thenReturn("");   // allowed
        when(t.getDueDate()).thenReturn(today.plusDays(3));
        when(t.getEstimatedHours()).thenReturn(2);
        when(t.getPriority()).thenReturn(3);

        planner.addTask(t);

        List<Task> act = planner.tasksDueInDays(3, today);

        assertEquals(1, act.size());
        assertEquals(t, act.get(0));
    }

    @Test
    public void testTasksDueInDays_BeforeLimit() {

        LocalDate today = LocalDate.now();

        Task t = mock(Task.class);

        when(t.getTitle()).thenReturn("Task4");
        when(t.getCourseId()).thenReturn("");
        when(t.getDueDate()).thenReturn(today.plusDays(2));
        when(t.getEstimatedHours()).thenReturn(2);
        when(t.getPriority()).thenReturn(3);

        planner.addTask(t);

        List<Task> act = planner.tasksDueInDays(3, today);

        assertEquals(1, act.size());
        assertEquals(t, act.get(0));
    }

    @Test
    public void testTasksDueInDays_Mixed() {

        LocalDate today = LocalDate.now();

        //inside limite
        Task t1 = mock(Task.class);
        when(t1.getTitle()).thenReturn("T1");
        when(t1.getCourseId()).thenReturn("");
        when(t1.getDueDate()).thenReturn(today.plusDays(2));
        when(t1.getPriority()).thenReturn(3);

        //outside limit
        Task t2 = mock(Task.class);
        when(t1.getTitle()).thenReturn("T2");
        when(t2.getCourseId()).thenReturn("");
        when(t2.getDueDate()).thenReturn(today.plusDays(10));
        when(t1.getPriority()).thenReturn(3);

        planner.addTask(t1);
        planner.addTask(t2);

        List<Task> act = planner.tasksDueInDays(5, today);

        assertEquals(1, act.size());
        assertEquals(t1, act.get(0));
    }
//
    //////////////////////////////////////////////////////////////////////
    // this method remove task by id
    @Test
    public void testRemoveTaskById_TaskNotExist() {
        Planner planner = new Planner();

        boolean result = planner.removeTaskById(10);

        assertFalse(result);
    }

    @Test
    public void testRemoveTaskById_TaskExist() {

        LocalDate today = LocalDate.now();

        Task t1 = mock(Task.class);
        when(t1.isCompleted()).thenReturn(false);
        when(t1.getDueDate()).thenReturn(today.plusDays(1));
        when(t1.getCourseId()).thenReturn("CPIT260");
        when(t1.getTitle()).thenReturn("Quiz");
        when(t1.getEstimatedHours()).thenReturn(5);
        when(t1.getId()).thenReturn(1);
        when(t1.getPriority()).thenReturn(1);

        planner.addTask(t1);

        boolean result = planner.removeTaskById(1);

        assertTrue(result);
    }

//    /////////////////////////////////////////////////////////////////////////

}
