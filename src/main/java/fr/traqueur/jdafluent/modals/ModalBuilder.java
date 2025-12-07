package fr.traqueur.jdafluent.modals;

import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.interactions.callbacks.IModalCallback;
import net.dv8tion.jda.api.modals.Modal;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for modals.
 */
public class ModalBuilder {

    private final Modals modals;
    private final String id;
    private final Consumer<ModalContext> handler;
    private final List<FieldDefinition> fields = new ArrayList<>();

    private String title;

    public ModalBuilder(
            @NotNull Modals modals,
            @NotNull String id,
            @NotNull Consumer<ModalContext> handler
    ) {
        this.modals = modals;
        this.id = id;
        this.handler = handler;
    }

    @NotNull
    public ModalBuilder title(@NotNull String title) {
        this.title = title;
        return this;
    }

    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label) {
        fields.add(new FieldDefinition(TextInputBuilder.shortText(fieldId, label), null));
        return this;
    }

    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.shortText(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, null));
        return this;
    }

    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @Nullable String description) {
        fields.add(new FieldDefinition(TextInputBuilder.shortText(fieldId, label), description));
        return this;
    }

    @NotNull
    public ModalBuilder shortText(@NotNull String fieldId, @NotNull String label, @Nullable String description, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.shortText(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, description));
        return this;
    }

    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label) {
        fields.add(new FieldDefinition(TextInputBuilder.paragraph(fieldId, label), null));
        return this;
    }

    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.paragraph(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, null));
        return this;
    }

    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @Nullable String description) {
        fields.add(new FieldDefinition(TextInputBuilder.paragraph(fieldId, label), description));
        return this;
    }

    @NotNull
    public ModalBuilder paragraph(@NotNull String fieldId, @NotNull String label, @Nullable String description, @NotNull Consumer<TextInputBuilder> configurator) {
        TextInputBuilder builder = TextInputBuilder.paragraph(fieldId, label);
        configurator.accept(builder);
        fields.add(new FieldDefinition(builder, description));
        return this;
    }

    @NotNull
    public BuiltModal build() {
        if (title == null) {
            throw new IllegalStateException("Modal title is required");
        }
        if (fields.isEmpty()) {
            throw new IllegalStateException("Modal must have at least one field");
        }
        if (fields.size() > Modal.MAX_COMPONENTS) {
            throw new IllegalStateException("Modal cannot have more than " + Modal.MAX_COMPONENTS + " fields");
        }

        // Register handler
        modals.registerHandler(id, handler);

        return new BuiltModal(id, title, List.copyOf(fields));
    }

    private record FieldDefinition(TextInputBuilder builder, @Nullable String description) {
    }

    /**
     * Represents a built modal that can be shown.
     */
    public record BuiltModal(String id, String title, List<FieldDefinition> fields) {
        /**
         * Show this modal to the user.
         */
        public void show(@NotNull IModalCallback callback) {
            callback.replyModal(toModal()).queue();
        }

        /**
         * Build the JDA Modal object.
         */
        @NotNull
        public Modal toModal() {
            Modal.Builder builder = Modal.create(id, title);

            for (FieldDefinition field : fields) {
                Label label = Label.of(field.builder().getLabel(), field.description(), field.builder().build());
                builder.addComponents(label);
            }

            return builder.build();
        }
    }
}