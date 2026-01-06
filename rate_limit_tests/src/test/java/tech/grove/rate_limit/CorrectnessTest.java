package tech.grove.rate_limit;

import org.junit.jupiter.api.Test;
import tech.grove.rate_limit.limiters.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.fail;
import static tech.grove.rate_limit.CorrectnessTest.Data.*;

public class CorrectnessTest {

    interface Data {
        long     WINDOW_MILLIS = 1000;
        Duration WINDOW        = Duration.ofMillis(WINDOW_MILLIS);
        int      MAX           = 100;

        int  CYCLES         = 1000;
        long CYCLE_INTERVAL = 8;
    }

    @Test
    public void bucket4j_correctness_test() {
        testCorrectnessOf(new Bucket4jTestLimiter(MAX, WINDOW));
    }

    @Test
    public void queueLimiter_correctness_test() {
        testCorrectnessOf(new QueueTestLimiter(MAX, WINDOW));
    }

    @Test
    public void arrayRateLimiter_correctness_test() {
        testCorrectnessOf(new ArrayRateLimiter(MAX, WINDOW));
    }

    @Test
    public void guavaRateLimiter_correctness_test() {
        testCorrectnessOf(new GuavaTestLimiter(MAX, WINDOW));
    }

    private void testCorrectnessOf(TestRateLimiter limiter) {

        var list = new ArrayList<Instant>();

        for (int i = 0; i < CYCLES; i++) {

            if (limiter.tryAcquire()) {
                list.add(Instant.now());
            }

            sleep(CYCLE_INTERVAL);
        }

        validate(list);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
        }
    }

    private void validate1(List<Instant> grants) {

        var first = 0;

        for (int i = 0; i < grants.size(); i++) {
            var current = grants.get(i);

            while (Duration.between(grants.get(first), current).toMillis() >= WINDOW_MILLIS) {
                first++;
            }

            var count = i - first + 1;

            if (count > MAX) {
                fail("For the second from %s to %s there were %s operations when only %s permitted".formatted(
                        current.minus(Duration.ofSeconds(1)),
                        current,
                        count,
                        MAX
                ));
            }
        }
    }

    private static void validate(List<Instant> grants) {

        var first   = 0;
        var windows = new HashMap<Instant, Integer>();

        for (int i = 0; i < grants.size(); i++) {
            var current = grants.get(i);

            while (Duration.between(grants.get(first), current).toMillis() >= Data.WINDOW_MILLIS) {
                first++;
            }

            var start = grants.get(first);
            var count = i - first + 1;

            //-- Привязываем к первому событию в окне
            //   чтобы исключить вложенные окна
            windows.put(start, count);
        }

        //-- Сортируем окна по количеству операций в них
        var sorted = windows.values()
                .stream()
                .sorted()
                .toList();

        //-- Количество окон
        var cnt = sorted.size();

        //-- Минимальное количество операций в секунду
        var min = sorted.getFirst();

        //-- Среднее количество операций в секунду
        var avg = (int) sorted.stream().mapToInt(x -> x).average().getAsDouble();

        //-- Медиана по операциям в секунду
        var p50 = sorted.get(sorted.size() / 2);

        //-- 90-й перцентиль операций в секунду
        var p90 = sorted.get((int) (sorted.size() * 0.9));

        //-- Максимальное количество операций в секунду
        var max = sorted.getLast();

        System.out.println("Grants           : " + grants.size());
        System.out.println("Windows          : " + cnt);
        System.out.println("Minimum          : " + min);
        System.out.println("Average          : " + avg);
        System.out.println("Median           : " + p50);
        System.out.println("90th percentile  : " + p90);
        System.out.println("Maximum          : " + max);

        if (max > Data.MAX) {
            fail("Maximum number of operations exceeded");
        }
    }
}
