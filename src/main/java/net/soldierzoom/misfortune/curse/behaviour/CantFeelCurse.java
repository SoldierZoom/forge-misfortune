package net.soldierzoom.misfortune.curse.behaviour;

import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;

public class CantFeelCurse {
    //stops rendering health & food gui
    public static void renderOverlay(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()
                || event.getOverlay() == VanillaGuiOverlay.FOOD_LEVEL.type()) {
            event.setCanceled(true);
        }
    }
}
