package fr.traqueur.clicky.modals;

import fr.traqueur.clicky.InteractionContext;

import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Context passed to modal handlers.
 *
 * @param event the modal interaction event
 * @param data the modal data containing field values
 */
public record ModalContext(
        @NotNull ModalInteractionEvent event,
        @NotNull ModalData data
) implements InteractionContext<ModalInteractionEvent> {

    /**
     * Get a required field value.
     *
     * @param fieldId the field identifier
     * @return the field value
     * @throws IllegalArgumentException if field does not exist
     */
    @NotNull
    public String get(@NotNull String fieldId) {
        return data.get(fieldId);
    }

    /**
     * Get an optional field value.
     *
     * @param fieldId the field identifier
     * @return an Optional containing the field value, or empty if not found
     */
    @NotNull
    public Optional<String> getOptional(@NotNull String fieldId) {
        return data.getOptional(fieldId);
    }

    /**
     * Get field value with default.
     *
     * @param fieldId the field identifier
     * @param defaultValue the value to return if field is not found
     * @return the field value or the default value
     */
    @NotNull
    public String getOrDefault(@NotNull String fieldId, @NotNull String defaultValue) {
        return data.getOrDefault(fieldId, defaultValue);
    }

    /**
     * Get field as integer.
     *
     * @param fieldId the field identifier
     * @return the field value parsed as an integer
     * @throws NumberFormatException if the value cannot be parsed as an integer
     */
    public int getInt(@NotNull String fieldId) {
        return data.getInt(fieldId);
    }

    /**
     * Get the channel where the modal was submitted.
     *
     * @return the message channel
     */
    @NotNull
    public MessageChannelUnion channel() {
        return event.getChannel();
    }

    /**
     * Acknowledge silently.
     * <p>
     * A modal opened from a component is acknowledged by deferring the edit of that message; a modal
     * opened from a slash command has no message, so it is acknowledged with an ephemeral deferred reply.
     */
    @Override
    public void acknowledge() {
        if (event.getMessage() != null) {
            event.deferEdit().queue();
        } else {
            event.deferReply(true).queue();
        }
    }
}