package com.openblocks.feature.paint;

/**
 * Pure Java color mixing math (CMYK subtractive pigment mixing & weighted RGB blending)
 * decoupled from Minecraft classes for JUnit testing.
 */
public final class PaintColorMath {
    private PaintColorMath() {}

    /**
     * Converts CMYK ink ratios (each in {@code [0.0, 1.0]}) into a 24-bit RGB color ({@code 0xRRGGBB}).
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code (0, 0, 0, 0)} -> White ({@code 0xFFFFFF})</li>
     *   <li>{@code (1, 0, 1, 0)} -> Green ({@code 0x00FF00})</li>
     *   <li>{@code (1, 1, 0, 0)} -> Blue ({@code 0x0000FF})</li>
     *   <li>{@code (0, 1, 1, 0)} -> Red ({@code 0xFF0000})</li>
     * </ul>
     */
    public static int mixCmyk(float cyan, float magenta, float yellow, float black) {
        float c = clamp01(cyan);
        float m = clamp01(magenta);
        float y = clamp01(yellow);
        float k = clamp01(black);

        int r = Math.round(255.0F * (1.0F - c) * (1.0F - k));
        int g = Math.round(255.0F * (1.0F - m) * (1.0F - k));
        int b = Math.round(255.0F * (1.0F - y) * (1.0F - k));
        return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    /**
     * Blends two 24-bit RGB colors using linear weight {@code t in [0.0, 1.0]}.
     */
    public static int mixRgb(int baseRgb, int addRgb, double weight) {
        double t = Math.clamp(weight, 0.0, 1.0);
        int r0 = (baseRgb >>> 16) & 0xFF;
        int g0 = (baseRgb >>> 8) & 0xFF;
        int b0 = baseRgb & 0xFF;

        int r1 = (addRgb >>> 16) & 0xFF;
        int g1 = (addRgb >>> 8) & 0xFF;
        int b1 = addRgb & 0xFF;

        int r = (int) Math.round(r0 + (r1 - r0) * t);
        int g = (int) Math.round(g0 + (g1 - g0) * t);
        int b = (int) Math.round(b0 + (b1 - b0) * t);
        return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    private static float clamp01(float v) {
        return Math.clamp(v, 0.0F, 1.0F);
    }
}
