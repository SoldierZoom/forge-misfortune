package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.item.ModItems;

import java.util.List;

public class AttachCurseCapability {
    public static void player(AttachCapabilitiesEvent<Entity> e) {
        //adds empty player curse capability to player with limit of 1 and empty item capability with no limit
        e.addCapability(CurseCapability.PLAYER_KEY, new CurseCapability.PlayerProvider(1));
        e.addCapability(CurseCapability.ITEM_KEY, new CurseCapability.ItemProvider());
    }

    public static void items(AttachCapabilitiesEvent<ItemStack> e) {
        ItemStack stack = e.getObject();

        if (stack.is(ModItems.ONE_RING.get())) {//adds item curse capability to one ring with two ring curses
            e.addCapability(CurseCapability.ITEM_KEY, new CurseCapability.ItemProvider(2, List.of(ItemCurseType.ONE_RING_HELD,ItemCurseType.ONE_RING_INV)));
        }
    }
}

