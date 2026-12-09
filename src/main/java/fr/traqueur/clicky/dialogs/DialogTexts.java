package fr.traqueur.clicky.dialogs;

import org.jetbrains.annotations.NotNull;

/**
 * Default texts used by {@link Dialogs}.
 * <pre>{@code
 * clicky.dialogs().texts(new DialogTexts(
 *         "Annuler", "Annulé.",
 *         "**Êtes-vous vraiment sûr ?** Cette action est irréversible.",
 *         "Confirmer définitivement", "Non, annuler"));
 * }</pre>
 *
 * @param cancelLabel        label of the cancel button
 * @param cancelledMessage   message shown after cancelling
 * @param dangerWarning      warning shown before the second confirmation of {@code dangerConfirm}
 * @param dangerConfirmLabel label of the final confirmation button of {@code dangerConfirm}
 * @param dangerCancelLabel  label of the cancel button on the second step of {@code dangerConfirm}
 */
public record DialogTexts(
        @NotNull String cancelLabel,
        @NotNull String cancelledMessage,
        @NotNull String dangerWarning,
        @NotNull String dangerConfirmLabel,
        @NotNull String dangerCancelLabel
) {

    /**
     * Validates the texts.
     *
     * @param cancelLabel        label of the cancel button
     * @param cancelledMessage   message shown after cancelling
     * @param dangerWarning      warning shown before the second confirmation
     * @param dangerConfirmLabel label of the final confirmation button
     * @param dangerCancelLabel  label of the cancel button on the second step
     * @throws IllegalArgumentException if a text is blank
     */
    public DialogTexts {
        for (String text : new String[]{cancelLabel, cancelledMessage, dangerWarning, dangerConfirmLabel, dangerCancelLabel}) {
            if (text.isBlank()) {
                throw new IllegalArgumentException("Dialog texts must not be blank");
            }
        }
    }

    /**
     * The default English texts.
     *
     * @return the default texts
     */
    @NotNull
    public static DialogTexts defaults() {
        return new DialogTexts(
                "Cancel",
                "Cancelled.",
                "**Are you sure?** This action cannot be undone.",
                "Confirm permanently",
                "No, cancel"
        );
    }
}
