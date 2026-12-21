package net.soldierzoom.misfortune.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.events.custom.PlayerEquippedCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerLostCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerPickedUpCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerUnequippedCursedItemEvent;

import java.util.*;

public class CurseEventTracker {
    private static final Map<UUID, Map<ItemCurseType, ItemStack>> previousCurses = new HashMap<>();

    //checks inv + offhand for cursed items
    public void TrackInventory(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0) return;//check every 10 ticks

        Map<ItemCurseType,ItemStack> current = new HashMap<>();
        Set<ItemStack> items = new HashSet<>(player.getInventory().items);
        items.add(player.getOffhandItem());

        //checks inv + offhand
        for (ItemStack stack : items) {
            if (stack.isEmpty()) continue;
            //extracts curse
            var curse = ItemCurse.get(stack);
            if(curse==null) continue;
            //only add curse for one item
            if (!current.containsKey(curse.get())) current.put(curse.get(), stack);
        }
        //get prior curses
        Map<ItemCurseType,ItemStack> previous = previousCurses.get(player.getUUID());
        //update with current
        previousCurses.put(player.getUUID(), current);
        //skip if null
        if (previous==null) return;
        //compare current and prior
        //if item lost
        for (ItemCurseType curseType : previous.keySet()) {
            if(!current.containsKey(curseType)) {
                MinecraftForge.EVENT_BUS.post(new PlayerLostCursedItemEvent(player,previous.get(curseType)));
            }
        }
        //if item gained
        for (ItemCurseType curseType : current.keySet()) {
            if(!previous.containsKey(curseType)) {
                MinecraftForge.EVENT_BUS.post(new PlayerPickedUpCursedItemEvent(player,current.get(curseType)));
            }
        }
    }
    //checks armour + hands for cursed items
    public void TrackEquipment(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        var oldStack = event.getFrom();
        var newStack = event.getTo();
        var slot = event.getSlot();
        //if player unequips cursed item post event
        if(ItemCurse.get(oldStack)!=null) {
            System.out.println("Unequipped " + oldStack+" from "+slot);
            MinecraftForge.EVENT_BUS.post(new PlayerUnequippedCursedItemEvent(player, oldStack,slot));
        }
        //if player equips cursed item post event
        if(!newStack.isEmpty() && ItemCurse.get(newStack)!=null) {
            System.out.println("Equipped " + newStack+" from "+slot);
            MinecraftForge.EVENT_BUS.post(new PlayerEquippedCursedItemEvent(player, newStack,slot));
        }
    }
}
