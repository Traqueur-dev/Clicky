package fr.traqueur.jdafluent.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Factory for creating buttons linked to a registered handler.
 */
public class ButtonFactory {

    private final String baseId;

    public ButtonFactory(@NotNull String baseId) {
        this.baseId = baseId;
    }

    @NotNull
    public String getBaseId() {
        return baseId;
    }

    /**
     * Create a button with the given style and label.
     */
    @NotNull
    public Button create(@NotNull ButtonStyle style, @NotNull String label, @NotNull Object... data) {
        String fullId = buildId(data);
        return Button.of(style, fullId, label);
    }

    /**
     * Create a button with style, label and emoji.
     */
    @NotNull
    public Button create(@NotNull ButtonStyle style, @Nullable Emoji emoji, @NotNull String label, @NotNull Object... data) {
        String fullId = buildId(data);
        return Button.of(style, fullId, label, emoji);
    }

    // Raccourcis par style

    @NotNull
    public Button primary(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.PRIMARY, label, data);
    }

    @NotNull
    public Button secondary(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SECONDARY, label, data);
    }

    @NotNull
    public Button success(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SUCCESS, label, data);
    }

    @NotNull
    public Button danger(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.DANGER, label, data);
    }

    @NotNull
    public Button emojiPrimary(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.PRIMARY, Emoji.fromUnicode(emoji), label, data);
    }

    @NotNull
    public Button emojiSecondary(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SECONDARY, Emoji.fromUnicode(emoji), label, data);
    }

    @NotNull
    public Button emojiSuccess(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SUCCESS, Emoji.fromUnicode(emoji), label, data);
    }

    @NotNull
    public Button emojiDanger(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.DANGER, Emoji.fromUnicode(emoji), label, data);
    }

    private String buildId(Object... data) {
        if (data.length == 0) {
            return baseId;
        }
        return baseId + ButtonData.SEPARATOR + ButtonData.encode(data);
    }
}