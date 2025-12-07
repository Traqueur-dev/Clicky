package fr.traqueur.jdafluent.panels;

import fr.traqueur.jdafluent.buttons.Buttons;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Factory for creating permanent panels.
 */
public class Panels {

    private final Buttons buttons;

    /**
     * Constructs a new Panels instance.
     *
     * @param buttons the Buttons registry to use
     */
    public Panels(@NotNull Buttons buttons) {
        this.buttons = buttons;
    }

    /**
     * Create a panel with typed choices.
     *
     * @param handlerId unique identifier for this panel's handler
     * @param handler   called when a choice is selected
     * @param <T>       the type of values in this panel
     * @return a new PanelBuilder instance
     */
    @NotNull
    public <T> PanelBuilder<T> choices(
            @NotNull String handlerId,
            @NotNull Consumer<PanelContext<T>> handler
    ) {
        return new PanelBuilder<>(buttons, handlerId, handler);
    }

    /**
     * Create a panel with access to both event and value.
     *
     * @param handlerId unique identifier for this panel's handler
     * @param handler   called when a choice is selected
     * @param <T>       the type of values in this panel
     * @return a new PanelBuilder instance
     */
    @NotNull
    public <T> PanelBuilder<T> choices(
            @NotNull String handlerId,
            @NotNull BiConsumer<ButtonInteractionEvent, T> handler
    ) {
        return new PanelBuilder<>(buttons, handlerId, ctx -> handler.accept(ctx.event(), ctx.value()));
    }
}