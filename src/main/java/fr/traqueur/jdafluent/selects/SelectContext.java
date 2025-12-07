package fr.traqueur.jdafluent.selects;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Context passed to select menu handlers.
 *
 * @param <T> the type of values selected
 */
public record SelectContext<T>(
        @NotNull StringSelectInteractionEvent event,
        @NotNull List<T> values
) {

    /**
     * Get the first (or only) selected value.
     */
    @NotNull
    public T value() {
        if (values.isEmpty()) {
            throw new IllegalStateException("No value selected");
        }
        return values.getFirst();
    }

    /**
     * Check if multiple values were selected.
     */
    public boolean isMultiple() {
        return values.size() > 1;
    }

    /**
     * Get the number of selected values.
     */
    public int count() {
        return values.size();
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