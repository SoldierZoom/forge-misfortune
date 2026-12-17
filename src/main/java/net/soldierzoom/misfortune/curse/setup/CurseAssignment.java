package net.soldierzoom.misfortune.curse.setup;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

import java.util.HashSet;
import java.util.Set;

public class CurseAssignment {
    private static final PlayerCurseType[] POOL = {
            PlayerCurseType.BLINDNESS,
            PlayerCurseType.DEAFNESS,
            PlayerCurseType.CANT_FEEL
    };

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;

        if (!PlayerCurse.isAssigned(sp)) {
            Set<PlayerCurseType> picked = new HashSet<>();
            picked.add(pickRandom(sp.getRandom()));
            PlayerCurse.setAndSync(picked, sp);
        } else {
            //update client
            ModNetwork.sendToClient(
                    new S2C_CurseSyncPacket(PlayerCurse.get(sp).getAll(),ItemCurse.get(sp).getAll()),
                    sp
            );
        }
    }

    private PlayerCurseType pickRandom(RandomSource rng) {
        return POOL[rng.nextInt(POOL.length)];
    }
}
