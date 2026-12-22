package net.soldierzoom.misfortune.events;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.behaviour.BlindnessCurse;
import net.soldierzoom.misfortune.curse.behaviour.CantFeelCurse;
import net.soldierzoom.misfortune.curse.behaviour.DeafnessCurse;
import net.soldierzoom.misfortune.curse.behaviour.OneRingCurse;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.custom.CurseChangedEvent;
import net.soldierzoom.misfortune.mixin.EntityRendererAccessor;

import java.util.List;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModClientEvents {
    private static final BlindnessCurse blindnessCurse = new BlindnessCurse();


    @SubscribeEvent
    public static void onCurseChange(CurseChangedEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player!=event.getPlayer()) return;

        blindnessCurse.onCurseChange(event.getCurses().contains(PlayerCurseType.BLINDNESS),mc);
    }
    @SubscribeEvent
    public static void onLoggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
        blindnessCurse.toggleBlindShader(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !PlayerCurse.get(mc.player).has(PlayerCurseType.BLINDNESS)) return;

        blindnessCurse.renderFog(event);
    }
    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !PlayerCurse.get(mc.player).has(PlayerCurseType.BLINDNESS)) return;

        blindnessCurse.renderFogColour(event);
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null) return;

        if(curse.has(PlayerCurseType.DEAFNESS)) DeafnessCurse.playSound(event);
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null) return;

        if(curse.has(PlayerCurseType.CANT_FEEL)) CantFeelCurse.renderOverlay(event);
    }

    @SubscribeEvent
    public static void beforeRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemCurseComponent curse = ItemCurse.get(mc.player);
        if (curse == null) return;

        if (curse.has(ItemCurseType.ONE_RING_HELD)) OneRingCurse.renderPlayer(event.getRenderer());

    }


    //client tick
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;//skip end phase
        Minecraft mc = Minecraft.getInstance();

        blindnessCurse.tick(mc);
    }
}
