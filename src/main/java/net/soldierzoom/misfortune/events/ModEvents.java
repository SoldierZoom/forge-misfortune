package net.soldierzoom.misfortune.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.main.CurseActivation;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;

import java.util.*;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    //holds cursed items in every players inv
    private static final Map<UUID, Map<ItemCurseType,ItemStack>> previousCurses = new HashMap<>();

    //Track item curse events
    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var stack = event.getItem().getItem();
        //if player picked up item with curse post event
        if(ItemCurse.get(stack)!=null) {
            MinecraftForge.EVENT_BUS.post(new PlayerPickedUpCursedItemEvent(player, stack));
        }
    }

    @SubscribeEvent
    public static void onEquipmentChanged(LivingEquipmentChangeEvent event) {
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

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0) return;//check every 10 ticks

        Map<ItemCurseType,ItemStack> current = new HashMap<>();

        //checks inv
        for (ItemStack stack : player.getInventory().items) {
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

    //Item curse Events
    @SubscribeEvent
    public static void onPlayerPickedUpCursedItem(PlayerPickedUpCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();

        if(ItemCurse.get(stack).get().getActivation().equals(CurseActivation.INVENTORY)) {
            ItemCurse.transfer(stack,player);
        }
    }
    @SubscribeEvent
    public static void onPlayerLostCursedItem(PlayerLostCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();

        if(ItemCurse.get(stack).get().getActivation().equals(CurseActivation.INVENTORY)) {
            ItemCurse.remove(stack,player);
        }
    }
    @SubscribeEvent
    public static void onPlayerEquippedCursedItem(PlayerEquippedCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();
        var slot = event.getSlot();
        var activation = ItemCurse.get(stack).get().getActivation();

        if(activation.equals(CurseActivation.HELD) &&!slot.isArmor()) {
            ItemCurse.transfer(stack,player);
        } else if(activation.equals(CurseActivation.WORN) && slot.isArmor()) {
            ItemCurse.transfer(stack,player);
        }
    }
    @SubscribeEvent
    public static void onPlayerUnequippedCursedItem(PlayerUnequippedCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();
        var slot = event.getSlot();
        var activation = ItemCurse.get(stack).get().getActivation();

        if(activation.equals(CurseActivation.HELD) &&!slot.isArmor()) {
            var type = ItemCurse.get(stack).get();
            Boolean stillHeld = false;

            //check if item went to other hand
            for (ItemStack hand : player.getHandSlots()) {
                if (hand.isEmpty()) continue;

                var handCurse = ItemCurse.get(hand);
                if (handCurse != null && handCurse.has(type)) {
                    stillHeld = true;
                    break;
                }
            }
            //if not in either hand removes curse
            if (!stillHeld) {
                ItemCurse.remove(stack, player);
            }
        } else if(activation.equals(CurseActivation.WORN) && slot.isArmor()) {
            ItemCurse.remove(stack,player);
        }
    }
}
