package net.soldierzoom.misfortune.curse.behaviour.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ViewportEvent;
import net.soldierzoom.misfortune.Misfortune;

public class BlindnessCurseClient {
    private boolean shaderActive = false;
    public CameraType lastCameraType;
    private final ResourceLocation BLIND_SHADER =
            ResourceLocation.fromNamespaceAndPath(Misfortune.MOD_ID, "shaders/post/blind.json");

    //helper func
    public void toggleBlindShader(Minecraft mc) {
        if (shaderActive) {
            mc.gameRenderer.loadEffect(BLIND_SHADER);
        } else {
            mc.gameRenderer.shutdownEffect();
            shaderActive = false;
        }
    }

    //event funcs
    //recheck if shader should be applied on curse change
    public void onCurseChange(Boolean isActive, Minecraft mc) {
        shaderActive = isActive;
        toggleBlindShader(mc);
    }
    //apply fog
    public void renderFog(ViewportEvent.RenderFog event){
        event.setNearPlaneDistance(0.05F);
        event.setFarPlaneDistance(8.0F);
        event.setCanceled(true);
    }
    //set fog to black
    public void renderFogColour(ViewportEvent.ComputeFogColor event){
        event.setRed(0.0F);
        event.setGreen(0.0F);
        event.setBlue(0.0F);
    }
    public void tick(Minecraft mc) {
        //reapply shader on camera change
        CameraType current = mc.options.getCameraType();
        //loads blind shader if camera changed perspectives and shader is active
        if (lastCameraType != null && current != lastCameraType && shaderActive) {
            mc.gameRenderer.loadEffect(BLIND_SHADER);
        }
        lastCameraType = current;
    }
}
