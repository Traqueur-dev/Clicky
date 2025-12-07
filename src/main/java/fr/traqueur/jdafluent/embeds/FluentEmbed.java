package fr.traqueur.jdafluent.embeds;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.time.Instant;
import java.time.temporal.TemporalAccessor;
import java.util.function.Consumer;

/**
 * Fluent builder for embeds with formatting helpers.
 */
public class FluentEmbed {

    private final EmbedBuilder builder;

    private FluentEmbed() {
        this.builder = new EmbedBuilder();
    }

    private FluentEmbed(@NotNull EmbedBuilder builder) {
        this.builder = builder;
    }

    /**
     * Create a new fluent embed.
     *
     * @return a new FluentEmbed instance
     */
    @NotNull
    public static FluentEmbed create() {
        return new FluentEmbed();
    }

    /**
     * Create from an existing EmbedBuilder.
     *
     * @param builder the EmbedBuilder to wrap
     * @return a new FluentEmbed instance wrapping the builder
     */
    @NotNull
    public static FluentEmbed from(@NotNull EmbedBuilder builder) {
        return new FluentEmbed(builder);
    }

    /**
     * Create from a template.
     *
     * @param template the EmbedTemplate to use
     * @return a new FluentEmbed instance based on the template
     */
    @NotNull
    public static FluentEmbed from(@NotNull EmbedTemplate template) {
        return template.newEmbed();
    }

    // ===== Title & Description =====

