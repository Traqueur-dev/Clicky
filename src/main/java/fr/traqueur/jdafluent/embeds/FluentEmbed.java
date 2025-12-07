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
     */
    @NotNull
    public static FluentEmbed create() {
        return new FluentEmbed();
    }

    /**
     * Create from an existing EmbedBuilder.
     */
    @NotNull
    public static FluentEmbed from(@NotNull EmbedBuilder builder) {
        return new FluentEmbed(builder);
    }

    /**
     * Create from a template.
     */
    @NotNull
    public static FluentEmbed from(@NotNull EmbedTemplate template) {
        return template.newEmbed();
    }

    // ===== Title & Description =====

    @NotNull
    public FluentEmbed title(@NotNull String title) {
        builder.setTitle(title);
        return this;
    }

    @NotNull
    public FluentEmbed title(@NotNull String title, @NotNull String url) {
        builder.setTitle(title, url);
        return this;
    }

    /**
     * Title with formatting placeholders.
     */
    @NotNull
    public FluentEmbed titleFormat(@NotNull String format, @NotNull Object... args) {
        builder.setTitle(String.format(format, args));
        return this;
    }

    @NotNull
    public FluentEmbed description(@NotNull String description) {
        builder.setDescription(description);
        return this;
    }

    /**
     * Description with formatting placeholders.
     */
    @NotNull
    public FluentEmbed description(@NotNull String format, @NotNull Object... args) {
        builder.setDescription(String.format(format, args));
        return this;
    }

    /**
     * Append to description.
     */
    @NotNull
    public FluentEmbed appendDescription(@NotNull String content) {
        builder.appendDescription(content);
        return this;
    }

    // ===== Color =====

    @NotNull
    public FluentEmbed color(@NotNull Color color) {
        builder.setColor(color);
        return this;
    }

    @NotNull
    public FluentEmbed color(int rgb) {
        builder.setColor(rgb);
        return this;
    }

    /**
     * Color from hex string (with or without #).
     */
    @NotNull
    public FluentEmbed color(@NotNull String hex) {
        String cleanHex = hex.startsWith("#") ? hex.substring(1) : hex;
        builder.setColor(Integer.parseInt(cleanHex, 16));
        return this;
    }

    // Preset colors
    @NotNull
    public FluentEmbed colorSuccess() {
        return color(0x57F287);
    }

    @NotNull
    public FluentEmbed colorError() {
        return color(0xED4245);
    }

    @NotNull
    public FluentEmbed colorWarning() {
        return color(0xFEE75C);
    }

    @NotNull
    public FluentEmbed colorInfo() {
        return color(0x5865F2);
    }

    // ===== Fields =====

    @NotNull
    public FluentEmbed field(@NotNull String name, @NotNull Object value) {
        builder.addField(name, String.valueOf(value), false);
        return this;
    }

    @NotNull
    public FluentEmbed field(@NotNull String name, @NotNull Object value, boolean inline) {
        builder.addField(name, String.valueOf(value), inline);
        return this;
    }

    @NotNull
    public FluentEmbed fieldInline(@NotNull String name, @NotNull Object value) {
        builder.addField(name, String.valueOf(value), true);
        return this;
    }

    /**
     * Add a blank field (spacer).
     */
    @NotNull
    public FluentEmbed blankField(boolean inline) {
        builder.addBlankField(inline);
        return this;
    }

    /**
     * Add multiple inline fields at once.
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

    @NotNull
    public FluentEmbed author(@NotNull String name) {
        builder.setAuthor(name);
        return this;
    }

    @NotNull
    public FluentEmbed author(@NotNull String name, @Nullable String url) {
        builder.setAuthor(name, url);
        return this;
    }

    @NotNull
    public FluentEmbed author(@NotNull String name, @Nullable String url, @Nullable String iconUrl) {
        builder.setAuthor(name, url, iconUrl);
        return this;
    }

    // ===== Footer =====

    @NotNull
    public FluentEmbed footer(@NotNull String text) {
        builder.setFooter(text);
        return this;
    }

    @NotNull
    public FluentEmbed footer(@NotNull String text, @Nullable String iconUrl) {
        builder.setFooter(text, iconUrl);
        return this;
    }

    /**
     * Footer with formatting placeholders.
     */
    @NotNull
    public FluentEmbed footerFormat(@NotNull String format, @NotNull Object... args) {
        builder.setFooter(String.format(format, args));
        return this;
    }

    // ===== Images =====

    @NotNull
    public FluentEmbed thumbnail(@NotNull String url) {
        builder.setThumbnail(url);
        return this;
    }

    @NotNull
    public FluentEmbed image(@NotNull String url) {
        builder.setImage(url);
        return this;
    }

    // ===== Timestamp =====

    @NotNull
    public FluentEmbed timestamp(@NotNull TemporalAccessor timestamp) {
        builder.setTimestamp(timestamp);
        return this;
    }

    @NotNull
    public FluentEmbed timestampNow() {
        builder.setTimestamp(Instant.now());
        return this;
    }

    // ===== Build & Send =====

    /**
     * Build the MessageEmbed.
     */
    @NotNull
    public MessageEmbed build() {
        return builder.build();
    }

    /**
     * Get the underlying EmbedBuilder.
     */
    @NotNull
    public EmbedBuilder toBuilder() {
        return builder;
    }

    /**
     * Send to a channel.
     */
    @NotNull
    public MessageCreateAction send(@NotNull MessageChannel channel) {
        return channel.sendMessageEmbeds(build());
    }

    /**
     * Send to a channel and queue.
     */
    public void sendAndQueue(@NotNull MessageChannel channel) {
        send(channel).queue();
    }

    /**
     * Send to a channel with callback.
     */
    public void sendAndQueue(@NotNull MessageChannel channel, @NotNull Consumer<net.dv8tion.jda.api.entities.Message> callback) {
        send(channel).queue(callback);
    }

}