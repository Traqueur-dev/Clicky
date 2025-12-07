package fr.traqueur.jdafluent.awaiters;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Awaiter for button interactions.
 */
public class ButtonAwaiter extends Awaiter<ButtonInteractionEvent, ButtonInteractionEvent, ButtonAwaiter> {

    private Message onMessage;
    private String buttonId;
    private boolean disableOnClick = false;
    private boolean disableAllOnClick = false;

    public ButtonAwaiter(@NotNull Awaiters awaiters) {
        super(awaiters);
    }

    /**
     * Only accept clicks on buttons attached to this message.
     */
    @NotNull
    public ButtonAwaiter onMessage(@NotNull Message message) {
        this.onMessage = message;
        return this;
    }

    /**
     * Only accept clicks on a specific button ID.
     */
    @NotNull
    public ButtonAwaiter withId(@NotNull String buttonId) {
        this.buttonId = buttonId;
        return this;
    }

    /**
     * Disable the clicked button after click.
     */
    @NotNull
    public ButtonAwaiter disableOnClick() {
        this.disableOnClick = true;
        return this;
    }

    /**
     * Disable all buttons on the message after click.
     */
    @NotNull
    public ButtonAwaiter disableAllOnClick() {
        this.disableAllOnClick = true;
        return this;
    }

    @Override
    @NotNull
    protected ButtonAwaiter self() {
        return this;
    }

    @Override
    @NotNull
    protected Class<ButtonInteractionEvent> getEventClass() {
        return ButtonInteractionEvent.class;
    }

    @Override
    @Nullable
    protected User extractUser(@NotNull ButtonInteractionEvent event) {
        return event.getUser();
    }

    @Override
    @Nullable
    protected MessageChannel extractChannel(@NotNull ButtonInteractionEvent event) {
        return event.getChannel();
    }

    @Override
    @NotNull
    protected ButtonInteractionEvent extractResult(@NotNull ButtonInteractionEvent event) {
        return event;
    }

    @Override
    protected boolean shouldIgnore(@NotNull ButtonInteractionEvent event) {
        if (onMessage != null && event.getMessageIdLong() != onMessage.getIdLong()) {
            return true;
        }

        if (buttonId != null && !event.getComponentId().equals(buttonId)) {
            return true;
        }

        return false;
    }

    @Override
    protected void onMatch(@NotNull ButtonInteractionEvent event) {
        if (disableAllOnClick) {
            event.editComponents(
                    event.getMessage().getComponents().stream()
                            .filter(c -> c.getType() == Component.Type.ACTION_ROW)
                            .map(c -> c.asActionRow().asDisabled())
                            .toList()
            ).queue(v -> {}, e -> {});
        } else if (disableOnClick) {
            event.editButton(event.getButton().asDisabled()).queue(v -> {}, e -> {});
        }
    }
}