    /**
     * Set the embed title.
     *
     * @param title the title text
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed title(@NotNull String title) {
        builder.setTitle(title);
        return this;
    }

    /**
     * Set the embed title with a URL link.
     *
     * @param title the title text
     * @param url the URL to link the title to
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed title(@NotNull String title, @NotNull String url) {
        builder.setTitle(title, url);
        return this;
    }

    /**
     * Title with formatting placeholders.
     *
     * @param format the format string
     * @param args the arguments for the format string
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed titleFormat(@NotNull String format, @NotNull Object... args) {
        builder.setTitle(String.format(format, args));
        return this;
    }

    /**
     * Set the embed description.
     *
     * @param description the description text
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed description(@NotNull String description) {
        builder.setDescription(description);
        return this;
    }

    /**
     * Description with formatting placeholders.
     *
     * @param format the format string
     * @param args the arguments for the format string
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed description(@NotNull String format, @NotNull Object... args) {
        builder.setDescription(String.format(format, args));
        return this;
    }

    /**
     * Append to description.
     *
     * @param content the content to append to the description
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed appendDescription(@NotNull String content) {
        builder.appendDescription(content);
        return this;
    }

    // ===== Color =====

    /**
     * Set the embed color.
     *
     * @param color the Color object
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed color(@NotNull Color color) {
        builder.setColor(color);
        return this;
    }

    /**
     * Set the embed color from RGB integer.
     *
     * @param rgb the RGB color value
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed color(int rgb) {
        builder.setColor(rgb);
        return this;
    }

    /**
     * Color from hex string (with or without #).
     *
     * @param hex the hex color string (e.g., "#FF5733" or "FF5733")
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed color(@NotNull String hex) {
        String cleanHex = hex.startsWith("#") ? hex.substring(1) : hex;
        builder.setColor(Integer.parseInt(cleanHex, 16));
        return this;
    }

    // Preset colors

    /**
     * Set color to success green.
     *
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed colorSuccess() {
        return color(0x57F287);
    }

    /**
     * Set color to error red.
     *
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed colorError() {
        return color(0xED4245);
    }

    /**
     * Set color to warning yellow.
     *
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed colorWarning() {
        return color(0xFEE75C);
    }

    /**
     * Set color to info blue.
     *
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed colorInfo() {
        return color(0x5865F2);
    }

    // ===== Fields =====

    /**
     * Add a field to the embed (not inline).
     *
     * @param name the field name
     * @param value the field value
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed field(@NotNull String name, @NotNull Object value) {
        builder.addField(name, String.valueOf(value), false);
        return this;
    }

    /**
     * Add a field to the embed.
     *
     * @param name the field name
     * @param value the field value
     * @param inline whether the field should be inline
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed field(@NotNull String name, @NotNull Object value, boolean inline) {
        builder.addField(name, String.valueOf(value), inline);
        return this;
    }

    /**
     * Add an inline field to the embed.
     *
     * @param name the field name
     * @param value the field value
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed fieldInline(@NotNull String name, @NotNull Object value) {
        builder.addField(name, String.valueOf(value), true);
        return this;
    }

    /**
     * Add a blank field (spacer).
     *
     * @param inline whether the blank field should be inline
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed blankField(boolean inline) {
        builder.addBlankField(inline);
        return this;
    }

    /**
     * Add multiple inline fields at once.
     *
     * @param namesAndValues alternating field names and values (must be even number of arguments)
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed fieldsInline(@NotNull Object... namesAndValues) {
        if (namesAndValues.length % 2 != 0) {
            throw new IllegalArgumentException("Must provide name-value pairs");
        }
        for (int i = 0; i < namesAndValues.length; i += 2) {
            fieldInline(String.valueOf(namesAndValues[i]), namesAndValues[i + 1]);
        }
        return this;
    }

    // ===== Author =====

    /**
     * Set the embed author.
     *
     * @param name the author name
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed author(@NotNull String name) {
        builder.setAuthor(name);
        return this;
    }

    /**
     * Set the embed author with URL.
     *
     * @param name the author name
     * @param url the author URL
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed author(@NotNull String name, @Nullable String url) {
        builder.setAuthor(name, url);
        return this;
    }

    /**
     * Set the embed author with URL and icon.
     *
     * @param name the author name
     * @param url the author URL
     * @param iconUrl the author icon URL
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed author(@NotNull String name, @Nullable String url, @Nullable String iconUrl) {
        builder.setAuthor(name, url, iconUrl);
        return this;
    }

    // ===== Footer =====

    /**
     * Set the embed footer.
     *
     * @param text the footer text
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed footer(@NotNull String text) {
        builder.setFooter(text);
        return this;
    }

    /**
     * Set the embed footer with icon.
     *
     * @param text the footer text
     * @param iconUrl the footer icon URL
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed footer(@NotNull String text, @Nullable String iconUrl) {
        builder.setFooter(text, iconUrl);
        return this;
    }

    /**
     * Footer with formatting placeholders.
     *
     * @param format the format string
     * @param args the arguments for the format string
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed footerFormat(@NotNull String format, @NotNull Object... args) {
        builder.setFooter(String.format(format, args));
        return this;
    }

    // ===== Images =====

    /**
     * Set the embed thumbnail.
     *
     * @param url the thumbnail image URL
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed thumbnail(@NotNull String url) {
        builder.setThumbnail(url);
        return this;
    }

    /**
     * Set the embed image.
     *
     * @param url the image URL
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed image(@NotNull String url) {
        builder.setImage(url);
        return this;
    }

    // ===== Timestamp =====

    /**
     * Set the embed timestamp.
     *
     * @param timestamp the timestamp
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed timestamp(@NotNull TemporalAccessor timestamp) {
        builder.setTimestamp(timestamp);
        return this;
    }

    /**
     * Set the timestamp to the current time.
     *
     * @return this FluentEmbed instance for chaining
     */
    @NotNull
    public FluentEmbed timestampNow() {
        builder.setTimestamp(Instant.now());
        return this;
    }

    // ===== Build & Send =====

    /**
     * Build the MessageEmbed.
     *
     * @return the built MessageEmbed
     */
    @NotNull
    public MessageEmbed build() {
        return builder.build();
    }

    /**
     * Get the underlying EmbedBuilder.
     *
     * @return the underlying EmbedBuilder
     */
    @NotNull
    public EmbedBuilder toBuilder() {
        return builder;
    }

    /**
     * Send to a channel.
     *
     * @param channel the channel to send the embed to
     * @return the MessageCreateAction for further configuration
     */
    @NotNull
    public MessageCreateAction send(@NotNull MessageChannel channel) {
        return channel.sendMessageEmbeds(build());
    }

    /**
     * Send to a channel and queue.
     *
     * @param channel the channel to send the embed to
     */
    public void sendAndQueue(@NotNull MessageChannel channel) {
        send(channel).queue();
    }

    /**
     * Send to a channel with callback.
     *
     * @param channel the channel to send the embed to
     * @param callback the callback to execute when the message is sent
     */
    public void sendAndQueue(@NotNull MessageChannel channel, @NotNull Consumer<net.dv8tion.jda.api.entities.Message> callback) {
        send(channel).queue(callback);
    }

}