package com.scribble.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class TimerService {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
    private final Map<String, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();
    private final Map<String, Long> taskEndTimes = new ConcurrentHashMap<>();

    public void scheduleRepeating(String taskId, long periodMs, Runnable task) {
        cancel(taskId); // Ensure no duplicate tasks run under the same ID
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(task, periodMs, periodMs, TimeUnit.MILLISECONDS);
        tasks.put(taskId, future);
    }

    public void scheduleOnce(String taskId, long delayMs, Runnable task) {
        cancel(taskId);
        long endMs = System.currentTimeMillis() + delayMs;
        taskEndTimes.put(taskId, endMs);
        ScheduledFuture<?> future = scheduler.schedule(() -> {
            try {
                task.run();
            } finally {
                tasks.remove(taskId);
                taskEndTimes.remove(taskId);
            }
        }, delayMs, TimeUnit.MILLISECONDS);
        tasks.put(taskId, future);
    }

    public void cancel(String taskId) {
        ScheduledFuture<?> future = tasks.remove(taskId);
        if (future != null) {
            future.cancel(false);
        }
        taskEndTimes.remove(taskId);
    }

    public int getRemaining(String taskId) {
        Long endMs = taskEndTimes.get(taskId);
        if (endMs == null) return 0;
        long remaining = endMs - System.currentTimeMillis();
        return remaining > 0 ? (int)(remaining / 1000) : 0;
    }
}
