package fr.traqueur.jdafluent.dialogs;

import fr.traqueur.jdafluent.Choice;
import fr.traqueur.jdafluent.buttons.Buttons;
import fr.traqueur.jdafluent.buttons.OneShotGroup;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Factory for ephemeral dialogs (confirmations, choices, etc.).
 */
public class Dialogs {

    private final Buttons buttons;

    public Dialogs(@NotNull Buttons buttons) {
        this.buttons = buttons;
    }

    /**
     * Simple yes/no confirmation.
     */
    @NotNull
    public ActionRow confirm(
            @NotNull String confirmLabel,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> onConfirm
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.confirm(confirmLabel, onConfirm),
                group.cancel("Annuler")
        );
    }

    /**
     * Confirmation with custom cancel message.
     */
    @NotNull
    public ActionRow confirm(
            @NotNull String confirmLabel,
            @NotNull String cancelLabel,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> onConfirm
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.confirm(confirmLabel, onConfirm),
                group.cancel(cancelLabel)
        );
    }

    /**
     * Confirmation with custom handlers for both actions.
     */
    @NotNull
    public ActionRow confirm(
            @NotNull String confirmLabel,
            @NotNull String cancelLabel,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> onConfirm,
            @NotNull Consumer<ButtonInteractionEvent> onCancel
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.confirm(confirmLabel, onConfirm),
                group.secondary(cancelLabel, onCancel)
        );
    }

    /**
     * Dangerous action with double confirmation.
     */
    @NotNull
    public ActionRow dangerConfirm(
            @NotNull String actionLabel,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> onConfirm
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.destructive("⚠ " + actionLabel, event -> {
                    // Second confirmation
                    event.editMessage("**Êtes-vous vraiment sûr ?** Cette action est irréversible.")
                            .setComponents(secondConfirm(timeout, onConfirm))
                            .queue();
                }),
                group.cancel("Annuler")
        );
    }

    /**
     * Dangerous action with custom warning message.
     */
    @NotNull
    public ActionRow dangerConfirm(
            @NotNull String actionLabel,
            @NotNull String warningMessage,
            @NotNull Duration timeout,
            @NotNull Consumer<ButtonInteractionEvent> onConfirm
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.destructive("⚠ " + actionLabel, event -> {
                    event.editMessage(warningMessage)
                            .setComponents(secondConfirm(timeout, onConfirm))
                            .queue();
                }),
                group.cancel("Annuler")
        );
    }

    private ActionRow secondConfirm(Duration timeout, Consumer<ButtonInteractionEvent> onConfirm) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.destructive("Confirmer définitivement", onConfirm),
                group.cancel("Non, annuler")
        );
    }

    /**
     * Multiple typed choices.
     */
    @NotNull
    @SafeVarargs
    public final <T> ActionRow choices(
            @NotNull Duration timeout,
            @NotNull Consumer<T> onChoice,
            @NotNull Choice<T>... choices
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                Arrays.stream(choices)
                        .map(c -> group.add(c.style(), c.fullLabel(), event -> {
                            onChoice.accept(c.value());
                            event.deferEdit().queue();
                        }))
                        .toList()
        );
    }

    /**
     * Multiple typed choices with access to event.
     */
    @NotNull
    @SafeVarargs
    public final <T> ActionRow choices(
            @NotNull Duration timeout,
            @NotNull ChoiceHandler<T> onChoice,
            @NotNull Choice<T>... choices
    ) {
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                Arrays.stream(choices)
                        .map(c -> group.add(c.style(), c.fullLabel(), event -> {
                            onChoice.accept(event, c.value());
                        }))
                        .toList()
        );
    }

    /**
     * Functional interface for choice handlers with event access.
     */
    @FunctionalInterface
    public interface ChoiceHandler<T> {
        void accept(@NotNull ButtonInteractionEvent event, @NotNull T value);
    }
}