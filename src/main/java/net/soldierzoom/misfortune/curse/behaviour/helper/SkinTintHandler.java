package net.soldierzoom.misfortune.curse.behaviour.helper;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.util.*;

public class SkinTintHandler {
    private static final Map<UUID, ResourceLocation> TINTED_SKINS = new HashMap<>();

    public record Tint(String name, int shadow, int mid, int highlight, float strength) {
        public BufferedImage applyTint(BufferedImage original) {
            return GradientMap.apply(original,shadow,mid,highlight,strength);
        }
    }

    private static final Map<CurseType, Tint> TINTS = Map.of(
            PlayerCurseType.ICE,new Tint("ice", 0x1B2A4A, 0x6FA8D6, 0xEAF8FF, 0.8f)
    );

    public static boolean shouldTint(Player player) {
        return !getTints(player).isEmpty();
    }

    public static ResourceLocation tintSkin(Player player, ResourceLocation skin) {
        var tints = getTints(player);

        var tint = tints.get(0);//for now just get first tint as only 1 curse with

        if(tint==null) return null;//end if no tints

        var skinImg = readSkinImage(skin);
        if(skinImg==null) return null;

        var tintedBuffImg = tint.applyTint(skinImg);
        var tintedImg = toNativeImage(tintedBuffImg);
        var tintedSkin = Minecraft.getInstance()
                .getTextureManager()
                .register("misfortune/"+tint.name+"/"+player.getUUID(), new DynamicTexture(tintedImg));

        TINTED_SKINS.put(player.getUUID(),tintedSkin);

        return tintedSkin;
    }

    public static ResourceLocation getCachedTint(Player player) {
        return TINTED_SKINS.get(player.getUUID());
    }

    public static void clearCache() {
        var textures = Minecraft.getInstance().getTextureManager();

        for (var cached : TINTED_SKINS.values()) {
            textures.release(cached); //free the cached texture
        }
        TINTED_SKINS.clear();//clear hashmap
    }

    private static List<Tint> getTints(Player player) {
        List<Tint> tints = new ArrayList<>();
        for(PlayerCurseType c : PlayerCurse.get(player).getAll()) {
            if(TINTS.containsKey(c)) tints.add(TINTS.get(c));
        }
        return tints;
    }

    private static BufferedImage readSkinImage(ResourceLocation location) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(location);
        texture.bind(); // render thread only

        int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (width <= 0 || height <= 0) return null; // not loaded yet

        try (NativeImage image = new NativeImage(width, height, false)) {
            image.downloadTexture(0, false); // false keeps transparency

            var result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int abgr = image.getPixelRGBA(x, y);
                    int argb = (abgr & 0xFF00FF00)        // alpha and green stay
                            | ((abgr & 0xFF) << 16)       // red
                            | ((abgr >> 16) & 0xFF);      // blue
                    result.setRGB(x, y, argb);
                }
            }
            return result;
        }
    }

    private static NativeImage toNativeImage(BufferedImage image) {
        NativeImage result =
                new NativeImage(NativeImage.Format.RGBA, image.getWidth(), image.getHeight(), false);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;

                result.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
            }
        }
        return result;
    }
}
