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
 * Context passed to select menu handlers when options are selected.
 * <p>
 * Provides convenient access to the select interaction event, the selected values,
 * and helper methods for common operations like replying and acknowledging.
 * Supports both single and multi-select menus.
 * <p>
 * Example usage:
 * <pre>{@code
 * selects.create("roles", ctx -> {
 *     if (ctx.isMultiple()) {
 *         ctx.reply("You selected: " + ctx.values());
 *     } else {
 *         ctx.reply("You selected: " + ctx.value());
 *     }
 * })
 * .option("Member", Role.MEMBER)
 * .option("Moderator", Role.MODERATOR)
 * .build();
 * }</pre>
 *
 * @param <T>    the type of values selected
 * @param event  the select interaction event that triggered this context
 * @param values the list of typed values that were selected
 */
public record SelectContext<T>(
        @NotNull StringSelectInteractionEvent event,
        @NotNull List<T> values
) {

    /**
     * Get the first (or only) selected value.
     * <p>
     * Use this for single-select menus where only one option can be selected.
     *
     * @return the first selected value
     * @throws IllegalStateException if no values were selected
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
     *
     * @return true if more than one value was selected
     */
    public boolean isMultiple() {
        return values.size() > 1;
    }

    /**
     * Get the number of selected values.
     *
     * @return the count of selected values
     */
    public int count() {
        return values.size();
    }

    // Event shortcuts

    /**
     * Get the user who made the selection.
     *
     * @return the user who interacted with the select menu
     */
    @NotNull
    public User user() {
        return event.getUser();
    }

    /**
     * Get the member who made the selection, if in a guild.
     *
     * @return the member who interacted, or null if in a private channel
     */
    @Nullable
    public Member member() {
        return event.getMember();
    }

    /**
     * Get the guild where the selection was made, if applicable.
     *
     * @return the guild, or null if in a private channel
     */
    @Nullable
    public Guild guild() {
        return event.getGuild();
    }

    /**
     * Get the channel where the selection was made.
     *
     * @return the message channel
     */
    @NotNull
    public MessageChannelUnion channel() {
        return event.getChannel();
    }

    /**
     * Reply ephemerally (only visible to the user who selected).
     *
     * @param message the message to send
     */
    public void reply(@NotNull String message) {
        event.reply(message).setEphemeral(true).queue();
    }

    /**
     * Reply with ephemeral option.
     *
     * @param message   the message to send
     * @param ephemeral true to make the reply visible only to the user, false to make it public
     */
    public void reply(@NotNull String message, boolean ephemeral) {
        event.reply(message).setEphemeral(ephemeral).queue();
    }

    /**
     * Acknowledge the interaction silently without sending a response.
     * <p>
     * This defers the interaction edit, preventing the "interaction failed" error
     * while allowing you to edit the message later.
     */
    public void acknowledge() {
        event.deferEdit().queue();
    }
}