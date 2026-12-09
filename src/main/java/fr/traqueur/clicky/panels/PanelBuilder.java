package fr.traqueur.clicky.panels;

import fr.traqueur.clicky.Choice;
import fr.traqueur.clicky.buttons.Buttons;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Builder for creating panels with typed choices.
 * <p>
 * Provides a fluent API for building panels with type-safe value handling.
 * Panels convert custom values into Discord buttons and handle button interactions
 * by deserializing the values back to their original types.
 * <p>
 * Example usage:
 * <pre>{@code
 * enum Difficulty { EASY, NORMAL, HARD }
 *
 * Panel<Difficulty> panel = panels.<Difficulty>choices("difficulty", ctx -> {
 *     ctx.reply("Difficulty set to: " + ctx.value());
 * })
 * .codec(Difficulty::name, Difficulty::valueOf)
 * .choice("Easy Mode", Difficulty.EASY)
 * .choice("Normal Mode", Difficulty.NORMAL)
 * .choice("Hard Mode", Difficulty.HARD)
 * .build();
 *
 * // Or generate from enum automatically
 * Panel<Difficulty> autoPanel = panels.<Difficulty>choices("difficulty", handler)
 *     .codec(Difficulty::name, Difficulty::valueOf)
 *     .fromEnum(Difficulty.class, d -> d.name().toLowerCase())
 *     .build();
 * }</pre>
 *
 * @param <T> the type of values in this panel
 */
public class PanelBuilder<T> {

    private final Buttons buttons;
    private final String handlerId;
    private final Consumer<PanelContext<T>> handler;
    private final List<Choice<T>> choices = new ArrayList<>();

    private Function<T, String> serializer = Object::toString;
    private Function<String, T> deserializer;

    /**
     * Create a new panel builder.
     *
     * @param buttons   the button registry to use
     * @param handlerId the unique identifier for this panel's handler
     * @param handler   the handler to invoke when a button is clicked
     */
    public PanelBuilder(
            @NotNull Buttons buttons,
            @NotNull String handlerId,
            @NotNull Consumer<PanelContext<T>> handler
    ) {
        this.buttons = buttons;
        this.handlerId = handlerId;
        this.handler = handler;
    }

    /**
     * Define how to serialize and deserialize values.
     * <p>
     * The serializer converts values to strings for encoding in component IDs.
     * The deserializer converts those strings back to typed values when handling interactions.
     *
     * @param serializer   converts a value to a string for the component ID
     * @param deserializer converts a string from the component ID back to a value
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> codec(
            @NotNull Function<T, String> serializer,
            @NotNull Function<String, T> deserializer
    ) {
        this.serializer = serializer;
        this.deserializer = deserializer;
        return this;
    }

    /**
     * Add a choice with the default style (PRIMARY).
     *
     * @param label the button label
     * @param value the value associated with this choice
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> choice(@NotNull String label, @NotNull T value) {
        choices.add(Choice.of(label, value));
        return this;
    }

    /**
     * Add a choice with emoji.
     *
     * @param emoji the emoji to display on the button
     * @param label the button label
     * @param value the value associated with this choice
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> choice(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        choices.add(Choice.of(emoji, label, value));
        return this;
    }

    /**
     * Add a choice with full customization.
     *
     * @param style the button style (PRIMARY, SECONDARY, SUCCESS, DANGER)
     * @param emoji the emoji to display on the button
     * @param label the button label
     * @param value the value associated with this choice
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> choice(
            @NotNull ButtonStyle style,
            @NotNull String emoji,
            @NotNull String label,
            @NotNull T value
    ) {
        choices.add(new Choice<>(style, emoji, label, value));
        return this;
    }

    /**
     * Add a pre-built choice.
     *
     * @param choice the choice to add
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> choice(@NotNull Choice<T> choice) {
        choices.add(choice);
        return this;
    }

    /**
     * Generate choices from an enum automatically.
     *
     * @param enumClass   the enum class to generate choices from
     * @param labelMapper function to convert enum values to button labels
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> fromEnum(
            @NotNull Class<? extends T> enumClass,
            @NotNull Function<T, String> labelMapper
    ) {
        for (T value : enumConstants(enumClass)) {
            choices.add(Choice.of(labelMapper.apply(value), value));
        }
        return this;
    }

    /**
     * Generate choices from an enum with emoji automatically.
     *
     * @param enumClass   the enum class to generate choices from
     * @param emojiMapper function to convert enum values to emojis
     * @param labelMapper function to convert enum values to button labels
     * @return this builder for chaining
     */
    @NotNull
    public PanelBuilder<T> fromEnum(
            @NotNull Class<? extends T> enumClass,
            @NotNull Function<T, String> emojiMapper,
            @NotNull Function<T, String> labelMapper
    ) {
        for (T value : enumConstants(enumClass)) {
            choices.add(Choice.of(emojiMapper.apply(value), labelMapper.apply(value), value));
        }
        return this;
    }

    /**
     * Build and register the panel.
     *
     * @return the built panel ready to generate buttons
     * @throws IllegalStateException if deserializer was not set via codec()
     */
    @NotNull
    public Panel<T> build() {
        if (deserializer == null) {
            throw new IllegalStateException("Deserializer must be set via codec() before building");
        }
        if (choices.isEmpty()) {
            throw new IllegalStateException("A panel needs at least one choice");
        }
        if (choices.size() > Panel.MAX_BUTTONS) {
            throw new IllegalStateException("A panel can hold at most " + Panel.MAX_BUTTONS
                    + " buttons (5 rows of 5), got " + choices.size());
        }
        Panel<T> panel = new Panel<>(handlerId, List.copyOf(choices), serializer);
        panel.toButtons(); // fail now, not when sending, if an ID is too long or a label invalid

        // Register the handler
        Function<String, T> decode = deserializer;
        buttons.register(handlerId, (event, data) -> {
            // Data handlers always receive at least one part (possibly empty) after "handlerId::".
            T value = decode.apply(data.get(0));
            handler.accept(new PanelContext<>(event, value, data));
        });

        return panel;
    }

    private static <T> T[] enumConstants(Class<? extends T> enumClass) {
        T[] constants = enumClass.getEnumConstants();
        if (constants == null) {
            throw new IllegalArgumentException(enumClass.getName() + " is not an enum");
        }
        return constants;
    }
}