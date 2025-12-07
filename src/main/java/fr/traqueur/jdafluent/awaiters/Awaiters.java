package fr.traqueur.jdafluent.awaiters;

import net.dv8tion.jda.api.JDA;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Factory for creating awaiters.
 */
public record Awaiters(JDA jda, ScheduledExecutorService scheduler) {

    public Awaiters(@NotNull JDA jda) {
        this(jda, Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "jda-fluent-awaiter");
            t.setDaemon(true);
            return t;
        }));
    }

    public Awaiters(@NotNull JDA jda, @NotNull ScheduledExecutorService scheduler) {
        this.jda = jda;
        this.scheduler = scheduler;
    }

    /**
     * Create a message awaiter.
     */
    @NotNull
    public MessageAwaiter message() {
        return new MessageAwaiter(this);
    }

    /**
     * Create a button awaiter.
     */
    @NotNull
    public ButtonAwaiter button() {
        return new ButtonAwaiter(this);
    }

    /**
     * Create a select menu awaiter.
     */
    @NotNull
    public SelectAwaiter select() {
        return new SelectAwaiter(this);
    }

    @Override
    @NotNull
    public JDA jda() {
        return jda;
    }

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