package fr.traqueur.clicky.awaiters;

import net.dv8tion.jda.api.JDA;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Factory for creating awaiters.
 * <p>
 * Keeps track of the awaiters that are still waiting, so {@link #shutdown()} can unregister them from JDA.
 */
public class Awaiters {

    private final JDA jda;
    private final ScheduledExecutorService scheduler;
    private final boolean ownsScheduler;
    private final Set<Object> pending = ConcurrentHashMap.newKeySet();

    /**
     * Creates an Awaiters instance with a default daemon scheduler.
     *
     * @param jda the JDA instance for event listening
     */
    public Awaiters(@NotNull JDA jda) {
        this(jda, Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "clicky-awaiter");
            t.setDaemon(true);
            return t;
        }), true);
    }

    /**
     * Creates an Awaiters instance with a custom scheduler.
     * <p>
     * The scheduler belongs to the caller: {@link #shutdown()} does not shut it down.
     *
     * @param jda       the JDA instance for event listening
     * @param scheduler the executor service for scheduling timeouts
     */
    public Awaiters(@NotNull JDA jda, @NotNull ScheduledExecutorService scheduler) {
        this(jda, scheduler, false);
    }

    private Awaiters(JDA jda, ScheduledExecutorService scheduler, boolean ownsScheduler) {
        this.jda = jda;
        this.scheduler = scheduler;
        this.ownsScheduler = ownsScheduler;
    }

    /**
     * Create a message awaiter.
     *
     * @return a new message awaiter instance
     */
    @NotNull
    public MessageAwaiter message() {
        return new MessageAwaiter(this);
    }

    /**
     * Create a button awaiter.
     *
     * @return a new button awaiter instance
     */
    @NotNull
    public ButtonAwaiter button() {
        return new ButtonAwaiter(this);
    }

    /**
     * Create a select menu awaiter.
     *
     * @return a new select menu awaiter instance
     */
    @NotNull
    public SelectAwaiter select() {
        return new SelectAwaiter(this);
    }

    /**
     * Gets the JDA instance for event listening.
     *
     * @return the JDA instance
     */
    @NotNull
    public JDA jda() {
        return jda;
    }

    /**
     * Gets the executor service for scheduling timeouts.
     *
     * @return the scheduled executor service
     */
    @NotNull
    public ScheduledExecutorService scheduler() {
        return scheduler;
    }

    /**
     * Number of awaiters still waiting for an event.
     *
     * @return the pending count
     */
    public int pendingCount() {
        return pending.size();
    }

    /**
     * Unregister every pending awaiter from JDA (their callbacks will not run) and, if this instance
     * created its own scheduler, shut it down.
     */
    public void shutdown() {
        for (Object listener : pending) {
            jda.removeEventListener(listener);
        }
        pending.clear();
        if (ownsScheduler) {
            scheduler.shutdownNow();
        }
    }

    void track(@NotNull Object listener) {
        pending.add(listener);
        jda.addEventListener(listener);
    }

    void untrack(@NotNull Object listener) {
        pending.remove(listener);
        jda.removeEventListener(listener);
    }
}
