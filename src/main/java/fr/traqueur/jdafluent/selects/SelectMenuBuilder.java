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
     */
    @NotNull
    public SelectMenuBuilder<T> placeholder(@NotNull String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    /**
     * Set the minimum number of selections required.
     */
    @NotNull
    public SelectMenuBuilder<T> minValues(int minValues) {
        this.minValues = minValues;
        return this;
    }

    /**
     * Set the maximum number of selections allowed.
     */
    @NotNull
    public SelectMenuBuilder<T> maxValues(int maxValues) {
        this.maxValues = maxValues;
        return this;
    }

    /**
     * Set both min and max values.
     */
    @NotNull
    public SelectMenuBuilder<T> range(int min, int max) {
        this.minValues = min;
        this.maxValues = max;
        return this;
    }

    /**
     * Allow multiple selections (sets max to number of options).
     */
    @NotNull
    public SelectMenuBuilder<T> multiple() {
        this.maxValues = -1; // Will be set to options.size() in build()
        return this;
    }

    /**
     * Set the menu as disabled.
     */
    @NotNull
    public SelectMenuBuilder<T> disabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    /**
     * Add an option.
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull String label, @NotNull T value) {
        options.add(SelectOption.of(label, value));
        return this;
    }

    /**
     * Add an option with emoji.
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        options.add(SelectOption.withEmoji(emoji, label, value));
        return this;
    }

    /**
     * Add an option with description.
     */
    @NotNull
    public SelectMenuBuilder<T> optionWithDescription(@NotNull String label, @NotNull String description, @NotNull T value) {
        options.add(SelectOption.withDescription(label, description, value));
        return this;
    }

    /**
     * Add an option with emoji and description.
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull String emoji, @NotNull String label, @NotNull String description, @NotNull T value) {
        options.add(SelectOption.full(emoji, label, description, value));
        return this;
    }

    /**
     * Add a pre-built option.
     */
    @NotNull
    public SelectMenuBuilder<T> option(@NotNull SelectOption<T> option) {
        options.add(option);
        return this;
    }

    /**
     * Generate options from an enum.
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