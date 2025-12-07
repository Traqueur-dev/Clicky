package fr.traqueur.jdafluent.panels;

import fr.traqueur.jdafluent.Choice;
import fr.traqueur.jdafluent.buttons.Buttons;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Builder for creating panels with typed choices.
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
     * Define how to serialize/deserialize values.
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
     * Add a choice with default style.
     */
    @NotNull
    public PanelBuilder<T> choice(@NotNull String label, @NotNull T value) {
        choices.add(Choice.of(label, value));
        return this;
    }

    /**
     * Add a choice with emoji.
     */
    @NotNull
    public PanelBuilder<T> choice(@NotNull String emoji, @NotNull String label, @NotNull T value) {
        choices.add(Choice.of(emoji, label, value));
        return this;
    }

    /**
     * Add a choice with full customization.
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
     */
    @NotNull
    public PanelBuilder<T> choice(@NotNull Choice<T> choice) {
        choices.add(choice);
        return this;
    }

    /**
     * Generate choices from an enum.
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public PanelBuilder<T> fromEnum(
            @NotNull Class<? extends Enum<?>> enumClass,
            @NotNull Function<T, String> labelMapper
    ) {
        for (Enum<?> constant : enumClass.getEnumConstants()) {
            T value = (T) constant;
            choices.add(Choice.of(labelMapper.apply(value), value));
        }
        return this;
    }

    /**
     * Generate choices from an enum with emoji.
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public PanelBuilder<T> fromEnum(
            @NotNull Class<? extends Enum<?>> enumClass,
            @NotNull Function<T, String> emojiMapper,
            @NotNull Function<T, String> labelMapper
    ) {
        for (Enum<?> constant : enumClass.getEnumConstants()) {
            T value = (T) constant;
            choices.add(Choice.of(emojiMapper.apply(value), labelMapper.apply(value), value));
        }
        return this;
    }

    /**
     * Build and register the panel.
     */
    @NotNull
    public Panel<T> build() {
        if (deserializer == null) {
            throw new IllegalStateException("Deserializer must be set via codec() before building");
        }

        // Register the handler
        buttons.register(handlerId, (event, data) -> {
            String raw = data.get(0);
            T value = deserializer.apply(raw);
            handler.accept(new PanelContext<>(event, value, data));
        });

        return new Panel<>(handlerId, List.copyOf(choices), serializer);
    }
}