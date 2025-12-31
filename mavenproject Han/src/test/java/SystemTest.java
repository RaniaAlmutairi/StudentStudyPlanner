
import java.io.ByteArrayInputStream;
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
import org.junit.Test;
import java.io.ByteArrayInputStream;
import static java.lang.System.out;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.*;
import org.junit.*;
import java.io.*;
import java.time.LocalDate;

public class SystemTest {

    @Test
    public void SystemTest_FullService() {

        
        String fakeInput
                = // CASE 1 - Add Course 1
                "1\n"
                + "CPIT455\n"
                + "Software Engineering\n"
                + "3\n"
                + // CASE 1 - Add Course 2
                "1\n"
                + "CPIT260\n"
                + "OS\n"
                + "6\n"
                + // CASE 2 - List Courses
                "2\n"
                + // CASE 3 - Add Task 1
                "3\n"
                + "HW1\n"
                + "CPIT455\n"
                + "2025-12-01\n"
                + "2\n"
                + "1\n"
                + // CASE 3 - Add Task 2
                "3\n"
                + "Quiz\n"
                + "CPIT260\n"
                + "2025-12-07\n"
                + "4\n"
                + "1\n"
                + // CASE 4 - List Tasks
                "4\n"
                + // CASE 5 - Log Task Progress
                "5\n"
                + "1\n"
                + // Task ID
                "4\n"
                + // Logged hours
                // CASE 6 - Mark Task Completed
                "6\n"
                + "1\n"
                + // CASE 7 - Postpone Task
                "7\n"
                + "2\n"
                + // Task ID
                "-1\n"
                + // Days shift
                // CASE 8 - Tasks Due Within N Days
                "8\n"
                + "13\n"
                + // NOT "13/n", corrected
                // CASE 9 - Detect Workload Conflicts
                "9\n"
                + "8\n"
                + // CASE 10 - Suggest Today Plan
                "10\n"
                + "4\n"
                + // CASE 11 - Record Grade CPIT455
                "11\n"
                + "CPIT455\n"
                + "100\n"
                + // score
                "1\n"
                + // weight
                // CASE 11 - Record Grade CPIT260
                "11\n"
                + "CPIT260\n"
                + "100\n"
                + "1\n" 
                
                // CASE 11 - Record Grade CPIT252
                + "11\n"
                + "CPIT252\n"
                + "90\n"
                + "0.4\n"

                // CASE 11 - Record grade 2 for CPIT252
                + "11\n"
                + "CPIT252\n"
                + "80\n"
                + "0.4\n"

                // CASE 12 - Show Course Average for CPIT455
                + "12\n"
                + "CPIT455\n"

                // CASE 12 - Show Course Average for CPIT252
                + "12\n"
                + "CPIT252\n"

                // CASE 13 - Needed Score for CPIT455
                + "13\n"
                + "CPIT455\n"
                + "95\n"
                + "0.5\n"

                // CASE 13 - Needed Score for CPIT252
                + "13\n"
                + "CPIT252\n"
                + "90\n"
                + "0.2\n"

                + // CASE 14 - Remove Task
                "14\n"
                + "2\n"
              
                // CASE 15 - Show Task Urgency Score
                + "15\n"
                // CASE 16 distribute Study Hours
                +"16\n"
                +"CPIT455\n"
                +"9\n"           // study hours
                +"3\n"           // days
                
                +  // CASE 17 - Show Procrastination Risk
                "17\n1\n" +      // Task ID for risk

                // CASE 18 - Show Focus Score
                "18\n1\n" +      // Task ID for focus

                // CASE 19 - Find Free Study Slots
                "19\n3\n" +       // need 3 hours
                "9\n13\n-1\n" +   // busy hours 9, 13 then -1 to stop

                // CASE 20 - Exit
                "20\n";


        System.setIn(new ByteArrayInputStream(fakeInput.getBytes()));
        Main.main(null);
    }

}
