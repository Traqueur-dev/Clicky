package fr.traqueur.jdafluent.embeds;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;

/**
 * Reusable embed template with predefined styling.
 */
public class EmbedTemplate {

    private final Color color;
    private final String footerText;
    private final String footerIcon;
    private final String authorName;
    private final String authorUrl;
    private final String authorIcon;
    private final String thumbnail;
    private final boolean timestampNow;

    private EmbedTemplate(Builder builder) {
        this.color = builder.color;
        this.footerText = builder.footerText;
        this.footerIcon = builder.footerIcon;
        this.authorName = builder.authorName;
        this.authorUrl = builder.authorUrl;
        this.authorIcon = builder.authorIcon;
        this.thumbnail = builder.thumbnail;
        this.timestampNow = builder.timestampNow;
    }

    /**
     * Create a new template builder.
     *
     * @return a new Builder instance
     */
    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    // Preset templates

    /**
     * Success template (green).
     *
     * @return a success-styled EmbedTemplate
     */
    @NotNull
    public static EmbedTemplate success() {
        return builder().color(0x57F287).build();
    }

    /**
     * Error template (red).
     *
     * @return an error-styled EmbedTemplate
     */
    @NotNull
    public static EmbedTemplate error() {
        return builder().color(0xED4245).build();
    }

    /**
     * Warning template (yellow).
     *
     * @return a warning-styled EmbedTemplate
     */
    @NotNull
    public static EmbedTemplate warning() {
        return builder().color(0xFEE75C).build();
    }

    /**
     * Info template (blurple).
     *
     * @return an info-styled EmbedTemplate
     */
    @NotNull
    public static EmbedTemplate info() {
        return builder().color(0x5865F2).build();
    }

    /**
     * Create a new FluentEmbed with this template's styling.
     *
     * @return a new FluentEmbed with this template's properties applied
     */
    @NotNull
    public FluentEmbed newEmbed() {
        FluentEmbed embed = FluentEmbed.create();

        if (color != null) {
            embed.color(color);
        }
        if (footerText != null) {
            embed.footer(footerText, footerIcon);
        }
        if (authorName != null) {
            embed.author(authorName, authorUrl, authorIcon);
        }
        if (thumbnail != null) {
            embed.thumbnail(thumbnail);
        }
        if (timestampNow) {
            embed.timestampNow();
        }

        return embed;
    }

    /**
     * Shortcut: create embed with title.
     *
     * @param title the embed title
     * @return a new FluentEmbed with this template's styling and the given title
     */
    @NotNull
    public FluentEmbed withTitle(@NotNull String title) {
        return newEmbed().title(title);
    }

    /**
     * Shortcut: create embed with title and description.
     *
     * @param title the embed title
     * @param description the embed description
     * @return a new FluentEmbed with this template's styling and the given title and description
     */
    @NotNull
    public FluentEmbed withTitle(@NotNull String title, @NotNull String description) {
        return newEmbed().title(title).description(description);
    }

    /**
     * Shortcut: create embed with description only.
     *
     * @param description the embed description
     * @return a new FluentEmbed with this template's styling and the given description
     */
    @NotNull
    public FluentEmbed withDescription(@NotNull String description) {
        return newEmbed().description(description);
    }

    /**
     * Builder for creating embed templates with predefined styling.
     * <p>
     * Provides a fluent API to configure common embed properties that will be
     * applied to all embeds created from the template.
     */
    public static class Builder {

        private Color color;
        private String footerText;
        private String footerIcon;
        private String authorName;
        private String authorUrl;
        private String authorIcon;
        private String thumbnail;
        private boolean timestampNow;

        private Builder() {}

        /**
         * Set the embed color.
         *
         * @param color the color to use
         * @return this builder for chaining
         */
        @NotNull
        public Builder color(@NotNull Color color) {
            this.color = color;
            return this;
        }

        /**
         * Set the embed color from an RGB integer.
         *
         * @param rgb the RGB color value (e.g., 0x5865F2 for blurple)
         * @return this builder for chaining
         */
        @NotNull
        public Builder color(int rgb) {
            this.color = new Color(rgb);
            return this;
        }

        /**
         * Set the embed color from a hex string.
         *
         * @param hex the hex color string (with or without '#' prefix)
         * @return this builder for chaining
         */
        @NotNull
        public Builder color(@NotNull String hex) {
            String cleanHex = hex.startsWith("#") ? hex.substring(1) : hex;
            this.color = new Color(Integer.parseInt(cleanHex, 16));
            return this;
        }

        /**
         * Set the footer text.
         *
         * @param text the footer text
         * @return this builder for chaining
         */
        @NotNull
        public Builder footer(@NotNull String text) {
            this.footerText = text;
            return this;
        }

        /**
         * Set the footer text and icon.
         *
         * @param text    the footer text
         * @param iconUrl the URL of the footer icon image, or null for no icon
         * @return this builder for chaining
         */
        @NotNull
        public Builder footer(@NotNull String text, @Nullable String iconUrl) {
            this.footerText = text;
            this.footerIcon = iconUrl;
            return this;
        }

        /**
         * Set the author name.
         *
         * @param name the author name
         * @return this builder for chaining
         */
        @NotNull
        public Builder author(@NotNull String name) {
            this.authorName = name;
            return this;
        }

        /**
         * Set the author name and URL.
         *
         * @param name the author name
         * @param url  the URL to link the author name to, or null for no link
         * @return this builder for chaining
         */
        @NotNull
        public Builder author(@NotNull String name, @Nullable String url) {
            this.authorName = name;
            this.authorUrl = url;
            return this;
        }

        /**
         * Set the author name, URL, and icon.
         *
         * @param name    the author name
         * @param url     the URL to link the author name to, or null for no link
         * @param iconUrl the URL of the author icon image, or null for no icon
         * @return this builder for chaining
         */
        @NotNull
        public Builder author(@NotNull String name, @Nullable String url, @Nullable String iconUrl) {
            this.authorName = name;
            this.authorUrl = url;
            this.authorIcon = iconUrl;
            return this;
        }

        /**
         * Set the thumbnail image.
         *
         * @param url the URL of the thumbnail image
         * @return this builder for chaining
         */
        @NotNull
        public Builder thumbnail(@NotNull String url) {
            this.thumbnail = url;
            return this;
        }

        /**
         * Set embeds to automatically include the current timestamp.
         *
         * @return this builder for chaining
         */
        @NotNull
        public Builder timestampNow() {
            this.timestampNow = true;
            return this;
        }

        /**
         * Build the embed template.
         *
         * @return the configured embed template
         */
        @NotNull
        public EmbedTemplate build() {
            return new EmbedTemplate(this);
        }
    }
}