package net.soldierzoom.misfortune.curse.behaviour.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.player.Player;
import net.soldierzoom.misfortune.curse.behaviour.server.OneRingCurse;
import net.soldierzoom.misfortune.mixin.EntityRendererAccessor;

import java.util.List;

public class OneRingCurseClient {
    //make player invis when holding ring
    public static void renderPlayer(PlayerRenderer renderer) {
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
