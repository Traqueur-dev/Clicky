package fr.traqueur.clicky.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * A group of linked buttons where clicking one invalidates all others.
 * <p>
 * This is useful for creating mutually exclusive choices where only
 * one button should be clickable, and clicking any button disables
 * the entire group. Commonly used for confirmation dialogs and
 * one-time selections.
 */
public class OneShotGroup {

    /**
     * Message shown by {@link #cancel(String)} when no custom message is given.
     */
    public static final String DEFAULT_CANCELLED_MESSAGE = "Cancelled.";

    private final Buttons buttons;
    private final Duration timeout;
    private final Set<String> ids = ConcurrentHashMap.newKeySet();
    private final AtomicBoolean used = new AtomicBoolean();

    /**
     * Creates a new one-shot button group.
     *
     * @param buttons the button registry to use
     * @param timeout how long before buttons expire
     */
    public OneShotGroup(@NotNull Buttons buttons, @NotNull Duration timeout) {
        this.buttons = buttons;
        this.timeout = timeout;
    }

    /**
     * Add a button to the group.
     *
     * @param style   the button style
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button
     */
    @NotNull
    public Button add(@NotNull ButtonStyle style, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return Button.of(style, register(handler), label);
    }

    /**
     * Add a button with emoji to the group.
     *
     * @param style   the button style
     * @param emoji   the emoji to display: a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button
     */
    @NotNull
    public Button add(@NotNull ButtonStyle style, @NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return Button.of(style, register(handler), label, Emoji.fromFormatted(emoji));
    }

    private String register(Consumer<ButtonInteractionEvent> handler) {
        String id = UUID.randomUUID().toString();
        ids.add(id);
        // The first click wins: it claims the group, then the whole group is invalidated.
        buttons.registerExpiring(id, handler, timeout, () -> {
            if (!used.compareAndSet(false, true)) {
                return false;
            }
            buttons.removeAll(ids);
            return true;
        });
        return id;
    }

    // Shortcuts

    /**
     * Add a primary-styled button to the group.
     *
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with PRIMARY style
     */
    @NotNull
    public Button primary(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.PRIMARY, label, handler);
    }

    /**
     * Add a secondary-styled button to the group.
     *
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with SECONDARY style
     */
    @NotNull
    public Button secondary(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SECONDARY, label, handler);
    }

    /**
     * Add a success-styled button to the group.
     *
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with SUCCESS style
     */
    @NotNull
    public Button success(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SUCCESS, label, handler);
    }

    /**
     * Add a danger-styled button to the group.
     *
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with DANGER style
     */
    @NotNull
    public Button danger(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.DANGER, label, handler);
    }

    // Shortcuts with emoji

    /**
     * Add a primary-styled button with emoji to the group.
     *
     * @param emoji   the emoji to display: a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with PRIMARY style and emoji
     */
    @NotNull
    public Button primary(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.PRIMARY, emoji, label, handler);
    }

    /**
     * Add a secondary-styled button with emoji to the group.
     *
     * @param emoji   the emoji to display: a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with SECONDARY style and emoji
     */
    @NotNull
    public Button secondary(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SECONDARY, emoji, label, handler);
    }

    /**
     * Add a success-styled button with emoji to the group.
     *
     * @param emoji   the emoji to display: a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with SUCCESS style and emoji
     */
    @NotNull
    public Button success(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SUCCESS, emoji, label, handler);
    }

    /**
     * Add a danger-styled button with emoji to the group.
     *
     * @param emoji   the emoji to display: a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created button with DANGER style and emoji
     */
    @NotNull
    public Button danger(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.DANGER, emoji, label, handler);
    }

    // Semantic helpers

    /**
     * Add a confirmation button (success-styled) to the group.
     *
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created confirmation button with SUCCESS style
     */
    @NotNull
    public Button confirm(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return success(label, handler);
    }

    /**
     * Add a cancel button (secondary-styled) with the default {@value #DEFAULT_CANCELLED_MESSAGE} message.
     *
     * @param label the button label
     * @return the created cancel button that edits the message and removes components
     */
    @NotNull
    public Button cancel(@NotNull String label) {
        return cancel(label, DEFAULT_CANCELLED_MESSAGE);
    }

    /**
     * Add a cancel button (secondary-styled) with custom message.
     *
     * @param label   the button label
     * @param message the message to display when cancelled
     * @return the created cancel button that edits the message and removes components
     */
    @NotNull
    public Button cancel(@NotNull String label, @NotNull String message) {
        return secondary(label, event -> event.editMessage(message).setComponents().queue());
    }

    /**
     * Add a destructive action button (danger-styled) to the group.
     *
     * @param label   the button label
     * @param handler the handler called when this button is clicked
     * @return the created destructive button with DANGER style
     */
    @NotNull
    public Button destructive(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return danger(label, handler);
    }
}