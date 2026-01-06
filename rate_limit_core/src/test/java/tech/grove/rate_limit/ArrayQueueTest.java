package tech.grove.rate_limit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.*;
import static tech.grove.rate_limit.ArrayQueueTest.Data.*;

public class ArrayQueueTest {

    interface Data {
        int CAPACITY      = 10;
        int HALF_CAPACITY = CAPACITY / 2;
    }

    private ArrayQueue target;

    @BeforeEach
    public void initializeTest() {
        target = new ArrayQueue(CAPACITY);
    }

    @Nested
    public class SingleLengthScenarios {

        @BeforeEach
        public void initializeTest() {
            target = new ArrayQueue(1);
        }

        @Test
        public void tryEnqueue_singleElementEmptyQueue_returnsTrue() {
            then:
            {
                assertTrue(target.tryEnqueue(0));
            }
        }

        @Test
        public void tryEnqueue_singleElementEmptyQueue_addsElement() {
            when:
            {
                target.tryEnqueue(0);
            }
            then:
            {
                validate(1, 0, 0);
            }
        }

        @Test
        public void tryEnqueue_singleElementNotEmptyQueue_returnsFalse() {
            given:
            {
                target.tryEnqueue(0);
            }
            then:
            {
                assertFalse(target.tryEnqueue(0));
            }
        }

        @Test
        public void tryEnqueue_singleElementNotEmptyQueue_doesNotChangeQueue() {
            given:
            {
                target.tryEnqueue(0);
            }
            when:
            {
                target.tryEnqueue(1);
            }
            then:
            {
                validate(1, 0, 0);
            }
        }

        @Test
        public void trimTo_valueLessThenElement_doesNotChangeQueue() {
            given:
            {
                target.tryEnqueue(0);
            }
            when:
            {
                target.trimTo(-1);
            }
            then:
            {
                validate(1, 0, 0);
            }
        }

        @Test
        public void trimTo_valueEqualsElement_doesNotChangeQueue() {
            given:
            {
                target.tryEnqueue(0);
            }
            when:
            {
                target.trimTo(0);
            }
            then:
            {
                validate(1, 0, 0);
            }
        }

        @Test
        public void trimTo_valueGreaterThenElement_zeroesQueue() {
            given:
            {
                target.tryEnqueue(0);
            }
            when:
            {
                target.trimTo(1);
            }
            then:
            {
                validate(0, 0);
            }
        }
    }

    @Nested
    public class BasicScenarios {

        @Test
        public void size_default_isZero() {
            then:
            {
                assertEquals(0, target.size());
            }
        }

        @Test
        public void isEmpty_default_isTrue() {
            then:
            {
                assertEquals(0, target.size());
            }
        }

        @Test
        public void enqueue_emptyQueue_returnsTrue() {
            then:
            {
                assertTrue(target.tryEnqueue(0));
            }
        }

        @Test
        public void enqueue_emptyQueue_modifiesState() {
            when:
            {
                target.tryEnqueue(0);
            }
            then:
            {
                validate(1, 0, 0);
            }
        }

        @Test
        public void enqueue_elementsHalfCapacity_eachReturnsTrue() {
            then:
            {
                for (int i = 0; i < HALF_CAPACITY; i++) {
                    assertTrue(target.tryEnqueue(i));
                }
            }
        }

        @Test
        public void enqueue_elementsHalfCapacity_modifiesState() {
            when:
            {
                for (int i = 0; i < HALF_CAPACITY; i++) {
                    target.tryEnqueue(i);
                }
            }
            then:
            {
                validate(HALF_CAPACITY, 0, LongStream.range(0, HALF_CAPACITY).toArray());
            }
        }

