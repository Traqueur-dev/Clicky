package fr.traqueur.jdafluent.awaiters;

import net.dv8tion.jda.api.JDA;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Factory for creating awaiters.
 *
 * @param jda the JDA instance for event listening
 * @param scheduler the executor service for scheduling timeouts
 */
public record Awaiters(JDA jda, ScheduledExecutorService scheduler) {

    /**
     * Creates an Awaiters instance with a default daemon scheduler.
     *
     * @param jda the JDA instance for event listening
     */
    public Awaiters(@NotNull JDA jda) {
        this(jda, Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "jda-fluent-awaiter");
            t.setDaemon(true);
            return t;
        }));
    }

    /**
     * Creates an Awaiters instance with custom JDA and scheduler.
     *
     * @param jda the JDA instance for event listening
     * @param scheduler the executor service for scheduling timeouts
     */
    public Awaiters(@NotNull JDA jda, @NotNull ScheduledExecutorService scheduler) {
        this.jda = jda;
        this.scheduler = scheduler;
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
    @Override
    @NotNull
    public JDA jda() {
        return jda;
    }

    /**
     * Gets the executor service for scheduling timeouts.
     *
     * @return the scheduled executor service
     */
    @Override
    @NotNull
    public ScheduledExecutorService scheduler() {
        return scheduler;
    }

    /**
     * Shutdown the scheduler.
     */
    public void shutdown() {
        scheduler.shutdown();
    }
}