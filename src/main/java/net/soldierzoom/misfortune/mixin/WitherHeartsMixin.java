package net.soldierzoom.misfortune.mixin;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.soldierzoom.misfortune.curse.behaviour.server.OneRingCurse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.Gui$HeartType")
public class WitherHeartsMixin {
    @Redirect(method = "forPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private static boolean misfortune$witherHearts(Player player, MobEffect effect) {
        if (effect == MobEffects.WITHER && OneRingCurse.corruption(player)>=90) {
            return true;
        }
        return player.hasEffect(effect);
    }
}
