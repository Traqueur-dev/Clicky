package fr.traqueur.clicky.awaiters;

import fr.traqueur.clicky.internal.Interactions;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Awaiter for message responses.
 */
public class MessageAwaiter extends Awaiter<MessageReceivedEvent, Message, MessageAwaiter> {

    private boolean deleteResponse = false;

    /**
     * Create a new MessageAwaiter.
     *
     * @param awaiters the parent Awaiters instance
     */
    public MessageAwaiter(@NotNull Awaiters awaiters) {
        super(awaiters);
    }

    /**
     * Delete the user's response message after processing.
     *
     * @return this MessageAwaiter for chaining
     */
    @NotNull
    public MessageAwaiter deleteResponse() {
        this.deleteResponse = true;
        return this;
    }

    /**
     * Filter to only accept non-blank messages.
     *
     * @return this MessageAwaiter for chaining
     */
    @NotNull
    public MessageAwaiter nonBlank() {
        return filter(msg -> !msg.getContentRaw().isBlank());
    }

    /**
     * Filter to only accept messages matching a pattern.
     *
     * @param regex the regular expression pattern to match
     * @return this MessageAwaiter for chaining
     */
    @NotNull
    public MessageAwaiter matching(@NotNull String regex) {
        return filter(msg -> msg.getContentRaw().matches(regex));
    }

    /**
     * Filter to only accept messages containing a substring.
     *
     * @param substring the substring to search for
     * @return this MessageAwaiter for chaining
     */
    @NotNull
    public MessageAwaiter containing(@NotNull String substring) {
        return filter(msg -> msg.getContentRaw().contains(substring));
    }

    @Override
    @NotNull
    protected MessageAwaiter self() {
        return this;
    }

    @Override
    @NotNull
    protected Class<MessageReceivedEvent> getEventClass() {
        return MessageReceivedEvent.class;
    }

    @Override
    @Nullable
    protected User extractUser(@NotNull MessageReceivedEvent event) {
        return event.getAuthor();
    }

    @Override
    @Nullable
    protected MessageChannel extractChannel(@NotNull MessageReceivedEvent event) {
        return event.getChannel();
    }

    @Override
    @NotNull
    protected Message extractResult(@NotNull MessageReceivedEvent event) {
        return event.getMessage();
    }

    @Override
    protected boolean shouldIgnore(@NotNull MessageReceivedEvent event) {
        return event.getAuthor().isBot();
    }

    @Override
    protected void onMatch(@NotNull MessageReceivedEvent event) {
        if (deleteResponse) {
            event.getMessage().delete().queue(null, Interactions.failure("deleting the awaited message"));
        }
    }
}