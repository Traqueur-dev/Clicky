package fr.traqueur.clicky.dialogs;

import fr.traqueur.clicky.Choice;
import fr.traqueur.clicky.buttons.Buttons;
import fr.traqueur.clicky.buttons.OneShotGroup;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Factory for ephemeral dialogs (confirmations, choices, etc.).
 */
public class Dialogs {

    /**
     * Maximum number of buttons Discord allows in one action row.
     */
    public static final int MAX_CHOICES = 5;

    private final Buttons buttons;
    private volatile DialogTexts texts = DialogTexts.defaults();

    /**
     * Creates a new Dialogs factory.
     *
     * @param buttons the button registry to use for creating dialog buttons
     */
    public Dialogs(@NotNull Buttons buttons) {
        this.buttons = buttons;
    }

    /**
     * Replace the default texts (cancel label, cancelled message, danger warning…).
     *
     * @param texts the texts to use
     * @return this factory for chaining
     */
    @NotNull
    public Dialogs texts(@NotNull DialogTexts texts) {
        this.texts = texts;
        return this;
    }

    /**
     * The texts currently used.
     *
     * @return the texts
     */
    @NotNull
    public DialogTexts texts() {
        return texts;
    }

    /**
     * Simple yes/no confirmation.
     *
     * @param confirmLabel the label for the confirm button
     * @param timeout the duration before buttons expire
     * @param onConfirm the handler called when confirmed
     * @return an action row containing the confirmation buttons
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
                cancelButton(group)
        );
    }

    /**
     * Confirmation with custom cancel message.
     *
     * @param confirmLabel the label for the confirm button
     * @param cancelLabel the label for the cancel button
     * @param timeout the duration before buttons expire
     * @param onConfirm the handler called when confirmed
     * @return an action row containing the confirmation buttons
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
                group.cancel(cancelLabel, texts.cancelledMessage())
        );
    }

    /**
     * Confirmation with custom handlers for both actions.
     *
     * @param confirmLabel the label for the confirm button
     * @param cancelLabel the label for the cancel button
     * @param timeout the duration before buttons expire
     * @param onConfirm the handler called when confirmed
     * @param onCancel the handler called when cancelled
     * @return an action row containing the confirmation buttons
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
     *
     * @param actionLabel the label for the dangerous action
     * @param timeout the duration before buttons expire
     * @param onConfirm the handler called when finally confirmed
     * @return an action row containing the danger confirmation buttons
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
                    event.editMessage(texts.dangerWarning())
                            .setComponents(secondConfirm(timeout, onConfirm))
                            .queue();
                }),
                cancelButton(group)
        );
    }

    /**
     * Dangerous action with custom warning message.
     *
     * @param actionLabel the label for the dangerous action
     * @param warningMessage the warning message shown on second confirmation
     * @param timeout the duration before buttons expire
     * @param onConfirm the handler called when finally confirmed
     * @return an action row containing the danger confirmation buttons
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
                cancelButton(group)
        );
    }

    private ActionRow secondConfirm(Duration timeout, Consumer<ButtonInteractionEvent> onConfirm) {
        DialogTexts current = texts;
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                group.destructive(current.dangerConfirmLabel(), onConfirm),
                group.cancel(current.dangerCancelLabel(), current.cancelledMessage())
        );
    }

    private Button cancelButton(OneShotGroup group) {
        DialogTexts current = texts;
        return group.cancel(current.cancelLabel(), current.cancelledMessage());
    }

    private static <T> Button choiceButton(OneShotGroup group, Choice<T> choice, Consumer<ButtonInteractionEvent> handler) {
        return choice.emoji() == null
                ? group.add(choice.style(), choice.label(), handler)
                : group.add(choice.style(), choice.emoji(), choice.label(), handler);
    }

    private static void checkChoiceCount(int count) {
        if (count == 0 || count > MAX_CHOICES) {
            throw new IllegalArgumentException("A choices dialog needs 1 to " + MAX_CHOICES + " choices, got " + count);
        }
    }

    /**
     * Multiple typed choices.
     *
     * @param <T> the type of values in the choices
     * @param timeout the duration before buttons expire
     * @param onChoice the handler called with the selected value
     * @param choices the available choices
     * @return an action row containing the choice buttons
     * @throws IllegalArgumentException if there are no choices or more than {@value #MAX_CHOICES}
     */
    @NotNull
    @SafeVarargs
    public final <T> ActionRow choices(
            @NotNull Duration timeout,
            @NotNull Consumer<T> onChoice,
            @NotNull Choice<T>... choices
    ) {
        checkChoiceCount(choices.length);
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                Arrays.stream(choices)
                        .map(c -> choiceButton(group, c, event -> {
                            onChoice.accept(c.value());
                            if (!event.isAcknowledged()) {
                                event.deferEdit().queue();
                            }
                        }))
                        .toList()
        );
    }

    /**
     * Multiple typed choices with access to event.
     *
     * @param <T> the type of values in the choices
     * @param timeout the duration before buttons expire
     * @param onChoice the handler called with the event and selected value
     * @param choices the available choices
     * @return an action row containing the choice buttons
     * @throws IllegalArgumentException if there are no choices or more than {@value #MAX_CHOICES}
     */
    @NotNull
    @SafeVarargs
    public final <T> ActionRow choices(
            @NotNull Duration timeout,
            @NotNull ChoiceHandler<T> onChoice,
            @NotNull Choice<T>... choices
    ) {
        checkChoiceCount(choices.length);
        OneShotGroup group = buttons.group(timeout);
        return ActionRow.of(
                Arrays.stream(choices)
                        .map(c -> choiceButton(group, c, event -> onChoice.accept(event, c.value())))
                        .toList()
        );
    }

    /**
     * Functional interface for choice handlers with event access.
     *
     * @param <T> the type of values in the choices
     */
    @FunctionalInterface
    public interface ChoiceHandler<T> {
        /**
         * Accepts a choice with the interaction event and selected value.
         *
         * @param event the button interaction event
         * @param value the selected value
         */
        void accept(@NotNull ButtonInteractionEvent event, @NotNull T value);
    }
}