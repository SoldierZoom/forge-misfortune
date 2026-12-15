package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.soldierzoom.misfortune.curse.main.CurseType;
import net.soldierzoom.misfortune.curse.main.ICurse;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.CurseChangedEvent;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

public class PlayerCurse {
    public static ICurse<PlayerCurseType> get(Player p) {
        return p.getCapability(CurseCapability.PLAYER_CURSE).orElseThrow(
                () -> new IllegalStateException("Curse capability missing on player!")
        );
    }

    public static ICurse<PlayerCurseType> getOrNull(Player p) {
        return p.getCapability(CurseCapability.PLAYER_CURSE).orElse(null);
    }

    public static boolean isAssigned(Player p) {
        return get(p).isAssigned();
    }

    public static void setAndSync(PlayerCurseType curse, ServerPlayer sp) {
        get(sp).set(curse);//set curse server side

        //post event
        MinecraftForge.EVENT_BUS.post(new CurseChangedEvent(sp, curse));

        //sync with client
        ModNetwork.sendToClient(
                new S2C_CurseSyncPacket(curse),
                sp
        );

    }
}
