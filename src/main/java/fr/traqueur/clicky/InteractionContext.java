package fr.traqueur.clicky;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shortcuts shared by every handler context (panels, select menus, modals).
 *
 * @param <E> the interaction event type
 */
public interface InteractionContext<E extends IReplyCallback> {

    /**
     * The interaction event that triggered the handler.
     *
     * @return the event
     */
    @NotNull
    E event();

    /**
     * The user who interacted.
     *
     * @return the user
     */
    @NotNull
    default User user() {
        return event().getUser();
    }

    /**
     * The member who interacted, if in a guild.
     *
     * @return the member, or null in a private channel
     */
    @Nullable
    default Member member() {
        return event().getMember();
    }

    /**
     * The guild of the interaction, if any.
     *
     * @return the guild, or null in a private channel
     */
    @Nullable
    default Guild guild() {
        return event().getGuild();
    }

    /**
     * Reply ephemerally (only visible to the user).
     *
     * @param message the message to send
     */
    default void reply(@NotNull String message) {
        reply(message, true);
    }

    /**
     * Reply, choosing whether the reply is ephemeral.
     *
     * @param message   the message to send
     * @param ephemeral true to make the reply visible only to the user
     */
    default void reply(@NotNull String message, boolean ephemeral) {
        event().reply(message).setEphemeral(ephemeral).queue();
    }

    /**
     * Acknowledge the interaction without sending a visible response.
     */
    void acknowledge();
}
