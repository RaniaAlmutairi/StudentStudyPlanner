import java.util.*;

public class Scheduler {

    // (25) find free study slots (hours 8..22)
    public List<Integer> findFreeSlots(Set<Integer> busyHours, int maxStudyHours) {

        if (maxStudyHours <= 0) {
            return Collections.emptyList();
        }

        List<Integer> free = new ArrayList<>();

        for (int h = 8; h <= 22; h++) {
            if (busyHours == null || !busyHours.contains(h)) {
                free.add(h);
            }
        }

        // If the requested number of study hours is more than what exists
        if (maxStudyHours > free.size()) {
            System.out.println("Requested " + maxStudyHours
                    + " hour(s), but only " + free.size() + " free hour(s) are available.");
            return free; 
        }

   
        return free.subList(0, maxStudyHours);
    }

    // (26) split total hours into N days fairly
    public int[] splitTaskIntoDays(int totalHours, int days) {
        if (totalHours < 0 || days <= 0) {
            throw new IllegalArgumentException();
        }
        int base = totalHours / days, rem = totalHours % days;
        int[] out = new int[days];
        for (int i = 0; i < days; i++) {
            out[i] = base + (i < rem ? 1 : 0);
        }
        return out;
    }

}
