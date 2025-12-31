
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 *
 * @author rania
 */
public class GradeBookTest {

    public GradeBookTest() {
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
    // -------------------------------------------------------------------------
    // recordGrade(): 
    // "This method saves a grade for a course only if the courseId is not empty,
    //  the score is between 0–100, and the weight is between 0 and 1."
    // -------------------------------------------------------------------------
    // Helper instance
    GradeBook gb = new GradeBook();

    @Test
    public void testRecordGrade_NormalBehavior() {
        // Valid input should add one grade record successfully
        System.out.println("normal grade record");

        // Enter Course id correct and Grade 85 and weight 0.3
        gb.recordGrade("CPCS498", 85.0, 0.3);

        // Record list size should be 1 after one valid entry.
        assertEquals(1, gb.getRecordCount());
    }

    @Test
    public void testRecordGrade_ScoreBoundary() {
        System.out.println("0 and 100 score should accepted");

        gb.recordGrade("CPCS498", 0.0, 0.2);     // Score 0 is valid
        gb.recordGrade("CPIT260", 100.0, 0.8);  // Score 100 is valid

        //Record list size should be 2 after two valid boundary entries.
        assertEquals(2, gb.getRecordCount());
    }

    @Test
    public void testRecordGrade_WeightBoundary() {
        System.out.println("weight (1.0) accepted");

        gb.recordGrade("CPCS498", 90.0, 1.0); // Weight 1.0 is valid 

        //Record list size should be 1 after valid weight 1.0 entry.
        assertEquals(1, gb.getRecordCount());
    }

    @Test
    public void testRecordGrade_MultipleRecordsAllowed() {
        // Adding multiple valid grade entries for the same course should be allowed
        System.out.println("multiple grade entries allowed");

        //add multible grades
        gb.recordGrade("CPIT260", 80, 0.2);
        gb.recordGrade("CPIT455", 90, 0.3);
        gb.recordGrade("CPIT456", 75, 0.1);

        //Record list size should be 3 after three successful entries.
        assertEquals(3, gb.getRecordCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_MissingCourseId() {
        // Empty courseId should throw IllegalArgumentException
        System.out.println("missing courseId");

        //Expected to throw
        gb.recordGrade("", 90, 0.2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_NullCourseId() {
        // Null courseId should throw IllegalArgumentException
        System.out.println("null courseId not accepted");

        //Expected to throw
        gb.recordGrade(null, 90, 0.2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_ScoreTooLow() {
        // Score less than 0 should be rejected
        System.out.println("score below 0 not accepted");

        //Expected to throw
        gb.recordGrade("CPCS498", -50, 0.3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_ScoreTooHigh() {
        // Score gretear than 100 should be rejected
        System.out.println("score above 100 not accepted");

        // Act (Expected to throw)
        gb.recordGrade("CPCS498", 100.01, 0.3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_WeightZero() {
        // Weight == 0 is invalid (must be > 0)
        System.out.println("weight = 0 not accepted");

        // Act (Expected to throw)
        gb.recordGrade("CPCS498", 90, 0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_WeightNegative() {
        // Negative weight should throw
        System.out.println("weight less than 0 not accepted");

        // Act (Expected to throw)
        gb.recordGrade("CPCS498", 90, -0.1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRecordGrade_WeightAboveOne() {
        // Weight greater than 1 must be rejected
        System.out.println("weight grater than 1 not accepted");

        //Expected to throw
        gb.recordGrade("CPCS498", 90, 1.01);
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // by hanin
    // ============================================================
    // courseAverage() TESTS
    // (This method calculates the weighted average grade for a course.
    // It returns 0 if no grades exist, and throws an exception for invalid IDs.)
    // ============================================================
    @Test
    public void testCourseAverage_NormalTwoComponents() {

        // I’m testing the normal situation where the course has
        // two valid grade components with proper weights.
        GradeBook gb = new GradeBook();   // Creating a fresh GradeBook object

        gb.recordGrade("CPIT455", 90, 0.5); // First component worth 50%
        gb.recordGrade("CPIT455", 80, 0.5); // Second component worth 50%

        double result = gb.courseAverage("CPIT455"); // Calling the method I want to test

        // The expected weighted average = (90 * 0.5) + (80 * 0.5) = 85
        assertEquals(85.0, result, 0.001);
    }

    @Test
    public void testCourseAverage_PartialWeights() {

        // I want to confirm the method still works even when the weights
        // don't sum to 1 (as long as nothing is invalid).
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIS101", 90, 0.3); // 30% weight
        gb.recordGrade("CPIS101", 70, 0.3); // 30% weight

        double result = gb.courseAverage("CPIS101");

        // Expected average = (90 + 70) / 2 = 80
        assertEquals(80.0, result, 0.001);
    }

    @Test
    public void testCourseAverage_NoRecords() {

        // I'm checking what happens when the course has NO grades at all.
        // The method should return 0 instead of crashing.
        GradeBook gb = new GradeBook();

        double result = gb.courseAverage("STAT111");

        assertEquals(0.0, result, 0.001); // No data → average is 0
    }

    @Test
    public void testCourseAverage_CaseInsensitive() {

        // Here I'm making sure the course ID is treated case-insensitively.
        // "CPIT101" and "cpit101" should be treated the same.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT101", 90, 0.5);
        gb.recordGrade("CPIT101", 80, 0.5);

        double result = gb.courseAverage("cpit101");

        assertEquals(85.0, result, 0.001);
    }

    @Test
    public void testCourseAverage_IgnoreOtherCourses() {

        // The goal here is to check that the method ONLY uses grades
        // belonging to the requested course and ignores all others.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPCS202", 100, 0.5); // For the target course
        gb.recordGrade("CPCS202", 80, 0.5);  // Also for target course
        gb.recordGrade("MATH110", 50, 0.5);  // Should be ignored completely

        double result = gb.courseAverage("CPCS202");

        assertEquals(90.0, result, 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCourseAverage_NullCourseId() {

        // If someone passes null as a course ID, the method should reject it.
        GradeBook gb = new GradeBook();

        gb.courseAverage(null); // Should trigger exception
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCourseAverage_EmptyCourseId() {

        // Same logic as the previous test, but with an empty string.
        GradeBook gb = new GradeBook();

        gb.courseAverage(""); // Expected to throw exception
    }

    @Test
    public void testCourseAverage_BoundaryScores() {

        // I'm testing extreme boundary values here:
        // - Lowest possible grade (0)
        // - Highest possible grade (100)
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT404", 0, 0.5);   // Minimum grade
        gb.recordGrade("CPIT404", 100, 0.5); // Maximum grade

        double result = gb.courseAverage("CPIT404");

        // (0 + 100) / 2 = 50
        assertEquals(50.0, result, 0.001);
    }

    // ============================================================
    // neededScoreToReach() TESTS
    // (This method calculates how much I need to score on the
    // remaining component to reach a certain target average.
    // If the goal is impossible, invalid, or weights are incorrect,
    // it returns NaN.)
    // ============================================================
    @Test
    public void testNeededScore_NormalCase() {

        // Testing a normal realistic scenario:
        // I already have two components, and I want to know how much
        // I need on the last component to reach a target average.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT455", 80, 0.4); // 40% weight already earned
        gb.recordGrade("CPIT455", 85, 0.3); // another 30% already earned

        double result = gb.neededScoreToReach("CPIT455", 85, 0.3);
        // remaining weight = 0.3

        // The expected result should be a valid number 
        assertEquals(91.66, result, 0.1);
    }

    @Test
    public void testNeededScore_ImpossibleGoal() {

        // I’m checking what happens when the goal is mathematically impossible.
        // Here the target is so high that even scoring 100 won't reach it.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT455", 60, 0.7);
        gb.recordGrade("CPIT455", 50, 0.2);

        double result = gb.neededScoreToReach("CPIT455", 95, 0.1);

        // The method should return NaN for impossible goals.
        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testNeededScore_RemainingWeightZero() {

        // If the course already has 100% weight recorded (1.0),
        // then there is no remaining weight to reach a target.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT251", 80, 1.0); // full weight already used

        double result = gb.neededScoreToReach("CPIT251", 90, 0.0);

        assertTrue(Double.isNaN(result)); // cannot calculate
    }

    @Test
    public void testNeededScore_RemainingWeightOverOne() {

        // If the remaining weight is more than 1, then the inputs are invalid.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT305", 70, 0.5);

        double result = gb.neededScoreToReach("CPIT305", 90, 1.2);

        assertTrue(Double.isNaN(result)); // invalid weight
    }

    @Test
    public void testNeededScore_TotalWeightOverOne() {

        // If total recorded weights exceed 1.0,
        // then the course data is logically incorrect.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT405", 80, 0.7);
        gb.recordGrade("CPIT405", 90, 0.4); // total weight = 1.1 → invalid

        double result = gb.neededScoreToReach("CPIT405", 85, 0.0);

        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testNeededScore_InvalidNegativeInputs() {

        // Negative weights should immediately return NaN.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT333", 85, 0.4);

        double result = gb.neededScoreToReach("CPIT333", 90, -0.2);

        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testNeededScore_BoundaryNeedExactly100() {

        // I'm testing the case where the exact required score = 100.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT100", 93.75, 0.8);

        double result = gb.neededScoreToReach("CPIT100", 95, 0.2);

        assertEquals(100.0, result, 0.001);
    }

    @Test
    public void testNeededScore_NeedLessThanZero() {

        // If the current grades already exceed the target,
        // then the needed score should be 0 (no need to score anything).
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT305", 100, 0.8);

        double result = gb.neededScoreToReach("CPIT305", 70, 0.2);

        assertEquals(0.0, result, 0.001);
    }

    @Test
    public void testNeededScore_NeedGreaterThan100() {

        // If the calculated needed score is more than 100,
        // then the target is unreachable → return NaN.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT252", 10, 0.9);

        double result = gb.neededScoreToReach("CPIT252", 95, 0.1);

        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testNeededScore_TotalWeightEqualOne() {

        // When total weight = 1.0 but I still provided "remaining weight",
        // then the input is inconsistent.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT440", 80, 0.7);
        gb.recordGrade("CPIT440", 90, 0.2);

        double result = gb.neededScoreToReach("CPIT440", 85, 0.1);

        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testNeededScore_TotalWeightEqualOne_Valid() {

        // Same case but target is reachable with existing grades.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT440", 80, 0.7);
        gb.recordGrade("CPIT440", 90, 0.2);

        double result = gb.neededScoreToReach("CPIT440", 80, 0.1);

        assertEquals(60.0, result, 0.001);//mmmm
    }

    @Test
    public void testNeededScore_NegativeNeed() {

        // If the calculation results in negative score,
        // then the correct output is 0 (minimum possible score).
        GradeBook gb = new GradeBook();

        gb.recordGrade("CS500", 100, 0.9);

        double result = gb.neededScoreToReach("CS500", 80, 0.1);

        assertEquals(0.0, result, 0.001);
    }

    @Test
    public void testNeededScore_NoRecordsButValidRemainingWeight() {

        // If no grades exist at all, the required score is simply the target.
        GradeBook gb = new GradeBook();

        double result = gb.neededScoreToReach("MATH999", 85, 0.3);

        assertEquals(85.0, result, 0.001);
    }

    @Test
    public void testNeededScore_NoMatchingCourseButRecordsExist() {

        // If other courses have grades but the target course doesn’t,
        // it should behave as if there are no records for this course.
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPCS101", 90, 0.5);

        double result = gb.neededScoreToReach("CPIT200", 80, 0.5);

        assertEquals(80.0, result, 0.001);
    }

    @Test
    public void testNeededScore_UsedPlusRemainingExceedsOne() {

        // Sum of previous weights + new weight cannot exceed 1.0
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT200", 80, 0.8);

        double result = gb.neededScoreToReach("CPIT200", 90, 0.3);

        assertTrue(Double.isNaN(result));
    }

    // ============================================================
    // overallGPA() TESTS
    // (This method calculates the student’s overall GPA using:
    //   - each course’s final average grade,
    //   - its credit hours,
    //   - and the GPA conversion scale.
    // Courses with no grades contribute 0 to the GPA.
    // If the list is null or empty → the method returns 0.
    // ============================================================
    @Test
    public void testOverallGPA_NormalCase() {
        // Testing a normal scenario with 3 valid courses.
        // The GPA is calculated by converting each numeric grade (90, 80, 75)
        // into GPA points (4.0, 3.0, 2.5), then applying weighted average
        // using the credit hours (3, 4, 2).
        // Expected overall GPA ≈ 3.53.

        Course c1 = mock(Course.class);
        when(c1.getId()).thenReturn("CPIT250");
        when(c1.getCredits()).thenReturn(3);

        Course c2 = mock(Course.class);
        when(c2.getId()).thenReturn("CPIT405");
        when(c2.getCredits()).thenReturn(4);

        Course c3 = mock(Course.class);
        when(c3.getId()).thenReturn("CPIT240");
        when(c3.getCredits()).thenReturn(2);

        List<Course> courses = Arrays.asList(c1, c2, c3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT250", 90, 1.0); // 4.0
        gb.recordGrade("CPIT405", 80, 1.0); // 3.0
        gb.recordGrade("CPIT240", 75, 1.0); // 2.5

        double result = gb.overallGPA(courses);

        assertEquals(3.53, result, 0.1);
    }

    @Test
    public void testOverallGPA_Boundary_89() {
        // Tests numeric grade exactly at edge: 89.
        // 89 converts to GPA = 3.7 (A-).
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT100");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT100", 89, 1.0);

        assertEquals(3.7, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_Boundary_90() {
        // Tests numeric grade exactly at 90.
        // 90 converts to GPA = 4.0 (A).
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT100");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT100", 90, 1.0);

        assertEquals(4.0, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_EmptyCourseList() {
        // If the course list is empty, no grades can be processed.
        // Expected result → GPA = 0.
        GradeBook gb = new GradeBook();
        assertEquals(0.0, gb.overallGPA(new ArrayList<>()), 0.001);
    }

    @Test
    public void testOverallGPA_AllFailingCourses() {
        // All grades below 60 convert to GPA = 0,
        // so the weighted GPA should also be 0.
        Course c1 = mock(Course.class);
        when(c1.getId()).thenReturn("CPIT250");
        when(c1.getCredits()).thenReturn(3);

        Course c2 = mock(Course.class);
        when(c2.getId()).thenReturn("CPIT240");
        when(c2.getCredits()).thenReturn(4);

        List<Course> courses = Arrays.asList(c1, c2);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT250", 50, 1.0); // failing
        gb.recordGrade("CPIT240", 55, 1.0); // failing

        assertEquals(0.0, gb.overallGPA(courses), 0.001);
    }

    @Test
    public void testOverallGPA_UnknownCourseID() {
        // The course exists in the course list,
        // but GradeBook has no record for it.
        // Missing courses contribute 0 to GPA.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT330");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook(); // no grades recorded

        assertEquals(0.0, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_Score70() {
        // Numeric grade 70 converts to GPA = 2.7.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT340");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT340", 70, 1.0);

        assertEquals(2.7, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_Score65() {
        // Numeric grade 65 converts to GPA = 2.3.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT340");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT340", 65, 1.0);

        assertEquals(2.3, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_Score60() {
        // Numeric grade 60 converts to GPA = 2.0.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT340");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT340", 60, 1.0);

        assertEquals(2.0, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_WhitespaceCourseId() {
        // A course whose ID is whitespace cannot match any GradeBook record.
        // Therefore its GPA contribution must be zero.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("   \t   ");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT399", 95, 1.0);

        assertEquals(0.0, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_NoGradesForCourse() {
        // Course appears in the list, but it has 0 grade entries.
        // A course with no grades contributes 0 GPA.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn("CPIT370");
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook(); // no grades stored

        assertEquals(0.0, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_NullCourseId() {
        // Null ID cannot match any recorded grade.
        // Contribution = 0.
        Course c = mock(Course.class);
        when(c.getId()).thenReturn(null);
        when(c.getCredits()).thenReturn(3);

        GradeBook gb = new GradeBook();
        gb.recordGrade("CPIT100", 90, 1.0);

        assertEquals(0.0, gb.overallGPA(Arrays.asList(c)), 0.001);
    }

    @Test
    public void testOverallGPA_NullCourseList() {
        // If the list passed to the method is null,
        // the method should safely return GPA = 0.
        GradeBook gb = new GradeBook();
        assertEquals(0.0, gb.overallGPA(null), 0.001);
    }


}
