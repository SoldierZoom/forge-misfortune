package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.custom.CurseChangedEvent;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

import java.util.Set;

public class PlayerCurse {
    public static PlayerCurseComponent get(Player p) {
        return p.getCapability(CurseCapability.PLAYER_CURSE).orElseThrow(
                () -> new IllegalStateException("Curse capability missing on player!")
        );
    }

    public static PlayerCurseComponent getOrNull(Player p) {
        return p.getCapability(CurseCapability.PLAYER_CURSE).orElse(null);
    }

    public static boolean isAssigned(Player p) {
        return !get(p).isEmpty();
    }

    public static void setAndSync(Set<PlayerCurseType> curses, ServerPlayer sp) {
        get(sp).set(curses);//set curse server side

        //post event
        MinecraftForge.EVENT_BUS.post(new CurseChangedEvent(sp, curses));

        //sync with client
        ModNetwork.sendToClient(
                new S2C_CurseSyncPacket(curses,ItemCurse.get(sp).getAll()),
                sp
        );

    }
}
