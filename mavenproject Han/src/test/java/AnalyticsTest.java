/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import java.time.LocalDate;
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
 * @author Shrou
 */
public class AnalyticsTest {
     private Analytics analytics;
    private Task mockTask;
    private LocalDate TODAY;

    @Before
    public void setUp() {
        analytics = new Analytics();
        mockTask = mock(Task.class);
        TODAY = LocalDate.of(2025, 11, 10);
    }

    //----------------------------------------------------------------------
    // PROCRASTINATION RISK TESTS (UNIT TEST USING MOCKITO)
    //----------------------------------------------------------------------
    @Test
    public void testRisk_CompletedTask_ReturnsZero() {
        when(mockTask.isCompleted()).thenReturn(true);
        double result = analytics.procrastinationRisk(mockTask, TODAY);
        assertEquals(0.0, result, 1e-2);
    }

    @Test
    public void testRisk_LowPressure_LowPriority() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.remainingHours()).thenReturn(4);
        when(mockTask.getPriority()).thenReturn(5);
        when(mockTask.getDueDate()).thenReturn(TODAY.plusDays(20));

        double result = analytics.procrastinationRisk(mockTask, TODAY);
        assertEquals(0.11, result, 1e-2);
    }

    @Test
    public void testRisk_HighPressure_HighPriority() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.remainingHours()).thenReturn(16);
        when(mockTask.getPriority()).thenReturn(1);
        when(mockTask.getDueDate()).thenReturn(TODAY.plusDays(2));

        double result = analytics.procrastinationRisk(mockTask, TODAY);
        assertEquals(0.99, result, 1e-2);
    }

    @Test
    public void testRisk_DueToday_MediumPriority() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.remainingHours()).thenReturn(6);
        when(mockTask.getPriority()).thenReturn(3);
        when(mockTask.getDueDate()).thenReturn(TODAY.plusDays(0));

        double result = analytics.procrastinationRisk(mockTask, TODAY);
        assertEquals(0.81, result, 1e-2);
    }

    @Test
    public void testRisk_ZeroRemaining_NotCompleted() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.remainingHours()).thenReturn(0);
        when(mockTask.getPriority()).thenReturn(2);
        when(mockTask.getDueDate()).thenReturn(TODAY.plusDays(10));

        double result = analytics.procrastinationRisk(mockTask, TODAY);
        assertEquals(0.32, result, 1e-2);
    }

    //----------------------------------------------------------------------
    // FOCUS SCORE TESTS (UNIT TEST USING MOCKITO)
    //----------------------------------------------------------------------
    @Test
    public void testFocus_CompletedTask_ReturnsZero() {
        when(mockTask.isCompleted()).thenReturn(true);

        double result = analytics.focusScore(mockTask, TODAY);
        assertEquals(0.0, result, 1e-2);
    }

    @Test
    public void testFocus_UrgentHighPriority_NoProgress() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.getEstimatedHours()).thenReturn(8);
        when(mockTask.remainingHours()).thenReturn(8);
        when(mockTask.urgencyScore(TODAY)).thenReturn(3.0);

        double result = analytics.focusScore(mockTask, TODAY);
        assertEquals(1.0, result, 1e-2);
    }

    @Test
    public void testFocus_FarLowPriority_LowProgress() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.getEstimatedHours()).thenReturn(10);
        when(mockTask.remainingHours()).thenReturn(9);
        when(mockTask.urgencyScore(TODAY)).thenReturn(105.0);

        double result = analytics.focusScore(mockTask, TODAY);
        assertEquals(0.09, result, 1e-2);
    }

    @Test
    public void testFocus_FarButHighProgress() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.getEstimatedHours()).thenReturn(12);
        when(mockTask.remainingHours()).thenReturn(1);
        when(mockTask.urgencyScore(TODAY)).thenReturn(104.0);

        double result = analytics.focusScore(mockTask, TODAY);
        assertEquals(0.50, result, 1e-2);
    }

    @Test
    public void testFocus_Overdue_MediumPriority_MidProgress() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.getEstimatedHours()).thenReturn(6);
        when(mockTask.remainingHours()).thenReturn(3);
        when(mockTask.urgencyScore(TODAY)).thenReturn(3.0);

        double result = analytics.focusScore(mockTask, TODAY);
        assertEquals(1.0, result, 1e-2);
    }

    @Test
    public void testFocus_HighEstimatedButLowProgress() {
        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.getEstimatedHours()).thenReturn(12);
        when(mockTask.remainingHours()).thenReturn(11);
        when(mockTask.urgencyScore(TODAY)).thenReturn(110.0);

        double result = analytics.focusScore(mockTask, TODAY);
        assertEquals(0.08, result, 1e-2);
    }

    @Test
    public void testFocus_UrgencyZero_CoversBranch() {

        when(mockTask.isCompleted()).thenReturn(false);
        when(mockTask.urgencyScore(TODAY)).thenReturn(0.0); 
        when(mockTask.getEstimatedHours()).thenReturn(10);
        when(mockTask.remainingHours()).thenReturn(5);

        double result = analytics.focusScore(mockTask, TODAY);

        double progress = 1 - (5 / 10.0); 
        double expected = Math.min(1.0, 0.5 * 1.0 * 10 + 0.5 * progress);

        assertEquals(1.0, result, 1e-2);
    }

}
