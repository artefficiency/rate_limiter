package tech.grove.rate_limit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.*;
import static tech.grove.rate_limit.ListQueueTest.Data.*;

public class ListQueueTest {

    interface Data {
        int CAPACITY      = 10;
        int HALF_CAPACITY = CAPACITY / 2;
    }

    private ListQueue target;

    @BeforeEach
    public void initializeTest() {
        target = new ListQueue(CAPACITY);
    }

    @Test
    public void tryEnqueue_emptyQueue_returnsTrue() {
        then:
        {
            assertTrue(target.tryEnqueue(0));
        }
    }

    @Test
    public void tryEnqueue_emptyQueue_addsElement() {
        when:
        {
            target.tryEnqueue(0);
        }
        then:
        {
            validate(0);
        }
    }

    @Test
    public void tryEnqueue_halfCapacityElement_returnsTrueEachTime() {
        then:
        {
            for (int i = 0; i < HALF_CAPACITY; i++) {
                assertTrue(target.tryEnqueue(i));
            }
        }
    }

    @Test
    public void tryEnqueue_halfCapacityElement_addsElements() {
        when:
        {
            for (int i = 0; i < HALF_CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        then:
        {
            validate(LongStream.range(0, HALF_CAPACITY).toArray());
        }
    }

    @Test
    public void tryEnqueue_capacityElement_returnsTrueEachTime() {
        then:
        {
            for (int i = 0; i < CAPACITY; i++) {
                assertTrue(target.tryEnqueue(i));
            }
        }
    }

    @Test
    public void tryEnqueue_capacityElement_addsElements() {
        when:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        then:
        {
            validate(LongStream.range(0, CAPACITY).toArray());
        }
    }

    @Test
    public void tryEnqueue_moreThenCapacityElement_returnsFalse() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        then:
        {
            assertFalse(target.tryEnqueue(CAPACITY));
        }
    }

    @Test
    public void tryEnqueue_moreThenCapacityElement_doesNotAddElement() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        when:
        {
            target.tryEnqueue(CAPACITY);
        }
        then:
        {
            validate(LongStream.range(0, CAPACITY).toArray());
        }
    }

    @Test
    public void trimTo_emptyQueue_doesNotHaveEffect() {
        when:
        {
            target.trimTo(0);
        }
        then:
        {
            validate();
        }
    }

    @Test
    public void trimTo_lessThenFirstElement_doesNotHaveEffect() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        when:
        {
            target.trimTo(-1);
        }
        then:
        {
            validate(LongStream.range(0, CAPACITY).toArray());
        }
    }

    @Test
    public void trimTo_firstElement_doesNotHaveEffect() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        when:
        {
            target.trimTo(0);
        }
        then:
        {
            validate(LongStream.range(0, CAPACITY).toArray());
        }
    }

    @Test
    public void trimTo_greaterThenFirstElement_trimsQueue() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        when:
        {
            target.trimTo(1);
        }
        then:
        {
            validate(LongStream.range(1, CAPACITY).toArray());
        }
    }

    @Test
    public void trimTo_halfElement_trimsQueue() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        when:
        {
            target.trimTo(HALF_CAPACITY);
        }
        then:
        {
            validate(LongStream.range(HALF_CAPACITY, CAPACITY).toArray());
        }
    }

    @Test
    public void trimTo_lastElement_zeroesQueue() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
        }
        when:
        {
            target.trimTo(CAPACITY);
        }
        then:
        {
            validate();
        }
    }

    @Test
    public void tryEnqueue_oneElementAfterTrimmingOne_returnsTrue() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
            target.trimTo(1);
        }
        then:
        {
            assertTrue(target.tryEnqueue(CAPACITY));
        }
    }

    @Test
    public void tryEnqueue_oneElementAfterTrimmingOne_addsElement() {
        given:
        {
            for (int i = 0; i < CAPACITY; i++) {
                target.tryEnqueue(i);
            }
            target.trimTo(1);
        }
        when:
        {
            target.tryEnqueue(CAPACITY);
        }
        then:
        {
            validate(LongStream.range(1, CAPACITY + 1).toArray());
        }
    }

    private void validate(long... data) {
        assertArrayEquals(data, target.queue().stream().mapToLong(x -> x).toArray());
    }
}
