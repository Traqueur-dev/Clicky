package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Context passed to modal handlers.
 */
public record ModalContext(
        @NotNull ModalInteractionEvent event,
        @NotNull ModalData data
) {

    /**
     * Get a required field value.
     */
    @NotNull
    public String get(@NotNull String fieldId) {
        return data.get(fieldId);
    }

    /**
     * Get an optional field value.
     */
    @NotNull
    public java.util.Optional<String> getOptional(@NotNull String fieldId) {
        return data.getOptional(fieldId);
    }

    /**
     * Get field value with default.
     */
    @NotNull
    public String getOrDefault(@NotNull String fieldId, @NotNull String defaultValue) {
        return data.getOrDefault(fieldId, defaultValue);
    }

    /**
     * Get field as integer.
     */
    public int getInt(@NotNull String fieldId) {
        return data.getInt(fieldId);
    }

    // Raccourcis event

    @NotNull
    public User user() {
        return event.getUser();
    }

    @Nullable
    public Member member() {
        return event.getMember();
    }

    @Nullable
    public Guild guild() {
        return event.getGuild();
    }

    @NotNull
    public MessageChannelUnion channel() {
        return event.getChannel();
    }

    /**
     * Reply ephemerally.
     */
    public void reply(@NotNull String message) {
        event.reply(message).setEphemeral(true).queue();
    }

    /**
     * Reply with ephemeral option.
     */
    public void reply(@NotNull String message, boolean ephemeral) {
        event.reply(message).setEphemeral(ephemeral).queue();
    }

    /**
     * Acknowledge silently.
     */
    public void acknowledge() {
        event.deferEdit().queue();
    }
}