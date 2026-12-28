package net.soldierzoom.misfortune.events;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.behaviour.client.BlindnessCurseClient;
import net.soldierzoom.misfortune.curse.behaviour.client.CantFeelCurseClient;
import net.soldierzoom.misfortune.curse.behaviour.client.DeafnessCurseClient;
import net.soldierzoom.misfortune.curse.behaviour.client.OneRingCurseClient;
import net.soldierzoom.misfortune.curse.behaviour.helper.SkinTintHandler;
import net.soldierzoom.misfortune.curse.behaviour.server.OneRingCurse;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.ItemCurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.custom.CurseChangedEvent;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModClientEvents {
    private static final BlindnessCurseClient blindnessCurse = new BlindnessCurseClient();


    @SubscribeEvent
    public static void onCurseChange(CurseChangedEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player!=event.getPlayer()) return;

        blindnessCurse.onCurseChange(event.getCurses().contains(PlayerCurseType.BLINDNESS),mc);
        SkinTintHandler.clearCache();
    }
    @SubscribeEvent
    public static void onLoggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
        blindnessCurse.toggleBlindShader(Minecraft.getInstance());
    }
    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SkinTintHandler.clearCache();
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null || !curse.has(PlayerCurseType.BLINDNESS)) return;

        blindnessCurse.renderFog(event);
    }
    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null || !curse.has(PlayerCurseType.BLINDNESS)) return;

        blindnessCurse.renderFogColour(event);
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null) return;

        if(curse.has(PlayerCurseType.DEAFNESS)) DeafnessCurseClient.playSound(event);
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null) return;

        if(curse.has(PlayerCurseType.CANT_FEEL)) CantFeelCurseClient.renderOverlay(event);
    }

    @SubscribeEvent
    public static void beforeRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemCurseComponent curse = ItemCurse.get(mc.player);
        if (curse == null) return;

        if (curse.has(ItemCurseType.ONE_RING_HELD) && OneRingCurse.corruption(mc.player)<100) OneRingCurseClient.renderPlayer(event.getRenderer());

    }


    //client tick
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;//skip end phase
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {//skip if player null
            blindnessCurse.lastCameraType = null;
            return;
        }

        blindnessCurse.tick(mc);
    }
}
