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
 * Context passed to panel handlers.
 *
 * @param <T> the type of value selected
 */
public record PanelContext<T>(ButtonInteractionEvent event, T value, ButtonData rawData) {

    // Raccourcis utiles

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
     * Acknowledge the interaction silently.
     */
    public void acknowledge() {
        event.deferEdit().queue();
    }
}