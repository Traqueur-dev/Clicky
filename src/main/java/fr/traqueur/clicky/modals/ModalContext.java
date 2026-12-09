package fr.traqueur.clicky.modals;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Context passed to modal handlers.
 *
 * @param event the modal interaction event
 * @param data the modal data containing field values
 */
public record ModalContext(
        @NotNull ModalInteractionEvent event,
        @NotNull ModalData data
) {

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
    public java.util.Optional<String> getOptional(@NotNull String fieldId) {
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

    // Raccourcis event

    /**
     * Get the user who submitted the modal.
     *
     * @return the user
     */
    @NotNull
    public User user() {
        return event.getUser();
    }

    /**
     * Get the member who submitted the modal, if in a guild.
     *
     * @return the member, or null if in a private channel
     */
    @Nullable
    public Member member() {
        return event.getMember();
    }

    /**
     * Get the guild where the modal was submitted, if applicable.
     *
     * @return the guild, or null if in a private channel
     */
    @Nullable
    public Guild guild() {
        return event.getGuild();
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
     * Reply ephemerally.
     *
     * @param message the message to send
     */
    public void reply(@NotNull String message) {
        event.reply(message).setEphemeral(true).queue();
    }

    /**
     * Reply with ephemeral option.
     *
     * @param message the message to send
     * @param ephemeral true to make the reply visible only to the user
     */
    public void reply(@NotNull String message, boolean ephemeral) {
        event.reply(message).setEphemeral(ephemeral).queue();
    }

    /**
     * Acknowledge silently.
     * <p>
     * A modal opened from a component is acknowledged by deferring the edit of that message; a modal
     * opened from a slash command has no message, so it is acknowledged with an ephemeral deferred reply.
     */
    public void acknowledge() {
        if (event.getMessage() != null) {
            event.deferEdit().queue();
        } else {
            event.deferReply(true).queue();
        }
    }
}