package fr.traqueur.clicky;

import fr.traqueur.clicky.buttons.Buttons;
import fr.traqueur.clicky.dialogs.Dialogs;
import fr.traqueur.clicky.modals.Modals;
import fr.traqueur.clicky.panels.Panels;
import fr.traqueur.clicky.selects.Selects;
import fr.traqueur.clicky.awaiters.Awaiters;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

/**
 * Main entry point for Clicky.
 * <p>
 * Example usage:
 * <pre>{@code
 * Clicky clicky = new Clicky(jda);
 *
 * // Permanent panel
 * Panel<TicketCategory> tickets = clicky.panels()
 *     .<TicketCategory>choices("ticket", ctx -> createTicket(ctx))
 *     .codec(Enum::name, TicketCategory::valueOf)
 *     .choice("🎫", "Support", TicketCategory.SUPPORT)
 *     .build();
 *
 * // Ephemeral confirmation
 * channel.sendMessage("Confirm?")
 *     .setComponents(clicky.dialogs().confirm("Yes", Duration.ofMinutes(2), e -> {
 *         // handle confirmation
 *     }))
 *     .queue();
 *
 * // Modal
 * BuiltModal reportModal = clicky.modals()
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
 * clicky.awaiters()
 *     .message()
 *     .from(user)
 *     .inChannel(channel)
 *     .timeout(Duration.ofMinutes(1))
 *     .onResponse(msg -> channel.sendMessage("You said: " + msg.getContentRaw()).queue())
 *     .onTimeout(() -> channel.sendMessage("Timeout!").queue())
 *     .start();
 * }</pre>
 */
public class Clicky {

    private final JDA jda;
    private final Buttons buttons;
    private final Dialogs dialogs;
    private final Panels panels;
    private final Modals modals;
    private final Selects selects;
    private final Awaiters awaiters;
    private final ListenerAdapter listener = new ListenerAdapter() {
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

    /**
     * Create a new Clicky instance.
     *
     * @param jda the JDA instance to use
     */
    public Clicky(@NotNull JDA jda) {
        this.jda = jda;
        this.buttons = new Buttons();
        this.dialogs = new Dialogs(buttons);
        this.panels = new Panels(buttons);
        this.modals = new Modals();
        this.selects = new Selects();
        this.awaiters = new Awaiters(jda);

        // Auto-install listener
        jda.addEventListener(listener);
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
     * Set the ephemeral messages sent when a component has expired or its handler throws,
     * for buttons, panels, select menus and modals.
     *
     * @param messages the messages to use
     * @return this instance for chaining
     */
    @NotNull
    public Clicky messages(@NotNull InteractionMessages messages) {
        buttons.messages(messages);
        modals.messages(messages);
        selects.messages(messages);
        return this;
    }

    /**
     * The combined listener for all interactions. Always returns the same instance, which the
     * constructor already registered on JDA: do not register it again, or every handler would run twice.
     *
     * @return the ListenerAdapter that handles all interaction events
     */
    @NotNull
    public ListenerAdapter asListener() {
        return listener;
    }

    /**
     * Unregister the listener from JDA, unregister pending awaiters and stop the internal schedulers.
     */
    public void shutdown() {
        jda.removeEventListener(listener);
        buttons.shutdown();
        awaiters.shutdown();
    }
}
