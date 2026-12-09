package fr.traqueur.clicky.internal;

import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

/**
 * Internal helpers shared by the registries. Not part of the public API.
 */
@ApiStatus.Internal
public final class Interactions {

    private static final Logger LOG = LoggerFactory.getLogger("Clicky");

    private Interactions() {
    }

    /**
     * Run a user handler. If it throws, log the error and answer the interaction so the user does not
     * see "This interaction failed".
     *
     * @param event        the interaction being handled
     * @param what         a short description for the log, e.g. {@code "button handler 'buy'"}
     * @param errorMessage the ephemeral message sent if the handler throws
     * @param action       the handler to run
     */
    public static void run(@NotNull IReplyCallback event, @NotNull String what,
                           @NotNull String errorMessage, @NotNull Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            LOG.error("{} threw an exception", what, e);
            replyEphemeral(event, errorMessage);
        }
    }

    /**
     * Reply ephemerally, unless the interaction was already acknowledged.
     *
     * @param event   the interaction
     * @param message the message to send
     */
    public static void replyEphemeral(@NotNull IReplyCallback event, @NotNull String message) {
        if (event.isAcknowledged()) {
            return;
        }
        event.reply(message).setEphemeral(true).queue(null, failure("ephemeral reply"));
    }

    /**
     * A REST failure callback that logs instead of swallowing the error.
     *
     * @param what a short description of the request
     * @return a failure consumer for {@code queue(success, failure)}
     */
    @NotNull
    public static Consumer<Throwable> failure(@NotNull String what) {
        return error -> LOG.warn("Clicky: {} failed: {}", what, error.toString());
    }

    /**
     * Log an exception thrown by a user callback that has no interaction to answer (e.g. a timeout handler).
     *
     * @param what  a short description of the callback
     * @param error the exception
     */
    public static void logCallbackError(@NotNull String what, @NotNull Throwable error) {
        LOG.error("{} threw an exception", what, error);
    }

    /**
     * Log that a registration replaced an existing handler with the same ID.
     *
     * @param kind the registry kind, e.g. {@code "button"}
     * @param id   the replaced ID
     */
    public static void warnReplaced(@NotNull String kind, @NotNull String id) {
        LOG.warn("Clicky: {} handler '{}' was replaced by a new registration", kind, id);
    }
}
