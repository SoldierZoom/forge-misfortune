package net.soldierzoom.misfortune.curse.behaviour.helper;

import net.minecraft.util.Mth;

import java.awt.image.BufferedImage;

public class GradientMap {
    public static BufferedImage apply(BufferedImage src, int shadow, int mid, int highlight, float strength) {
        var out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);

                // perceived brightness, 0 to 1
                float lum = (0.299f * ((argb >> 16) & 0xFF)
                        + 0.587f * ((argb >> 8) & 0xFF)
                        + 0.114f * (argb & 0xFF)) / 255f;

                int target = lum < 0.5f
                        ? mix(shadow, mid, lum * 2f)
                        : mix(mid, highlight, (lum - 0.5f) * 2f);

                // blend with the original, keeping its alpha
                out.setRGB(x, y, (argb & 0xFF000000) | mix(argb, target, strength));
            }
        }
        return out;
    }

    private static int mix(int from, int to, float t) {
        int r = (int) Mth.lerp(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
        int b = (int) Mth.lerp(t, from & 0xFF, to & 0xFF);
        return (r << 16) | (g << 8) | b;
    }
}
