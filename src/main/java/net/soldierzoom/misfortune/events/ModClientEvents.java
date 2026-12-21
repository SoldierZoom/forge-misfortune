package net.soldierzoom.misfortune.events;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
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
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.custom.CurseChangedEvent;
import net.soldierzoom.misfortune.mixin.EntityRendererAccessor;

import java.util.List;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModClientEvents {
    private static boolean shaderActive = false;
    private static CameraType lastCameraType;

    private static final ResourceLocation BLIND_SHADER =
            ResourceLocation.fromNamespaceAndPath(Misfortune.MOD_ID, "shaders/post/blind.json");

    //helper func
    private static void toggleBlindShader(Minecraft mc) {
        if (shaderActive) {
            mc.gameRenderer.loadEffect(BLIND_SHADER);
        } else {
            mc.gameRenderer.shutdownEffect();
            shaderActive = false;
        }
    }

    //blindness curse
    //toggle blindness shader
    @SubscribeEvent
    public static void onCurseChange(CurseChangedEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player!=event.getPlayer()) return;

        shaderActive = event.getCurses().contains(PlayerCurseType.BLINDNESS);
        toggleBlindShader(mc);
    }
    @SubscribeEvent
    public static void onLoggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
        toggleBlindShader(Minecraft.getInstance());
    }
    //apply fog
    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !PlayerCurse.get(mc.player).has(PlayerCurseType.BLINDNESS)) return;
        event.setNearPlaneDistance(0.05F);
        event.setFarPlaneDistance(8.0F);
        event.setCanceled(true);
    }
    //set colour to black
    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !PlayerCurse.get(mc.player).has(PlayerCurseType.BLINDNESS)) return;

        event.setRed(0.0F);
        event.setGreen(0.0F);
        event.setBlue(0.0F);
    }


    //deafness curse
    //stops all sounds from playing unless background music
    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        CurseComponent<PlayerCurseType> curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null) return;

        if (curse.has(PlayerCurseType.DEAFNESS) && event.getSound() != null
                && event.getSound().getSource() != net.minecraft.sounds.SoundSource.MUSIC) {
            event.setSound(null);
        }
    }

    //can't feel curse
    //stops rendering health & food gui
    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        CurseComponent<PlayerCurseType> curse = PlayerCurse.getOrNull(mc.player);
        if (curse == null) return;

        if (curse.has(PlayerCurseType.CANT_FEEL)) {
            if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()
                    || event.getOverlay() == VanillaGuiOverlay.FOOD_LEVEL.type()) {

                event.setCanceled(true);
            }
        }
    }


    //one ring curse
    @SubscribeEvent
    public static void beforeRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        CurseComponent<ItemCurseType> curse = ItemCurse.get(mc.player);
        if (curse == null) return;

        if (curse.has(ItemCurseType.ONE_RING_HELD)) {
            var renderer = event.getRenderer();
            //make skin invisible
            var model = renderer.getModel();
            List<ModelPart> parts = List.of(
                    model.head, model.hat, model.body,
                    model.rightArm, model.leftArm,
                    model.rightLeg, model.leftLeg,
                    model.jacket, model.rightSleeve, model.leftSleeve,
                    model.rightPants, model.leftPants
            );
            for (int i = 0; i < parts.size(); i++) {
                parts.get(i).visible = false;
            }
            //remove shadow
            EntityRendererAccessor accessor = (EntityRendererAccessor) renderer;
            accessor.misfortune$setShadowRadius(0f);
        }

    }



    //client tick
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;//skip end phase


        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {//skip if player null
            lastCameraType = null;
            return;
        }

        //BLINDNESS CURSE
        //reapply shader on camera change
        CameraType current = mc.options.getCameraType();
        //loads blind shader if camera changed perspectives and shader is active
        if (lastCameraType != null && current != lastCameraType && shaderActive) {
            mc.gameRenderer.loadEffect(BLIND_SHADER);
        }
        lastCameraType = current;
    }
}
