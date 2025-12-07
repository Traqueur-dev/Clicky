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
     */
    @NotNull
    public static Builder builder() {
        return new Builder();
    }

    // Preset templates

    /**
     * Success template (green).
     */
    @NotNull
    public static EmbedTemplate success() {
        return builder().color(0x57F287).build();
    }

    /**
     * Error template (red).
     */
    @NotNull
    public static EmbedTemplate error() {
        return builder().color(0xED4245).build();
    }

    /**
     * Warning template (yellow).
     */
    @NotNull
    public static EmbedTemplate warning() {
        return builder().color(0xFEE75C).build();
    }

    /**
     * Info template (blurple).
     */
    @NotNull
    public static EmbedTemplate info() {
        return builder().color(0x5865F2).build();
    }

    /**
     * Create a new FluentEmbed with this template's styling.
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
     */
    @NotNull
    public FluentEmbed withTitle(@NotNull String title) {
        return newEmbed().title(title);
    }

    /**
     * Shortcut: create embed with title and description.
     */
    @NotNull
    public FluentEmbed withTitle(@NotNull String title, @NotNull String description) {
        return newEmbed().title(title).description(description);
    }

    /**
     * Shortcut: create embed with description only.
     */
    @NotNull
    public FluentEmbed withDescription(@NotNull String description) {
        return newEmbed().description(description);
    }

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

        @NotNull
        public Builder color(@NotNull Color color) {
            this.color = color;
            return this;
        }

        @NotNull
        public Builder color(int rgb) {
            this.color = new Color(rgb);
            return this;
        }

        @NotNull
        public Builder color(@NotNull String hex) {
            String cleanHex = hex.startsWith("#") ? hex.substring(1) : hex;
            this.color = new Color(Integer.parseInt(cleanHex, 16));
            return this;
        }

        @NotNull
        public Builder footer(@NotNull String text) {
            this.footerText = text;
            return this;
        }

        @NotNull
        public Builder footer(@NotNull String text, @Nullable String iconUrl) {
            this.footerText = text;
            this.footerIcon = iconUrl;
            return this;
        }

        @NotNull
        public Builder author(@NotNull String name) {
            this.authorName = name;
            return this;
        }

        @NotNull
        public Builder author(@NotNull String name, @Nullable String url) {
            this.authorName = name;
            this.authorUrl = url;
            return this;
        }

        @NotNull
        public Builder author(@NotNull String name, @Nullable String url, @Nullable String iconUrl) {
            this.authorName = name;
            this.authorUrl = url;
            this.authorIcon = iconUrl;
            return this;
        }

        @NotNull
        public Builder thumbnail(@NotNull String url) {
            this.thumbnail = url;
            return this;
        }

        @NotNull
        public Builder timestampNow() {
            this.timestampNow = true;
            return this;
        }

        @NotNull
        public EmbedTemplate build() {
            return new EmbedTemplate(this);
        }
    }
}