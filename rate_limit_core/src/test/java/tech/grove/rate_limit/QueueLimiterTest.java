package tech.grove.rate_limit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static tech.grove.rate_limit.QueueLimiterTest.Data.*;

public class QueueLimiterTest {

    interface Data {
        int      LIMIT           = 100;
        Duration INTERVAL        = Duration.ofSeconds(1);
        long     INTERVAL_MILLIS = INTERVAL.toMillis();
        long     TIMESTAMP       = System.currentTimeMillis();
        long     MIN_TIMESTAMP   = System.currentTimeMillis() - INTERVAL_MILLIS;
    }

    private QueueLimiter target;
    private long         currentMillis;

    @Nested
    public class GenericTests {

        private TestQueue queue;

        @BeforeEach
        public void initializeTest() {
            queue  = new TestQueue();
            target = new QueueLimiter(queue, INTERVAL, () -> currentMillis);
        }

        @Test
        public void isAllowed_default_callsQueueTrimToWithCorrectParameters() {
            given:
            {
                currentMillis = TIMESTAMP;
            }
            when:
            {
                target.tryAcquire();
            }
            then:
            {
                assertEquals(MIN_TIMESTAMP, queue.minTimestamp);
            }
        }

        @Test
        public void isAllowed_default_callsQueueEnqueueWithCorrectParameters() {
            given:
            {
                currentMillis = TIMESTAMP;
            }
            when:
            {
                target.tryAcquire();
            }
            then:
            {
                assertEquals(TIMESTAMP, queue.timestamp);
            }
        }

        @Test
        public void isAllowed_queueEnqueueReturnsFalse_returnsFalse() {
            given:
            {
                currentMillis       = TIMESTAMP;
                queue.enqueueResult = false;
            }
            then:
            {
                assertFalse(target.tryAcquire());
            }
        }

        @Test
        public void isAllowed_queueEnqueueReturnsTrue_returnsTrue() {
            given:
            {
                currentMillis       = TIMESTAMP;
                queue.enqueueResult = true;
            }
            then:
            {
                assertTrue(target.tryAcquire());
            }
        }
    }

    @Nested
    public class ArrayQueueTests {

        @BeforeEach
        public void initializeTest() {
            target = new QueueLimiter(new ArrayQueue(LIMIT), INTERVAL, () -> currentMillis);
        }

        @Test
        public void isAllowed_withinIntervalValidCount_returnsTrueEachTime() {
            then:
            {
                for (int i = 0; i < LIMIT; i++) {
                    currentMillis = TIMESTAMP + i * (INTERVAL_MILLIS / LIMIT);
                    assertTrue(target.tryAcquire());
                }
            }
        }

        @Test
        public void isAllowed_withinIntervalInvalidCount_returnsFalseAfterReachingLimit() {
            given:
            {
                for (int i = 0; i < LIMIT; i++) {
                    currentMillis = TIMESTAMP + i * (INTERVAL_MILLIS / LIMIT);
                    target.tryAcquire();
                }
            }
            then:
            {
                assertFalse(target.tryAcquire());
            }
        }

        @Test
        public void isAllowed_afterFullInterval_returnsTrue() {
            given:
            {
                for (int i = 0; i < LIMIT; i++) {
                    currentMillis = TIMESTAMP + i * (INTERVAL_MILLIS / LIMIT);
                    target.tryAcquire();
                }
            }
            then:
            {
                currentMillis = TIMESTAMP + INTERVAL_MILLIS + 1;
                assertTrue(target.tryAcquire());
            }
        }
    }

    private static final class TestQueue implements QueueLimiter.Queue {

        long    minTimestamp;
        long    timestamp;
        boolean enqueueResult;

        @Override
        public void trimTo(long minTimestamp) {
            this.minTimestamp = minTimestamp;
        }

        @Override
        public boolean tryEnqueue(long timestamp) {
            this.timestamp = timestamp;
            return enqueueResult;
        }
    }
}