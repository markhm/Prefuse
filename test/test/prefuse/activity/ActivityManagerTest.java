package test.prefuse.activity;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import junit.framework.TestCase;
import prefuse.activity.Activity;

public class ActivityManagerTest extends TestCase {

    private static final long DURATION = TimeUnit.SECONDS.toNanos(3);
    
    private volatile int m_pause;

    /**
     * Keeps scheduling an activity around the moment that the manager runs out
     * of work and goes to sleep. The timing differs per run, so this finds a
     * missed wake-up nearly always, but cannot fail without one.
     */
    public void testRunsActivitiesScheduledWhileGoingToSleep() throws Exception {
        Random random = new Random(5);
        long start = System.nanoTime();
        for ( int i = 0; System.nanoTime() - start < DURATION; i++ ) {
            final CountDownLatch done = new CountDownLatch(1);
            new Activity(0) {
                protected void run(long elapsedTime) { done.countDown(); }
            }.run();
            assertTrue("activity " + i + " never ran",
                done.await(10, TimeUnit.SECONDS));
            for ( int p = random.nextInt(3000); p > 0; p-- ) m_pause++;
        }
    }
}
