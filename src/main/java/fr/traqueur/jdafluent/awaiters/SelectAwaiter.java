package fr.traqueur.jdafluent.awaiters;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Awaiter for select menu interactions.
 */
public class SelectAwaiter extends Awaiter<StringSelectInteractionEvent, StringSelectInteractionEvent, SelectAwaiter> {

    private Message onMessage;
    private String menuId;
    private boolean disableOnSelect = false;

    public SelectAwaiter(@NotNull Awaiters awaiters) {
        super(awaiters);
    }

    /**
     * Only accept selections on menus attached to this message.
     */
    @NotNull
    public SelectAwaiter onMessage(@NotNull Message message) {
        this.onMessage = message;
        return this;
    }

    /**
     * Only accept selections on a specific menu ID.
     */
    @NotNull
    public SelectAwaiter withId(@NotNull String menuId) {
        this.menuId = menuId;
        return this;
    }

    /**
     * Disable all components on the message after selection.
     */
    @NotNull
    public SelectAwaiter disableOnSelect() {
        this.disableOnSelect = true;
        return this;
    }

    @Override
    @NotNull
    protected SelectAwaiter self() {
        return this;
    }

    @Override
    @NotNull
    protected Class<StringSelectInteractionEvent> getEventClass() {
        return StringSelectInteractionEvent.class;
    }

    @Override
    @Nullable
    protected User extractUser(@NotNull StringSelectInteractionEvent event) {
        return event.getUser();
    }

    @Override
    @Nullable
    protected MessageChannel extractChannel(@NotNull StringSelectInteractionEvent event) {
        return event.getChannel();
    }

    @Override
    @NotNull
    protected StringSelectInteractionEvent extractResult(@NotNull StringSelectInteractionEvent event) {
        return event;
    }

    @Override
    protected boolean shouldIgnore(@NotNull StringSelectInteractionEvent event) {
        if (onMessage != null && event.getMessageIdLong() != onMessage.getIdLong()) {
            return true;
        }

        if (menuId != null && !event.getComponentId().equals(menuId)) {
            return true;
        }

        return false;
    }

    @Override
    protected void onMatch(@NotNull StringSelectInteractionEvent event) {
        if (disableOnSelect) {
            event.editComponents(
                event.getMessage().getComponents().stream()
                    .filter(c -> c.getType() == Component.Type.ACTION_ROW)
                    .map(c -> c.asActionRow().asDisabled())
                    .toList()
            ).queue(v -> {}, e -> {});
        }
    }
}