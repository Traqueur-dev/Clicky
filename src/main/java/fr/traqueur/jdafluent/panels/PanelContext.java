package fr.traqueur.jdafluent.panels;

import fr.traqueur.jdafluent.buttons.ButtonData;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Context passed to panel handlers when a button is clicked.
 * <p>
 * Provides convenient access to the button interaction event, the selected value,
 * and helper methods for common operations like replying and acknowledging.
 * <p>
 * Example usage:
 * <pre>{@code
 * panels.create("settings", ctx -> {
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
public record PanelContext<T>(ButtonInteractionEvent event, T value, ButtonData rawData) {

    // Useful shortcuts

    /**
     * Get the user who clicked the button.
     *
     * @return the user who interacted with the button
     */
    @NotNull
    public User user() {
        return event.getUser();
    }

    /**
     * Get the member who clicked the button, if in a guild.
     *
     * @return the member who interacted, or null if in a private channel
     */
    @Nullable
    public Member member() {
        return event.getMember();
    }

    /**
     * Get the guild where the button was clicked, if applicable.
     *
     * @return the guild, or null if in a private channel
     */
    @Nullable
    public Guild guild() {
        return event.getGuild();
    }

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
     * Reply ephemerally (only visible to the user who clicked).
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