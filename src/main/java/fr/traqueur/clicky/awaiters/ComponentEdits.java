package fr.traqueur.clicky.awaiters;

import fr.traqueur.clicky.internal.Interactions;
import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.actionrow.ActionRowChildComponent;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.component.GenericComponentInteractionCreateEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Disables components on the message of a component interaction, after the user handler has run.
 * Only action rows are touched; other top-level components (Components V2 containers, text displays…)
 * are kept as they are.
 */
final class ComponentEdits {

    private ComponentEdits() {
    }

    /**
     * Disable every action row of the interaction's message.
     */
    static void disableAll(@NotNull GenericComponentInteractionCreateEvent event) {
        List<MessageTopLevelComponent> components = event.getMessage().getComponents().stream()
                .map(c -> c.getType() == Component.Type.ACTION_ROW
                        ? (MessageTopLevelComponent) c.asActionRow().asDisabled()
                        : (MessageTopLevelComponent) c)
                .toList();
        apply(event, components);
    }

    /**
     * Disable only the component that was used.
     */
    static void disableUsed(@NotNull GenericComponentInteractionCreateEvent event) {
        String usedId = event.getComponentId();
        List<MessageTopLevelComponent> components = event.getMessage().getComponents().stream()
                .map(c -> {
                    if (c.getType() != Component.Type.ACTION_ROW) {
                        return (MessageTopLevelComponent) c;
                    }
                    List<ActionRowChildComponent> children = c.asActionRow().getComponents().stream()
                            .map(child -> isUsed(child, usedId)
                                    ? (ActionRowChildComponent) child.asButton().asDisabled()
                                    : (ActionRowChildComponent) child)
                            .toList();
                    return (MessageTopLevelComponent) ActionRow.of(children);
                })
                .toList();
        apply(event, components);
    }

    private static boolean isUsed(net.dv8tion.jda.api.components.actionrow.ActionRowChildComponentUnion child, String usedId) {
        return child.getType() == Component.Type.BUTTON && usedId.equals(child.asButton().getCustomId());
    }

    private static void apply(GenericComponentInteractionCreateEvent event, List<MessageTopLevelComponent> components) {
        if (!event.isAcknowledged()) {
            // The handler did not answer: editing acknowledges the interaction too.
            event.editComponents(components).queue(null, Interactions.failure("disabling components"));
            return;
        }
        Message message = event.getMessage();
        if (message.isEphemeral()) {
            event.getHook().editMessageComponentsById(message.getId(), components)
                    .queue(null, Interactions.failure("disabling components"));
        } else {
            message.editMessageComponents(components).queue(null, Interactions.failure("disabling components"));
        }
    }
}
