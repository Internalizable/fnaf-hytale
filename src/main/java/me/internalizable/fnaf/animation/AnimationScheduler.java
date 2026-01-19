package me.internalizable.fnaf.animation;

import javax.annotation.Nonnull;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages scheduled animation tasks with proper lifecycle management.
 * Each scheduler runs on its own thread to avoid blocking and interference.
 */
public final class AnimationScheduler {

    private final String name;
    private final ScheduledExecutorService executor;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private ScheduledFuture<?> scheduledTask;

    /**
     * Creates a new animation scheduler.
     *
     * @param name a descriptive name for this scheduler (used in thread naming and logging)
     */
    public AnimationScheduler(@Nonnull String name) {
        this.name = name;
        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "FNAF-" + name + "-Animator");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Starts the animation scheduler with the given task and interval.
     *
     * @param task the animation task to run
     * @param intervalMs the interval between runs in milliseconds
     */
    public void start(@Nonnull Runnable task, long intervalMs) {
        if (running.compareAndSet(false, true)) {
            scheduledTask = executor.scheduleAtFixedRate(
                wrapTask(task),
                0L,
                intervalMs,
                TimeUnit.MILLISECONDS
            );
            System.out.println("[FNAF] " + name + " animation scheduler started (interval: " + intervalMs + "ms)");
        }
    }

    /**
     * Stops the animation scheduler. The scheduler can be restarted after stopping.
     */
    public void stop() {
        if (running.compareAndSet(true, false)) {
            if (scheduledTask != null) {
                scheduledTask.cancel(false);
                scheduledTask = null;
            }
            System.out.println("[FNAF] " + name + " animation scheduler stopped");
        }
    }

    /**
     * Shuts down the animation scheduler permanently.
     * The scheduler cannot be restarted after shutdown.
     */
    public void shutdown() {
        stop();
        executor.shutdownNow();
        System.out.println("[FNAF] " + name + " animation scheduler shut down");
    }

    /**
     * @return true if the scheduler is currently running
     */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * @return the name of this scheduler
     */
    public String getName() {
        return name;
    }

    private Runnable wrapTask(Runnable task) {
        return () -> {
            try {
                if (running.get()) {
                    task.run();
                }
            } catch (Exception e) {
                System.err.println("[FNAF] Error in " + name + " animation: " + e.getMessage());
                e.printStackTrace();
                // Don't stop the scheduler on error - let it continue trying
            }
        };
    }
}

