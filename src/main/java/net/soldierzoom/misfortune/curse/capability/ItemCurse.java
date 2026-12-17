package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

import java.util.Set;

public class ItemCurse {
    public static CurseComponent<ItemCurseType> get(ItemStack i) {
        return i.getCapability(CurseCapability.ITEM_CURSE).orElse(null);
    }
    public static CurseComponent<ItemCurseType> get(Player p) {
        return p.getCapability(CurseCapability.ITEM_CURSE).orElse(null);
    }

    public static void transfer(ItemStack i, ServerPlayer sp) {
        get(sp).add(get(i).get());
        sync(sp);
    }

    public static void remove(ItemStack i, ServerPlayer sp) {
        get(sp).remove(get(i).get());
        sync(sp);
    }

    private static void sync(ServerPlayer sp) {
        var curses = get(sp).getAll();
        System.out.println("Curses: " + curses);
        //sync with client
        ModNetwork.sendToClient(

                new S2C_CurseSyncPacket(PlayerCurse.get(sp).getAll(),curses),
                sp
        );
    }
}
