package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;

public class AttachCurseCapability {
    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> e) {
        if (e.getObject() instanceof Player) {
            e.addCapability(CurseCapability.PLAYER_KEY, new CurseCapability.Provider<>(PlayerCurseType.class));
        }
    }
}
