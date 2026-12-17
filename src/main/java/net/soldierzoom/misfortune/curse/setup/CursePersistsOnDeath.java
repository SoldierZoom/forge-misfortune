package net.soldierzoom.misfortune.curse.setup;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

public class CursePersistsOnDeath {
    //server side
    @SubscribeEvent
    public void onClone(PlayerEvent.Clone e) {
        // Copy old -> new
        e.getOriginal().reviveCaps();

        CurseComponent<PlayerCurseType> oldC = PlayerCurse.get(e.getOriginal());
        CurseComponent<PlayerCurseType> newC = PlayerCurse.get(e.getEntity());

        newC.set(oldC.getAll());

        e.getOriginal().invalidateCaps();
    }
    //sync client
    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;

        ModNetwork.sendToClient(
                new S2C_CurseSyncPacket(PlayerCurse.get(sp).getAll(),ItemCurse.get(sp).getAll()),
                sp
        );
    }
}
