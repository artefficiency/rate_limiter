package tech.grove.rate_limit;

import com.google.common.util.concurrent.RateLimiter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.profile.GCProfiler;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static tech.grove.rate_limit.ThroughputTest.Data.*;

@State(Scope.Benchmark)
@Fork(value = 3, warmups = 3)
@Warmup(iterations = 5, time = 3, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 3, timeUnit = TimeUnit.SECONDS)
//@Fork(value = 1, warmups = 1)
//@Warmup(iterations = 1, time = 3, timeUnit = TimeUnit.SECONDS)
//@Measurement(iterations = 1, time = 3, timeUnit = TimeUnit.SECONDS)
public class ThroughputTest {

    interface Data {
        int      LIMIT  = 100;
        Duration WINDOW = Duration.ofSeconds(1);
    }

    private Bucket       bucket4j;
    private QueueLimiter queueLimiter;
    private RateLimiter  guava;
    private QueueLimiter arrayLimiter;

    @Setup(Level.Trial)
    public void setUp() {

        bucket4j = Bucket.builder()
                .addLimit(Bandwidth.simple(LIMIT, WINDOW))
                .build();

        queueLimiter = new QueueLimiter(new ListQueue(LIMIT), WINDOW);

        guava = RateLimiter.create(LIMIT, WINDOW);

        arrayLimiter = new QueueLimiter(new ArrayQueue(LIMIT), WINDOW);
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(ThroughputTest.class.getSimpleName())
                .addProfiler(GCProfiler.class)
                .build();
        new Runner(opt).run();
    }

    @Benchmark
    public void bucket4j(Blackhole blackhole) {
        blackhole.consume(bucket4j.tryConsume(1));
    }

    @Benchmark
    public void queueLimiter(Blackhole blackhole) {
        blackhole.consume(queueLimiter.tryAcquire());
    }

    @Benchmark
    public void guava(Blackhole blackhole) {
        blackhole.consume(guava.tryAcquire(1));
    }

    @Benchmark
    public void arrayLimiter(Blackhole blackhole) {
        blackhole.consume(arrayLimiter.tryAcquire());
    }
}
