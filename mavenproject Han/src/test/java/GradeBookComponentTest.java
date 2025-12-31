
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Shrou
 */
public class GradeBookComponentTest {
    
    // ============================================================
    // COMPONENT TESTS (Workflow)
    // ============================================================

    @Test
    public void testComponent_CompleteGradeWorkflow() {

        // This test represents a full scenario that ends with an impossible target
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT455", 90, 0.4);
        gb.recordGrade("CPIT455", 80, 0.4);

        double avg = gb.courseAverage("CPIT455");
        assertEquals(85.0, avg, 0.001);

        double needed = gb.neededScoreToReach("CPIT455", 90, 0.2);

        // Expected: impossible → NaN
        assertTrue(Double.isNaN(needed));
    }

    @Test
    public void testComponent_CompleteGradeWorkflow_PossibleScenario() {

        // Full realistic flow where the student CAN reach the target
        GradeBook gb = new GradeBook();

        gb.recordGrade("CPIT455", 95, 0.5);
        gb.recordGrade("CPIT455", 90, 0.3);

        double avg = gb.courseAverage("CPIT455");
        assertEquals(93.125, avg, 0.001);

        double needed = gb.neededScoreToReach("CPIT455", 90, 0.2);

        assertEquals(77.5, needed, 0.001);

        Course c = new Course("CPIT455", "ANY", 3);
        List<Course> list = new ArrayList<>();
        list.add(c);

        gb.recordGrade("CPIT455", needed, 0.2);

        double gpa = gb.overallGPA(list);
        assertEquals(4.0, gpa, 0.001);
    }
    
    
}
