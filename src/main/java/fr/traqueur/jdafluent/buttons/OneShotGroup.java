package fr.traqueur.jdafluent.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * A group of linked buttons. When one is clicked, all are invalidated.
 */
public class OneShotGroup {

    private final Buttons buttons;
    private final Duration timeout;
    private final Set<String> ids = ConcurrentHashMap.newKeySet();

    public OneShotGroup(@NotNull Buttons buttons, @NotNull Duration timeout) {
        this.buttons = buttons;
        this.timeout = timeout;
    }

    /**
     * Add a button to the group.
     */
    @NotNull
    public Button add(@NotNull ButtonStyle style, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        String id = UUID.randomUUID().toString();
        ids.add(id);

        buttons.registerTemporary(id, event -> {
            buttons.removeAll(ids); // Invalidate entire group
            handler.accept(event);
        }, timeout);

        return Button.of(style, id, label);
    }

    /**
     * Add a button with emoji.
     */
    @NotNull
    public Button add(@NotNull ButtonStyle style, @NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        String id = UUID.randomUUID().toString();
        ids.add(id);

        buttons.registerTemporary(id, event -> {
            buttons.removeAll(ids);
            handler.accept(event);
        }, timeout);

        return Button.of(style, id, label, Emoji.fromUnicode(emoji));
    }

    // Raccourcis

    @NotNull
    public Button primary(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.PRIMARY, label, handler);
    }

    @NotNull
    public Button secondary(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SECONDARY, label, handler);
    }

    @NotNull
    public Button success(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SUCCESS, label, handler);
    }

    @NotNull
    public Button danger(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.DANGER, label, handler);
    }

    // Raccourcis avec emoji

    @NotNull
    public Button primary(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.PRIMARY, emoji, label, handler);
    }

    @NotNull
    public Button secondary(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SECONDARY, emoji, label, handler);
    }

    @NotNull
    public Button success(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.SUCCESS, emoji, label, handler);
    }

    @NotNull
    public Button danger(@NotNull String emoji, @NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return add(ButtonStyle.DANGER, emoji, label, handler);
    }

    // Helpers sémantiques

    @NotNull
    public Button confirm(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return success(label, handler);
    }

    @NotNull
    public Button cancel(@NotNull String label) {
        return secondary(label, event -> event.editMessage("Annulé.").setComponents().queue());
    }

    @NotNull
    public Button cancel(@NotNull String label, @NotNull String message) {
        return secondary(label, event -> event.editMessage(message).setComponents().queue());
    }

    @NotNull
    public Button destructive(@NotNull String label, @NotNull Consumer<ButtonInteractionEvent> handler) {
        return danger(label, handler);
    }
}