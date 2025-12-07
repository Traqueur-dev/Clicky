package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import org.jetbrains.annotations.NotNull;

/**
 * Fluent builder for text inputs in modals.
 */
public class TextInputBuilder {

    private final String id;
    private final String label;
    private final TextInputStyle style;

    private boolean required = true;
    private String placeholder;
    private String defaultValue;
    private Integer minLength;
    private Integer maxLength;

    private TextInputBuilder(@NotNull String id, @NotNull String label, @NotNull TextInputStyle style) {
        this.id = id;
        this.label = label;
        this.style = style;
    }

    @NotNull
    public static TextInputBuilder shortText(@NotNull String id, @NotNull String label) {
        return new TextInputBuilder(id, label, TextInputStyle.SHORT);
    }

    @NotNull
    public static TextInputBuilder paragraph(@NotNull String id, @NotNull String label) {
        return new TextInputBuilder(id, label, TextInputStyle.PARAGRAPH);
    }

    @NotNull
    public TextInputBuilder required(boolean required) {
        this.required = required;
        return this;
    }

    @NotNull
    public TextInputBuilder required() {
        return required(true);
    }

    @NotNull
    public TextInputBuilder optional() {
        return required(false);
    }

    @NotNull
    public TextInputBuilder placeholder(@NotNull String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    @NotNull
    public TextInputBuilder defaultValue(@NotNull String defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    @NotNull
    public TextInputBuilder minLength(int minLength) {
        this.minLength = minLength;
        return this;
    }

    @NotNull
    public TextInputBuilder maxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    @NotNull
    public TextInputBuilder length(int min, int max) {
        this.minLength = min;
        this.maxLength = max;
        return this;
    }

    @NotNull
    public String getLabel() {
        return label;
    }

    @NotNull
    public TextInput build() {
        TextInput.Builder builder = TextInput.create(id, style)
                .setRequired(required);

        if (placeholder != null) {
            builder.setPlaceholder(placeholder);
        }
        if (defaultValue != null) {
            builder.setValue(defaultValue);
        }
        if (minLength != null) {
            builder.setMinLength(minLength);
        }
        if (maxLength != null) {
            builder.setMaxLength(maxLength);
        }

        return builder.build();
    }
}