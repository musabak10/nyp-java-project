package obs_project;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — no changes so far
// Scenario 1: every student tries to enroll in a random section on its own thread.
// It uses its own students and sections, so the real data and the files are never changed.
public class EnrollmentSimulation {
    private final EnrollmentManager enrollmentManager;
    private final ArrayList<Section> sections;
    private final ArrayList<AtomicInteger> acceptedCounts; // students who were told "you are enrolled"
    private final AtomicInteger rejectedCount;
    private final AtomicInteger errorCount; // broken shared lists, possible only without the lock
    private final int studentCount;

    public EnrollmentSimulation(int[] quotas, int studentCount, int delay) {
        this.enrollmentManager = new EnrollmentManager(new PrerequisiteChecker(), new TimetableConflictChecker());
        this.enrollmentManager.setSimulationDelay(delay);
        this.sections = new ArrayList<>();
        this.acceptedCounts = new ArrayList<>();
        this.rejectedCount = new AtomicInteger();
        this.errorCount = new AtomicInteger();
        this.studentCount = studentCount;

        LocalDateTime now = LocalDateTime.now();
        Semester semester = new Semester("Simulation", now.minusDays(1), now.plusDays(1));
        for (int i = 0; i < quotas.length; i++) {
            Course course = new Course("SIM" + (i + 1), "Simulation course", 3);
            sections.add(new Section("Section " + (i + 1), course, null, quotas[i], null, semester));
            acceptedCounts.add(new AtomicInteger());
        }
    }

    // Returns when all student threads have finished, so it must not be called on the GUI thread.
    public void run(boolean synchronizedRun) throws InterruptedException {
        Random random = new Random();
        CountDownLatch registrationOpens = new CountDownLatch(1);
        ArrayList<Thread> threads = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) {
            Student student = new Student("sim" + i, "Student", String.valueOf(i), "", 1, new Transcript());
            int sectionIndex = random.nextInt(sections.size());
            Thread thread = new Thread(() -> tryToEnroll(student, sectionIndex, synchronizedRun, registrationOpens));
            thread.setDaemon(true);
            threads.add(thread);
            thread.start();
        }
        registrationOpens.countDown(); // everybody starts at the same moment
        for (Thread thread : threads) {
            thread.join();
        }
    }

    private void tryToEnroll(Student student, int sectionIndex, boolean synchronizedRun, CountDownLatch registrationOpens) {
        try {
            registrationOpens.await();
            if (synchronizedRun) {
                enrollmentManager.enroll(student, sections.get(sectionIndex));
            } else {
                enrollmentManager.enrollUnsynchronized(student, sections.get(sectionIndex));
            }
            acceptedCounts.get(sectionIndex).incrementAndGet();
        } catch (IllegalStateException e) {
            rejectedCount.incrementAndGet(); // the section is full
        } catch (RuntimeException e) {
            errorCount.incrementAndGet();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public ArrayList<Section> getSections() {
        return sections;
    }

    public int getAcceptedCount(int sectionIndex) {
        return acceptedCounts.get(sectionIndex).get();
    }

    public int getRejectedCount() {
        return rejectedCount.get();
    }

    public int getErrorCount() {
        return errorCount.get();
    }

    public int countOverQuotaSections() {
        int count = 0;
        for (int i = 0; i < sections.size(); i++) {
            if (getAcceptedCount(i) > sections.get(i).getQuota()) {
                count++;
            }
        }
        return count;
    }

    // Lost updates: enrolledCount is different from the number of accepted students.
    public int countWrongCounts() {
        int count = 0;
        for (int i = 0; i < sections.size(); i++) {
            if (getAcceptedCount(i) != sections.get(i).getEnrolledCount()) {
                count++;
            }
        }
        return count;
    }

    public boolean isConsistent() {
        return countOverQuotaSections() == 0 && countWrongCounts() == 0 && getErrorCount() == 0;
    }
}
