package tech.grove.rate_limit;

public class ArrayQueue implements QueueLimiter.Queue {

    private final long[] data;

    private int head = 0;
    private int size = 0;

    public ArrayQueue(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be greater then zero");
        }

        this.data = new long[capacity];
    }

    //<editor-fold desc="Unit test seams">
    long[] data() {
        return data;
    }

    int head() {
        return head;
    }

    int size() {
        return size;
    }
    //</editor-fold>

    @Override
    public void trimTo(long minTimestamp) {
        while (size > 0 && data[head] < minTimestamp) {
            head = ++head % data.length;
            size--;
        }
    }

    @Override
    public boolean tryEnqueue(long timestamp) {
        if (size < data.length) {
            data[(head + size++) % data.length] = timestamp;
            return true;
        } else {
            return false;
        }
    }
}
