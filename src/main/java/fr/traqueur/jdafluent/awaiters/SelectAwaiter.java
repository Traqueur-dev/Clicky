package fr.traqueur.jdafluent.awaiters;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Awaiter for select menu interactions.
 * <p>
 * Allows waiting for and filtering select menu interaction events with various constraints
 * like specific messages, menu IDs, users, channels, and timeouts. Can automatically
 * disable components after interaction.
 * <p>
 * Example usage:
 * <pre>{@code
 * // Wait for any select menu interaction from a specific user
 * awaiters.select()
 *     .fromUser(user)
 *     .timeout(Duration.ofMinutes(5))
 *     .onTimeout(() -> channel.sendMessage("Selection timed out!").queue())
 *     .await(event -> {
 *         List<String> selected = event.getValues();
 *         event.reply("You selected: " + String.join(", ", selected)).queue();
 *     });
 *
 * // Wait for a specific menu and disable components after selection
 * awaiters.select()
 *     .onMessage(message)
 *     .withId("role_select")
 *     .disableOnSelect()
 *     .await(event -> {
 *         // Handle role selection
 *     });
 * }</pre>
 */
public class SelectAwaiter extends Awaiter<StringSelectInteractionEvent, StringSelectInteractionEvent, SelectAwaiter> {

    private Message onMessage;
    private String menuId;
    private boolean disableOnSelect = false;

    /**
     * Create a new select menu awaiter.
     *
     * @param awaiters the awaiter registry
     */
    public SelectAwaiter(@NotNull Awaiters awaiters) {
        super(awaiters);
    }

    /**
     * Only accept selections on menus attached to this message.
     *
     * @param message the message to filter select menu interactions by
     * @return this awaiter for chaining
     */
    @NotNull
    public SelectAwaiter onMessage(@NotNull Message message) {
        this.onMessage = message;
        return this;
    }

    /**
     * Only accept selections on a specific menu ID.
     *
     * @param menuId the select menu component ID to filter by
     * @return this awaiter for chaining
     */
    @NotNull
    public SelectAwaiter withId(@NotNull String menuId) {
        this.menuId = menuId;
        return this;
    }

    /**
     * Disable all components on the message after a selection is made.
     *
     * @return this awaiter for chaining
     */
    @NotNull
    public SelectAwaiter disableOnSelect() {
        this.disableOnSelect = true;
        return this;
    }

    @Override
    @NotNull
    protected SelectAwaiter self() {
        return this;
    }

    @Override
    @NotNull
    protected Class<StringSelectInteractionEvent> getEventClass() {
        return StringSelectInteractionEvent.class;
    }

    @Override
    @Nullable
    protected User extractUser(@NotNull StringSelectInteractionEvent event) {
        return event.getUser();
    }

    @Override
    @Nullable
    protected MessageChannel extractChannel(@NotNull StringSelectInteractionEvent event) {
        return event.getChannel();
    }

    @Override
    @NotNull
    protected StringSelectInteractionEvent extractResult(@NotNull StringSelectInteractionEvent event) {
        return event;
    }

    @Override
    protected boolean shouldIgnore(@NotNull StringSelectInteractionEvent event) {
        if (onMessage != null && event.getMessageIdLong() != onMessage.getIdLong()) {
            return true;
        }

        if (menuId != null && !event.getComponentId().equals(menuId)) {
            return true;
        }

        return false;
    }

    @Override
    protected void onMatch(@NotNull StringSelectInteractionEvent event) {
        if (disableOnSelect) {
            event.editComponents(
                event.getMessage().getComponents().stream()
                    .filter(c -> c.getType() == Component.Type.ACTION_ROW)
                    .map(c -> c.asActionRow().asDisabled())
                    .toList()
            ).queue(v -> {}, e -> {});
        }
    }
}