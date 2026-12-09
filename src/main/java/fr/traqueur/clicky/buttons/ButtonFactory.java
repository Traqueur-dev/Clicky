package fr.traqueur.clicky.buttons;

import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Factory for creating buttons linked to a registered handler.
 * <p>
 * This factory simplifies the creation of buttons by automatically
 * handling ID generation and data encoding for button interactions.
 * All buttons created by this factory share the same base ID and
 * are linked to the same handler.
 */
public class ButtonFactory {

    private final String baseId;

    /**
     * Creates a new button factory with the specified base ID.
     *
     * @param baseId the base identifier for all buttons created by this factory
     */
    public ButtonFactory(@NotNull String baseId) {
        this.baseId = baseId;
    }

    /**
     * Gets the base ID used by this factory.
     *
     * @return the base identifier
     */
    @NotNull
    public String getBaseId() {
        return baseId;
    }

    /**
     * Create a button with the given style and label.
     *
     * @param style the button style
     * @param label the button label text
     * @param data  optional data to encode in the button ID
     * @return a new button instance
     * @throws IllegalArgumentException if the resulting ID is longer than {@value ButtonData#MAX_ID_LENGTH} characters
     */
    @NotNull
    public Button create(@NotNull ButtonStyle style, @NotNull String label, @NotNull Object... data) {
        String fullId = buildId(data);
        return Button.of(style, fullId, label);
    }

    /**
     * Create a button with style, label and emoji.
     *
     * @param style the button style
     * @param emoji the emoji to display on the button (null for no emoji)
     * @param label the button label text
     * @param data  optional data to encode in the button ID
     * @return a new button instance
     */
    @NotNull
    public Button create(@NotNull ButtonStyle style, @Nullable Emoji emoji, @NotNull String label, @NotNull Object... data) {
        String fullId = buildId(data);
        return Button.of(style, fullId, label, emoji);
    }

    // Style shortcuts

    /**
     * Create a primary (blue) button.
     *
     * @param label the button label
     * @param data  optional data to encode
     * @return a primary styled button
     */
    @NotNull
    public Button primary(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.PRIMARY, label, data);
    }

    /**
     * Create a secondary (gray) button.
     *
     * @param label the button label
     * @param data  optional data to encode
     * @return a secondary styled button
     */
    @NotNull
    public Button secondary(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SECONDARY, label, data);
    }

    /**
     * Create a success (green) button.
     *
     * @param label the button label
     * @param data  optional data to encode
     * @return a success styled button
     */
    @NotNull
    public Button success(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SUCCESS, label, data);
    }

    /**
     * Create a danger (red) button.
     *
     * @param label the button label
     * @param data  optional data to encode
     * @return a danger styled button
     */
    @NotNull
    public Button danger(@NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.DANGER, label, data);
    }

    /**
     * Create a primary button with an emoji.
     *
     * @param emoji a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label the button label
     * @param data  optional data to encode
     * @return a primary styled button with emoji
     */
    @NotNull
    public Button emojiPrimary(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.PRIMARY, Emoji.fromFormatted(emoji), label, data);
    }

    /**
     * Create a secondary button with an emoji.
     *
     * @param emoji a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label the button label
     * @param data  optional data to encode
     * @return a secondary styled button with emoji
     */
    @NotNull
    public Button emojiSecondary(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SECONDARY, Emoji.fromFormatted(emoji), label, data);
    }

    /**
     * Create a success button with an emoji.
     *
     * @param emoji a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label the button label
     * @param data  optional data to encode
     * @return a success styled button with emoji
     */
    @NotNull
    public Button emojiSuccess(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.SUCCESS, Emoji.fromFormatted(emoji), label, data);
    }

    /**
     * Create a danger button with an emoji.
     *
     * @param emoji a Unicode emoji or a custom one ({@code <:name:id>})
     * @param label the button label
     * @param data  optional data to encode
     * @return a danger styled button with emoji
     */
    @NotNull
    public Button emojiDanger(@NotNull String emoji, @NotNull String label, @NotNull Object... data) {
        return create(ButtonStyle.DANGER, Emoji.fromFormatted(emoji), label, data);
    }

    /**
     * Build the complete button ID from the base ID and encoded data.
     *
     * @param data the data to encode in the ID
     * @return the complete button ID
     */
    private String buildId(Object... data) {
        if (data.length == 0) {
            return baseId;
        }
        return ButtonData.checkLength(baseId + ButtonData.SEPARATOR + ButtonData.encode(data));
    }
}