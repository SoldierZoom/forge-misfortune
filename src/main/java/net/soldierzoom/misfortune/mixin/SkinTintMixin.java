package net.soldierzoom.misfortune.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.soldierzoom.misfortune.curse.behaviour.helper.SkinTintHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class SkinTintMixin {
    @Inject(method = "getSkinTextureLocation",at = @At("RETURN"),cancellable = true)
    private void misfortune$tintSkin(CallbackInfoReturnable<ResourceLocation> cir) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        if(!SkinTintHandler.shouldTint(player)) return;

        var cached = SkinTintHandler.getCachedTint(player);//check if tinted skin already made
        if(cached!=null) {
            cir.setReturnValue(cached);
            return;
        }

        var original = cir.getReturnValue();//player's base skin
        var tinted = SkinTintHandler.tintSkin(player,original);//tinted version

        if(tinted==null) return;

        cir.setReturnValue(tinted);
    }
}
