/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Shrou
 */
public class SchedulerTest {
      public SchedulerTest() {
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

    // 1) busyHours = null → all hours are free, take the first N hours
    @Test
    public void testFindFreeSlots_NullBusy_TakesFirstN() {
        // Call the method with null busy hours and ask for 3 study hours
        List<Integer> res = new Scheduler().findFreeSlots(null, 3);

        assertEquals(Arrays.asList(8, 9, 10), res);
    }

    // 2) Some busy hours -> should skip them and return the next free hours
    @Test
    public void testFindFreeSlots_SkipBusyHours_SelectsNext() {
        Set<Integer> busy = new HashSet<>(Arrays.asList(9, 13, 14, 18));

        List<Integer> res = new Scheduler().findFreeSlots(busy, 5);

        assertEquals(Arrays.asList(8, 10, 11, 12, 15), res);
    }

    @Test
    public void testFindFreeSlots_RequestMoreThanAvailable() {

        // Only 3 hours are free: 9, 10, 11
        Set<Integer> busy = new HashSet<>();
        for (int h = 8; h <= 22; h++) {
            if (h != 9 && h != 10 && h != 11) {
                busy.add(h);
            }
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        new Scheduler().findFreeSlots(busy, 6);

        System.setOut(System.out);

        String expected = "Requested 6 hour(s), but only 3 free hour(s) are available.";

        assertEquals(expected, output.toString().trim());
    }

    // 4) Entire day is busy -> should return an empty list
    @Test
    public void testFindFreeSlots_AllDayBusy_ReturnsEmpty() {
        Set<Integer> busy = new HashSet<>();
        for (int h = 8; h <= 22; h++) {
            busy.add(h);
        }
        List<Integer> res = new Scheduler().findFreeSlots(busy, 3);

        assertTrue(res.isEmpty());
    }

    // 5) maxStudyHours <= 0 -> should return an empty list immediately
    @Test
    public void testFindFreeSlots_ZeroRequestedHours_ReturnsEmpty() {
        // Any busy hours
        Set<Integer> busy = new HashSet<>(Arrays.asList(12, 15));

        List<Integer> res = new Scheduler().findFreeSlots(busy, 0);

        assertTrue(res.isEmpty());
    }

   ///////////////////////////////////////////////////////////////////////
    /// mors test 
   


   
   
   
}