        @Test
        public void enqueue_elementsCapacity_eachReturnsTrue() {
            then:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    assertTrue(target.tryEnqueue(i));
                }
            }
        }

        @Test
        public void enqueue_elementsCapacity_modifiesState() {
            when:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }
            }
            then:
            {
                validate(CAPACITY, 0, LongStream.range(0, CAPACITY).toArray());
            }
        }

        @Test
        public void enqueue_elementsMoreThenCapacity_eachReturnsFalse() {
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
        public void enqueue_elementsMoreThenCapacity_doesNotModifyState() {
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
                validate(CAPACITY, 0, LongStream.range(0, CAPACITY).toArray());
            }
        }

        @Test
        public void trimTo_minTimestampLessThenFirstElement_doesNotModifyState() {
            given:
            {
                target.tryEnqueue(12);
            }
            when:
            {
                target.trimTo(11);
            }
            then:
            {
                validate(1, 0, 12);
            }
        }

        @Test
        public void trimTo_minTimestampEqualsFirstElement_doesNotModifyState() {
            given:
            {
                target.tryEnqueue(12);
            }
            when:
            {
                target.trimTo(12);
            }
            then:
            {
                validate(1, 0, 12);
            }
        }

        @Test
        public void trimTo_minTimestampGreaterThenFirstElement_modifiesState() {
            given:
            {
                target.tryEnqueue(12);
            }
            when:
            {
                target.trimTo(13);
            }
            then:
            {
                validate(0, 1);
            }
        }

        @Test
        public void trimTo_toTheMiddleOfFullQueue_zeroesQueue() {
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
                validate(HALF_CAPACITY, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY).toArray());
            }
        }

        @Test
        public void trimTo_toTheLastElementOfFullQueue_zeroesQueue() {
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
                validate(0, 0);
            }
        }
    }

    @Nested
    public class OverflowScenarios {

        @Test
        public void enqueue_newElementOverflows_returnsTrue() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(3);
            }
            then:
            {
                assertTrue(target.tryEnqueue(CAPACITY));
            }
        }

        @Test
        public void enqueue_newElementOverflows_modifiesState() {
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
                validate(CAPACITY, 1, LongStream.range(1, CAPACITY + 1).toArray());
            }
        }

        @Test
        public void enqueue_queueIsFullAndOverflown_returnsFalse() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(1);
                target.tryEnqueue(CAPACITY);
            }
            when:
            {
                target.tryEnqueue(CAPACITY);
            }
            then:
            {
                assertFalse(target.tryEnqueue(CAPACITY + 1));
            }
        }

        @Test
        public void enqueue_queueIsFullAndOverflown_doesNotChangeState() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(1);
                target.tryEnqueue(CAPACITY);
            }
            when:
            {
                target.tryEnqueue(CAPACITY);
            }
            then:
            {
                validate(CAPACITY, 1, LongStream.range(1, CAPACITY + 1).toArray());
            }
        }

        @Test
        public void trimTo_minTimestampLessThenOffsetHead_doesNotModifyState() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(HALF_CAPACITY);
                target.tryEnqueue(CAPACITY);

                validate(HALF_CAPACITY + 1, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY + 1).toArray());
            }
            when:
            {
                target.trimTo(HALF_CAPACITY - 1);
            }
            then:
            {
                validate(HALF_CAPACITY + 1, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY + 1).toArray());
            }
        }

        @Test
        public void trimTo_minTimestampEqualsOffsetHead_doesNotModifyState() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(HALF_CAPACITY);
                target.tryEnqueue(CAPACITY);

                validate(HALF_CAPACITY + 1, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY + 1).toArray());
            }
            when:
            {
                target.trimTo(HALF_CAPACITY);
            }
            then:
            {
                validate(HALF_CAPACITY + 1, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY + 1).toArray());
            }
        }

        @Test
        public void trimTo_minTimestampGreaterThenOffsetHead_modifiesState() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(HALF_CAPACITY);
                target.tryEnqueue(CAPACITY);

                validate(HALF_CAPACITY + 1, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY + 1).toArray());
            }
            when:
            {
                target.trimTo(HALF_CAPACITY + 1);
            }
            then:
            {
                validate(HALF_CAPACITY, HALF_CAPACITY + 1, LongStream.range(HALF_CAPACITY + 1, CAPACITY + 1).toArray());
            }
        }

        @Test
        public void trimTo_minTimestampGreaterThenLastArrayElement_modifiesState() {
            given:
            {
                for (int i = 0; i < CAPACITY; i++) {
                    target.tryEnqueue(i);
                }

                target.trimTo(HALF_CAPACITY);
                target.tryEnqueue(CAPACITY);

                validate(HALF_CAPACITY + 1, HALF_CAPACITY, LongStream.range(HALF_CAPACITY, CAPACITY + 1).toArray());
            }
            when:
            {
                target.trimTo(CAPACITY);
            }
            then:
            {
                validate(1, 0, CAPACITY);
            }
        }
    }

    private void validate(int size, int head, long... data) {

        assertEquals(size, target.size());
        assertEquals(head, target.head());

        for (int i = 0; size > 0; size--, i++) {
            assertEquals(data[i], target.data()[(head + i) % target.data().length]);
        }
    }
}