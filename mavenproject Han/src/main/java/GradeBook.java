
import java.util.*;

public class GradeBook {

    private static class Record {

        String courseId;
        double score;
        double weight;

        Record(String c, double s, double w) {
            courseId = c;
            score = s;
            weight = w;
        }
    }
    private final List<Record> records = new ArrayList<>();

    // Public getter for tests to check the side effect of recordGrade() i add this because i need it in testing
    public int getRecordCount() {
        return records.size();
    }

    // (21) record grade component
    public void recordGrade(String courseId, double score, double weight) {
        if (courseId == null || courseId.isEmpty()) {
            throw new IllegalArgumentException("courseId required");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("score 0..100");
        }
        if (weight <= 0 || weight > 1) {
            throw new IllegalArgumentException("weight (0,1]");
        }
        records.add(new Record(courseId, score, weight));
    }

    // (22) course weighted average
    public double courseAverage(String courseId) {

        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Course ID cannot be null or empty");
        }

        double sum = 0, w = 0;

        for (Record r : records) {
            if (courseId.equalsIgnoreCase(r.courseId)) {
                sum += r.score * r.weight;
                w += r.weight;
            }
        }

        return (w == 0) ? 0.0 : (sum / w);
    }

    // (23) needed score on remaining weight to reach target avg
    public double neededScoreToReach(String courseId, double targetAvg, double remainingWeight) {

        if (remainingWeight <= 0 || remainingWeight > 1) {
            return Double.NaN;
        }

        double cur = 0, used = 0;

        for (Record r : records) {
            if (courseId.equalsIgnoreCase(r.courseId)) {
                cur += r.score * r.weight;
                used += r.weight;
            }
        }

        // total weight cannot exceed 1
        if (used + remainingWeight > 1.0) {
            return Double.NaN;
        }

        double need = (targetAvg * (used + remainingWeight) - cur) / remainingWeight;

        if (need < 0) {
            return 0.0;
        }
        if (need > 100) {
            return Double.NaN;
        }

        return need;
    }

    // (24) overall GPA on 4.0 scale
    public double overallGPA(List<Course> courses) {

        double pts = 0;
        int cr = 0;

        if (courses == null || courses.isEmpty()) {
            return 0.0;
        }

        for (Course c : courses) {
            if (c.getId() == null || c.getId().trim().isEmpty()) {
                continue;
            }
            double avg = courseAverage(c.getId());
            double gp = (avg >= 90) ? 4.0 : (avg >= 85) ? 3.7 : (avg >= 80) ? 3.3
                    : (avg >= 75) ? 3.0 : (avg >= 70) ? 2.7
                                    : (avg >= 65) ? 2.3 : (avg >= 60) ? 2.0 : 0.0;

            pts += gp * c.getCredits();
            cr += c.getCredits();
        }

        return (cr == 0) ? 0.0 : (pts / cr);
    }
}
