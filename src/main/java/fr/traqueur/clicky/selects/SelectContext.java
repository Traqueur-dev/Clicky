package fr.traqueur.clicky.selects;

import fr.traqueur.clicky.InteractionContext;

import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import org.jetbrains.annotations.NotNull;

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
) implements InteractionContext<StringSelectInteractionEvent> {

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
     * Acknowledge the interaction silently without sending a response.
     * <p>
     * This defers the interaction edit, preventing the "interaction failed" error
     * while allowing you to edit the message later.
     */
    @Override
    public void acknowledge() {
        event.deferEdit().queue();
    }
}