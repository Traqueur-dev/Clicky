package fr.traqueur.clicky;

import org.jetbrains.annotations.NotNull;

/**
 * Ephemeral messages Clicky sends on its own when an interaction cannot be handled.
 * <p>
 * Discord shows "This interaction failed" when a bot does not answer within three seconds, so Clicky
 * always answers: with {@link #expired()} when a component no longer has a handler (expired one-shot,
 * bot restarted without re-registering, unknown ID), and with {@link #error()} when a handler throws.
 * <pre>{@code
 * clicky.messages(new InteractionMessages("Ce bouton a expiré.", "Une erreur est survenue."));
 * }</pre>
 *
 * @param expired sent when the component has no active handler
 * @param error   sent when the handler throws an exception
 */
public record InteractionMessages(@NotNull String expired, @NotNull String error) {

    /**
     * Validates both messages.
     *
     * @param expired sent when the component has no active handler
     * @param error   sent when the handler throws an exception
     * @throws IllegalArgumentException if a message is blank
     */
    public InteractionMessages {
        if (expired.isBlank() || error.isBlank()) {
            throw new IllegalArgumentException("Interaction messages must not be blank");
        }
    }

    /**
     * The default English messages.
     *
     * @return the default messages
     */
    @NotNull
    public static InteractionMessages defaults() {
        return new InteractionMessages(
                "This interaction has expired.",
                "Something went wrong while handling this interaction."
        );
    }
}
