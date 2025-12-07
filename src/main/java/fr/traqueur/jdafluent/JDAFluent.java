package fr.traqueur.jdafluent;

import fr.traqueur.jdafluent.buttons.Buttons;
import fr.traqueur.jdafluent.dialogs.Dialogs;
import fr.traqueur.jdafluent.modals.Modals;
import fr.traqueur.jdafluent.panels.Panels;
import fr.traqueur.jdafluent.selects.Selects;
import fr.traqueur.jdafluent.awaiters.Awaiters;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

/**
 * Main entry point for JDA Fluent.
 * <p>
 * Example usage:
 * <pre>{@code
 * JdaFluent fluent = new JdaFluent(jda);
 *
 * // Permanent panel
 * Panel<TicketCategory> tickets = fluent.panels()
 *     .<TicketCategory>choices("ticket", ctx -> createTicket(ctx))
 *     .codec(Enum::name, TicketCategory::valueOf)
 *     .choice("🎫", "Support", TicketCategory.SUPPORT)
 *     .build();
 *
 * // Ephemeral confirmation
 * channel.sendMessage("Confirm?")
 *     .setComponents(fluent.dialogs().confirm("Yes", Duration.ofMinutes(2), e -> {
 *         // handle confirmation
 *     }))
 *     .queue();
 *
 * // Modal
 * BuiltModal reportModal = fluent.modals()
 *     .create("report", ctx -> {
 *         String reason = ctx.get("reason");
 *         ctx.reply("Report received: " + reason);
 *     })
 *     .title("Report User")
 *     .shortText("reason", "Reason", b -> b.required().placeholder("Why?"))
 *     .paragraph("details", "Details", b -> b.optional())
 *     .build();
 *
 * // Awaiter
 * fluent.awaiters()
 *     .message()
 *     .from(user)
 *     .inChannel(channel)
 *     .timeout(Duration.ofMinutes(1))
 *     .onResponse(msg -> channel.sendMessage("You said: " + msg.getContentRaw()).queue())
 *     .onTimeout(() -> channel.sendMessage("Timeout!").queue())
 *     .start();
 * }</pre>
 */
public class JDAFluent {

    private final JDA jda;
    private final Buttons buttons;
    private final Dialogs dialogs;
    private final Panels panels;
    private final Modals modals;
    private final Selects selects;
    private final Awaiters awaiters;

    /**
     * Create a new JDAFluent instance.
     *
     * @param jda the JDA instance to use
     */
    public JDAFluent(@NotNull JDA jda) {
        this.jda = jda;
        this.buttons = new Buttons();
        this.dialogs = new Dialogs(buttons);
        this.panels = new Panels(buttons);
        this.modals = new Modals();
        this.selects = new Selects();
        this.awaiters = new Awaiters(jda);

        // Auto-install listener
        jda.addEventListener(asListener());
    }

    /**
     * Get the JDA instance.
     *
     * @return the JDA instance
     */
    @NotNull
    public JDA jda() {
        return jda;
    }

    /**
     * Get the buttons registry for low-level button management.
     *
     * @return the Buttons instance
     */
    @NotNull
    public Buttons buttons() {
        return buttons;
    }

    /**
     * Get the dialogs factory for ephemeral interactions.
     *
     * @return the Dialogs instance
     */
    @NotNull
    public Dialogs dialogs() {
        return dialogs;
    }

    /**
     * Get the panels factory for permanent interactions.
     *
     * @return the Panels instance
     */
    @NotNull
    public Panels panels() {
        return panels;
    }

    /**
     * Get the modals factory for modal dialogs.
     *
     * @return the Modals instance
     */
    @NotNull
    public Modals modals() {
        return modals;
    }

    /**
     * Get the selects factory for select menus.
     *
     * @return the Selects instance
     */
    @NotNull
    public Selects selects() {
        return selects;
    }

    /**
     * Get the awaiters factory for waiting on events.
     *
     * @return the Awaiters instance
     */
    @NotNull
    public Awaiters awaiters() {
        return awaiters;
    }

    /**
     * Get a combined listener for all interactions.
     *
     * @return a ListenerAdapter that handles all interaction events
     */
    @NotNull
    public ListenerAdapter asListener() {
        return new ListenerAdapter() {
            @Override
            public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
                buttons.handle(event);
            }

            @Override
            public void onModalInteraction(@NotNull ModalInteractionEvent event) {
                modals.handle(event);
            }

            @Override
            public void onStringSelectInteraction(@NotNull StringSelectInteractionEvent event) {
                selects.handle(event);
            }
        };
    }

    /**
     * Shutdown and cleanup resources.
     */
    public void shutdown() {
        buttons.shutdown();
        awaiters.shutdown();
    }
}