package fr.traqueur.clicky.panels;

import fr.traqueur.clicky.InteractionContext;

import fr.traqueur.clicky.buttons.ButtonData;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Context passed to panel handlers when a button is clicked.
 * <p>
 * Provides convenient access to the button interaction event, the selected value,
 * and helper methods for common operations like replying and acknowledging.
 * <p>
 * Example usage:
 * <pre>{@code
 * panels.<Setting>choices("settings", ctx -> {
 *     Setting selected = ctx.value();
 *     User clicker = ctx.user();
 *
 *     ctx.reply("You selected: " + selected.name());
 * })
 * .codec(Setting::name, Setting::valueOf)
 * // ... add choices
 * .build();
 * }</pre>
 *
 * @param <T>     the type of value selected
 * @param event   the button interaction event that triggered this context
 * @param value   the typed value that was selected
 * @param rawData the raw button data containing all ID parts
 */
public record PanelContext<T>(@NotNull ButtonInteractionEvent event, @NotNull T value, @NotNull ButtonData rawData)
        implements InteractionContext<ButtonInteractionEvent> {

    /**
     * Get the channel where the button was clicked.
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