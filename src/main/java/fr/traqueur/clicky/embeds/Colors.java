package fr.traqueur.clicky.embeds;

import org.jetbrains.annotations.NotNull;

/**
 * Discord preset colors and hex parsing shared by {@link ClickyEmbed} and {@link EmbedTemplate}.
 */
final class Colors {

    static final int SUCCESS = 0x57F287;
    static final int ERROR = 0xED4245;
    static final int WARNING = 0xFEE75C;
    static final int INFO = 0x5865F2;

    private Colors() {
    }

    /**
     * Parse {@code #RRGGBB}, {@code RRGGBB}, {@code #RGB} or {@code RGB}.
     *
     * @param hex the hex color
     * @return the RGB value
     * @throws IllegalArgumentException if the string is not a valid hex color
     */
    static int parseHex(@NotNull String hex) {
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        if (clean.length() == 3) {
            clean = "" + clean.charAt(0) + clean.charAt(0) + clean.charAt(1) + clean.charAt(1)
                    + clean.charAt(2) + clean.charAt(2);
        }
        if (clean.length() != 6) {
            throw new IllegalArgumentException("Invalid hex color: " + hex);
        }
        try {
            return Integer.parseInt(clean, 16);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid hex color: " + hex, e);
        }
    }
}
