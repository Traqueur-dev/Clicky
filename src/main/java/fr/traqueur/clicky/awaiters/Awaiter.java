package fr.traqueur.clicky.awaiters;

import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import fr.traqueur.clicky.internal.Interactions;

import java.time.Duration;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Base class for all awaiters.
 *
 * @param <E> the event type to listen for
 * @param <R> the result type passed to the handler
 * @param <S> self type for fluent chaining
 */
public abstract class Awaiter<E extends GenericEvent, R, S extends Awaiter<E, R, S>> {

    /**
     * The awaiters factory containing JDA and scheduler.
     */
    protected final Awaiters awaiters;

    /**
     * The user to filter events from, or null for any user.
     */
    protected User fromUser;

    /**
     * The channel to filter events in, or null for any channel.
     */
    protected MessageChannel inChannel;

    /**
     * The timeout duration before the awaiter expires.
     */
    protected Duration timeout = Duration.ofMinutes(1);

    /**
     * Additional filter predicate for results.
     */
    protected Predicate<R> filter = r -> true;

    /**
     * Handler called when a matching event is received.
     */
    protected Consumer<R> onResponse;

    /**
     * Handler called when the timeout is reached.
     */
    protected Runnable onTimeout;

    private final AtomicBoolean started = new AtomicBoolean();

    /**
     * Creates a new awaiter.
     *
     * @param awaiters the awaiters factory
     */
    protected Awaiter(@NotNull Awaiters awaiters) {
        this.awaiters = awaiters;
    }

    /**
     * Only accept events from this user.
     *
     * @param user the user to filter events from
     * @return this awaiter for chaining
     */
    @NotNull
    public S from(@NotNull User user) {
        this.fromUser = user;
        return self();
    }

    /**
     * Only accept events in this channel.
     *
     * @param channel the channel to filter events in
     * @return this awaiter for chaining
     */
    @NotNull
    public S inChannel(@NotNull MessageChannel channel) {
        this.inChannel = channel;
        return self();
    }

    /**
     * Set the timeout duration.
     *
     * @param timeout the timeout duration
     * @return this awaiter for chaining
     */
    @NotNull
    public S timeout(@NotNull Duration timeout) {
        this.timeout = timeout;
        return self();
    }

    /**
     * Additional filter for results. Filters combine: every filter added must accept the result.
     *
     * @param filter the filter predicate to apply
     * @return this awaiter for chaining
     */
    @NotNull
    public S filter(@NotNull Predicate<R> filter) {
        this.filter = this.filter.and(filter);
        return self();
    }

    /**
     * Handler when a matching event is received.
     *
     * @param handler the handler to call with the result
     * @return this awaiter for chaining
     */
    @NotNull
    public S onResponse(@NotNull Consumer<R> handler) {
        this.onResponse = handler;
        return self();
    }

    /**
     * Handler when timeout is reached.
     *
     * @param handler the handler to call on timeout
     * @return this awaiter for chaining
     */
    @NotNull
    public S onTimeout(@NotNull Runnable handler) {
        this.onTimeout = handler;
        return self();
    }

    /**
     * Start waiting.
     * <p>
     * Exactly one of {@code onResponse} and {@code onTimeout} runs. Exceptions thrown by either are logged.
     *
     * @throws IllegalStateException if {@code onResponse} is missing, if this awaiter was already started,
     *                               or if the {@link Awaiters} has been shut down
     */
    public void start() {
        if (onResponse == null) {
            throw new IllegalStateException("onResponse handler is required");
        }
        if (!started.compareAndSet(false, true)) {
            throw new IllegalStateException("This awaiter was already started");
        }

        AwaiterListener listener = new AwaiterListener();
        try {
            // Schedule the timeout before listening, so a match can always cancel it.
            listener.timeoutFuture = awaiters.scheduler()
                    .schedule(listener::expire, timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            throw new IllegalStateException("Awaiters has been shut down", e);
        }
        awaiters.track(listener);
    }

    /**
     * Return this as the self type for fluent chaining.
     *
     * @return this awaiter cast to the self type
     */
    @NotNull
    protected abstract S self();

    /**
     * Get the event class to listen for.
     *
     * @return the event class
     */
    @NotNull
    protected abstract Class<E> getEventClass();

    /**
     * Extract the user from the event (for filtering).
     *
     * @param event the event to extract from
     * @return the user, or null if not applicable
     */
    @Nullable
    protected abstract User extractUser(@NotNull E event);

    /**
     * Extract the channel from the event (for filtering).
     *
     * @param event the event to extract from
     * @return the channel, or null if not applicable
     */
    @Nullable
    protected abstract MessageChannel extractChannel(@NotNull E event);

    /**
     * Extract the result from the event.
     *
     * @param event the event to extract from
     * @return the extracted result
     */
    @NotNull
    protected abstract R extractResult(@NotNull E event);

    /**
     * Check if the event should be ignored (e.g., bot messages).
     *
     * @param event the event to check
     * @return true if the event should be ignored
     */
    protected boolean shouldIgnore(@NotNull E event) {
        return false;
    }

    /**
     * Called after a successful match, once {@code onResponse} has run.
     * Can be used for cleanup like deleting messages or disabling components.
     *
     * @param event the matched event
     */
    protected void onMatch(@NotNull E event) {
        // Default: do nothing
    }

    private class AwaiterListener extends ListenerAdapter {

        private final AtomicBoolean done = new AtomicBoolean();
        private volatile ScheduledFuture<?> timeoutFuture;

        void expire() {
            if (!done.compareAndSet(false, true)) {
                return;
            }
            awaiters.untrack(this);
            if (onTimeout != null) {
                try {
                    onTimeout.run();
                } catch (RuntimeException e) {
                    Interactions.logCallbackError("Awaiter onTimeout", e);
                }
            }
        }

        @Override
        public void onGenericEvent(@NotNull GenericEvent event) {
            if (done.get() || !getEventClass().isInstance(event)) {
                return;
            }

            E typedEvent = getEventClass().cast(event);

            if (shouldIgnore(typedEvent)) {
                return;
            }

            User eventUser = extractUser(typedEvent);
            if (fromUser != null && (eventUser == null || !eventUser.equals(fromUser))) {
                return;
            }

            MessageChannel eventChannel = extractChannel(typedEvent);
            if (inChannel != null && (eventChannel == null || !eventChannel.equals(inChannel))) {
                return;
            }

            R result = extractResult(typedEvent);
            if (!filter.test(result)) {
                return;
            }

            if (!done.compareAndSet(false, true)) {
                return;
            }
            timeoutFuture.cancel(false);
            awaiters.untrack(this);

            try {
                onResponse.accept(result);
            } catch (RuntimeException e) {
                Interactions.logCallbackError("Awaiter onResponse", e);
            }
            onMatch(typedEvent);
        }
    }
}
