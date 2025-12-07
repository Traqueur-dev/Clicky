package fr.traqueur.jdafluent.awaiters;

import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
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

    protected final Awaiters awaiters;

    protected User fromUser;
    protected MessageChannel inChannel;
    protected Duration timeout = Duration.ofMinutes(1);
    protected Predicate<R> filter = r -> true;
    protected Consumer<R> onResponse;
    protected Runnable onTimeout;

    protected Awaiter(@NotNull Awaiters awaiters) {
        this.awaiters = awaiters;
    }

    /**
     * Only accept events from this user.
     */
    @NotNull
    public S from(@NotNull User user) {
        this.fromUser = user;
        return self();
    }

    /**
     * Only accept events in this channel.
     */
    @NotNull
    public S inChannel(@NotNull MessageChannel channel) {
        this.inChannel = channel;
        return self();
    }

    /**
     * Set the timeout duration.
     */
    @NotNull
    public S timeout(@NotNull Duration timeout) {
        this.timeout = timeout;
        return self();
    }

    /**
     * Additional filter for results.
     */
    @NotNull
    public S filter(@NotNull Predicate<R> filter) {
        this.filter = filter;
        return self();
    }

    /**
     * Handler when a matching event is received.
     */
    @NotNull
    public S onResponse(@NotNull Consumer<R> handler) {
        this.onResponse = handler;
        return self();
    }

    /**
     * Handler when timeout is reached.
     */
    @NotNull
    public S onTimeout(@NotNull Runnable handler) {
        this.onTimeout = handler;
        return self();
    }

    /**
     * Start waiting.
     */
    @SuppressWarnings("resource")
    public void start() {
        if (onResponse == null) {
            throw new IllegalStateException("onResponse handler is required");
        }

        AwaiterListener listener = new AwaiterListener();
        awaiters.jda().addEventListener(listener);

        ScheduledFuture<?> timeoutFuture = awaiters.scheduler().schedule(() -> {
            awaiters.jda().removeEventListener(listener);
            if (onTimeout != null) {
                onTimeout.run();
            }
        }, timeout.toMillis(), TimeUnit.MILLISECONDS);

        listener.setTimeoutFuture(timeoutFuture);
    }

    /**
     * Return this as the self type for fluent chaining.
     */
    @NotNull
    protected abstract S self();

    /**
     * Get the event class to listen for.
     */
    @NotNull
    protected abstract Class<E> getEventClass();

    /**
     * Extract the user from the event (for filtering).
     */
    @Nullable
    protected abstract User extractUser(@NotNull E event);

    /**
     * Extract the channel from the event (for filtering).
     */
    @Nullable
    protected abstract MessageChannel extractChannel(@NotNull E event);

    /**
     * Extract the result from the event.
     */
    @NotNull
    protected abstract R extractResult(@NotNull E event);

    /**
     * Check if the event should be ignored (e.g., bot messages).
     */
    protected boolean shouldIgnore(@NotNull E event) {
        return false;
    }

    /**
     * Called after a successful match, before the handler.
     * Can be used for cleanup like deleting messages.
     */
    protected void onMatch(@NotNull E event) {
        // Default: do nothing
    }

    private class AwaiterListener extends ListenerAdapter {

        private volatile ScheduledFuture<?> timeoutFuture;

        public void setTimeoutFuture(ScheduledFuture<?> future) {
            this.timeoutFuture = future;
        }

        @Override
        public void onGenericEvent(@NotNull GenericEvent event) {
            if (!getEventClass().isInstance(event)) {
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

            if (timeoutFuture != null) {
                timeoutFuture.cancel(false);
            }

            awaiters.jda().removeEventListener(this);

            onMatch(typedEvent);

            onResponse.accept(result);
        }
    }
}