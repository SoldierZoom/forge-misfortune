package net.soldierzoom.misfortune.curse;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.soldierzoom.misfortune.curse.behaviour.server.OneRingCurse;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CorruptionSyncPacket;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

import java.util.HashSet;
import java.util.Set;

public class CurseSetup {
    private static final PlayerCurseType[] POOL = {
            PlayerCurseType.BLINDNESS,
            PlayerCurseType.DEAFNESS,
            PlayerCurseType.CANT_FEEL,
            PlayerCurseType.ICE
    };

    public static void login(ServerPlayer sp) {
        if (!PlayerCurse.isAssigned(sp)) {
            Set<PlayerCurseType> picked = new HashSet<>();
            picked.add(pickRandom(sp.getRandom()));
            PlayerCurse.setAndSync(picked, sp);
        } else {
            //update client
            syncClient(sp);
        }
    }

    public static void clone(PlayerEvent.Clone e) {
        //copy old -> new
        e.getOriginal().reviveCaps();

        //transfer player curses
        var oldC = PlayerCurse.get(e.getOriginal());
        var newC = PlayerCurse.get(e.getEntity());
        newC.set(oldC.getAll());

        //transfer corruption
        var corruptionVal = OneRingCurse.corruption(e.getOriginal());
        OneRingCurse.putCorruption(e.getEntity(),corruptionVal*0.5f);//halve amount on death

        e.getOriginal().invalidateCaps();
    }


    //helper funcs
    public static void syncClient(ServerPlayer sp) {
        syncCurses(sp);
        OneRingCurse.syncClient(sp);
    }


    public static void syncCurses(ServerPlayer sp) {
        ModNetwork.sendToClient(
                new S2C_CurseSyncPacket(PlayerCurse.get(sp).getAll(),ItemCurse.get(sp).getAll()),
                sp
        );
    }

    private static PlayerCurseType pickRandom(RandomSource rng) {
        return POOL[rng.nextInt(POOL.length)];
    }
}
