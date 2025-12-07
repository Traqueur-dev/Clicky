package fr.traqueur.jdafluent.selects;

import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Fluent builder for select menus.
 *
 * @param <T> the type of values in this select menu
 */
public class SelectMenuBuilder<T> {

    private final Selects selects;
    private final String id;
    private final Consumer<SelectContext<T>> handler;
    private final List<SelectOption<T>> options = new ArrayList<>();

    private String placeholder;
    private int minValues = 1;
    private int maxValues = 1;
    private boolean disabled = false;

    private Function<T, String> serializer = Object::toString;
    private Function<String, T> deserializer;

    /**
     * Creates a new select menu builder.
     *
     * @param selects the selects registry
     * @param id the unique identifier for this select menu
     * @param handler the handler called when options are selected
     */
    public SelectMenuBuilder(
            @NotNull Selects selects,
            @NotNull String id,
            @NotNull Consumer<SelectContext<T>> handler
    ) {
        this.selects = selects;
        this.id = id;
        this.handler = handler;
    }

    /**
     * Define how to serialize/deserialize values.
     *
     * @param serializer the function to convert values to strings
     * @param deserializer the function to convert strings back to values
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> codec(
            @NotNull Function<T, String> serializer,
            @NotNull Function<String, T> deserializer
    ) {
        this.serializer = serializer;
        this.deserializer = deserializer;
        return this;
    }

    /**
     * Set the placeholder text.
     *
     * @param placeholder the placeholder text to display
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> placeholder(@NotNull String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    /**
     * Set the minimum number of selections required.
     *
     * @param minValues the minimum selections required
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> minValues(int minValues) {
        this.minValues = minValues;
        return this;
    }

    /**
     * Set the maximum number of selections allowed.
     *
     * @param maxValues the maximum selections allowed
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> maxValues(int maxValues) {
        this.maxValues = maxValues;
        return this;
    }

    /**
     * Set both min and max values.
     *
     * @param min the minimum selections required
     * @param max the maximum selections allowed
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> range(int min, int max) {
        this.minValues = min;
        this.maxValues = max;
        return this;
    }

    /**
     * Allow multiple selections (sets max to number of options).
     *
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> multiple() {
        this.maxValues = -1; // Will be set to options.size() in build()
        return this;
    }

    /**
     * Set the menu as disabled.
     *
     * @param disabled true to disable the menu
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    /**
     * Add an option.
     *
     * @param label the display label for this option
     * @param value the value associated with this option
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull String label, @NotNull T value) {
        options.add(SelectOption.of(label, value));
        return this;
    }

    /**
     * Add an option with emoji.
     *
     * @param emoji the emoji to display
     * @param label the display label for this option
     * @param value the value associated with this option
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        options.add(SelectOption.withEmoji(emoji, label, value));
        return this;
    }

    /**
     * Add an option with description.
     *
     * @param label the display label for this option
     * @param description the description shown below the label
     * @param value the value associated with this option
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> optionWithDescription(@NotNull String label, @NotNull String description, @NotNull T value) {
        options.add(SelectOption.withDescription(label, description, value));
        return this;
    }

    /**
     * Add an option with emoji and description.
     *
     * @param emoji the emoji to display
     * @param label the display label for this option
     * @param description the description shown below the label
     * @param value the value associated with this option
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull String emoji, @NotNull String label, @NotNull String description, @NotNull T value) {
        options.add(SelectOption.full(emoji, label, description, value));
        return this;
    }

    /**
     * Add a pre-built option.
     *
     * @param option the pre-built option to add
     * @return this builder for chaining
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull SelectOption<T> option) {
        options.add(option);
        return this;
    }

    /**
     * Generate options from an enum.
     *
     * @param enumClass the enum class to generate options from
     * @param labelMapper the function to convert enum values to labels
     * @return this builder for chaining
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public SelectMenuBuilder<T> fromEnum(
            @NotNull Class<? extends Enum<?>> enumClass,
            @NotNull Function<T, String> labelMapper
    ) {
        for (Enum<?> constant : enumClass.getEnumConstants()) {
            T value = (T) constant;
            options.add(SelectOption.of(labelMapper.apply(value), value));
        }
        return this;
    }

    /**
     * Generate options from an enum with emoji.
     *
     * @param enumClass the enum class to generate options from
     * @param emojiMapper the function to convert enum values to emojis
     * @param labelMapper the function to convert enum values to labels
     * @return this builder for chaining
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public SelectMenuBuilder<T> fromEnum(
            @NotNull Class<? extends Enum<?>> enumClass,
            @NotNull Function<T, String> emojiMapper,
            @NotNull Function<T, String> labelMapper
    ) {
        for (Enum<?> constant : enumClass.getEnumConstants()) {
            T value = (T) constant;
            options.add(SelectOption.withEmoji(
                    emojiMapper.apply(value),
                    labelMapper.apply(value),
                    value
            ));
        }
        return this;
    }

    /**
     * Build and register the select menu.
     *
     * @return the built select menu ready to be added to a message
     * @throws IllegalStateException if no options were added or deserializer is not set
     */
    @NotNull
    public BuiltSelectMenu<T> build() {
        if (options.isEmpty()) {
            throw new IllegalStateException("Select menu must have at least one option");
        }
        if (deserializer == null) {
            throw new IllegalStateException("Deserializer must be set via codec() before building");
        }

        int actualMaxValues = maxValues == -1 ? options.size() : maxValues;

        // Register handler
        selects.registerHandler(id, handler, deserializer);

        return new BuiltSelectMenu<>(id, placeholder, minValues, actualMaxValues, disabled, options, serializer);
    }

    /**
     * Represents a built select menu.
     *
     * @param <T> the type of values in this select menu
     * @param id the unique identifier for this select menu
     * @param placeholder the placeholder text shown when nothing is selected
     * @param minValues the minimum number of selections required
     * @param maxValues the maximum number of selections allowed
     * @param disabled whether this select menu is disabled
     * @param options the list of options in this select menu
     * @param serializer the function to convert values to strings for component IDs
     */
    public record BuiltSelectMenu<T>(
            @NotNull String id,
            @org.jetbrains.annotations.Nullable String placeholder,
            int minValues,
            int maxValues,
            boolean disabled,
            @NotNull List<SelectOption<T>> options,
            @NotNull Function<T, String> serializer
    ) {

        /**
         * Build the JDA StringSelectMenu.
         *
         * @return the constructed JDA StringSelectMenu
         */
        @NotNull
        public StringSelectMenu toMenu() {
            StringSelectMenu.Builder builder = StringSelectMenu.create(id)
                    .setRequiredRange(minValues, maxValues)
                    .setDisabled(disabled);

            if (placeholder != null) {
                builder.setPlaceholder(placeholder);
            }

            for (SelectOption<T> option : options) {
                net.dv8tion.jda.api.components.selections.SelectOption jdaOption = net.dv8tion.jda.api.components.selections.SelectOption.of(option.label(), serializer.apply(option.value()));

                if (option.description() != null) {
                    jdaOption = jdaOption.withDescription(option.description());
                }
                if (option.getEmoji() != null) {
                    jdaOption = jdaOption.withEmoji(option.getEmoji());
                }
                if (option.isDefault()) {
                    jdaOption = jdaOption.withDefault(true);
                }

                builder.addOptions(jdaOption);
            }

            return builder.build();
        }
    }
}