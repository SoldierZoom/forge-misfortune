package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

import java.util.Set;

public class ItemCurse {
    public static ItemCurseComponent get(ItemStack i) {
        var temp = i.getCapability(CurseCapability.ITEM_CURSE).orElse(null);
        return (ItemCurseComponent) temp;
    }
    public static ItemCurseComponent get(Player p) {
        return p.getCapability(CurseCapability.ITEM_CURSE).orElse(null);
    }

    public static void transfer(ItemCurseType c, ServerPlayer sp) {
        get(sp).add(c);
        sync(sp);
    }

    public static void remove(ItemCurseType c, ServerPlayer sp) {
        get(sp).remove(c);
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
