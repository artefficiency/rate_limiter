package tech.grove.rate_limit;

import java.util.LinkedList;
import java.util.Queue;

public class ListQueue implements QueueLimiter.Queue {

    private final int         capacity;
    private final Queue<Long> queue = new LinkedList<>();

    public ListQueue(int capacity) {
        this.capacity = capacity;
    }

    //<editor-fold desc="Unit test seams">
    Queue<Long> queue() {
        return queue;
    }
    //</editor-fold>

    @Override
    public void trimTo(long minTimestamp) {
        while (!queue.isEmpty() && queue.peek() < minTimestamp) {
            queue.poll();
        }
    }

    @Override
    public boolean tryEnqueue(long timestamp) {
        if (queue.size() < capacity) {
            queue.add(timestamp);
            return true;
        } else {
            return false;
        }
    }
}
