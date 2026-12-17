package net.soldierzoom.misfortune.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseActivation;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;

import java.util.*;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    //holds cursed items in every players inv
    private final Map<UUID, Map<ItemCurseType,ItemStack>> previousCurses = new HashMap<>();

    //Track item curse events
    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var stack = event.getItem().getItem();
        //if player picked up item with curse post event
        if(ItemCurse.get(stack)!=null) {
            MinecraftForge.EVENT_BUS.post(new PlayerPickedUpCursedItemEvent(player, stack));
        }
    }

    @SubscribeEvent
    public void onEquipmentChanged(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        var oldStack = event.getFrom();
        var newStack = event.getTo();

        //if player unequips cursed item post event
        if(ItemCurse.get(oldStack)!=null) {
            MinecraftForge.EVENT_BUS.post(new PlayerUnequippedCursedItemEvent(player, oldStack));
        }
        //if player equips cursed item post event
        if(ItemCurse.get(newStack)!=null) {
            MinecraftForge.EVENT_BUS.post(new PlayerEquippedCursedItemEvent(player, newStack));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0) return;//check every 10 ticks

        Map<ItemCurseType,ItemStack> current = new HashMap<>();

        //checks inv
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEmpty()) continue;
            //extracts curse
            ItemCurseType curse = ItemCurse.get(stack).get();
            //only add curse for one item
            if (curse != null && !current.containsKey(curse)) current.put(curse, stack);
        }
        //get prior curses
        Map<ItemCurseType,ItemStack> previous = previousCurses.get(player.getUUID());
        if (previous == null) return;
        //compare current and prior
        for (ItemCurseType curseType : previous.keySet()) {
            if(!current.containsKey(curseType)) {
                MinecraftForge.EVENT_BUS.post(new PlayerLostCursedItemEvent(player,previous.get(curseType)));
            }
        }
        //update prior curses
        previousCurses.replace(player.getUUID(), current);
    }

    //Item curse Events
    @SubscribeEvent
    public void onPlayerPickedUpCursedItem(PlayerPickedUpCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();

        if(ItemCurse.get(stack).get().getActivation().equals(CurseActivation.INVENTORY)) {
            ItemCurse.transfer(stack,player);
        }
    }
    @SubscribeEvent
    public void onPlayerLostCursedItem(PlayerLostCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();

        if(ItemCurse.get(stack).get().getActivation().equals(CurseActivation.INVENTORY)) {
            ItemCurse.remove(stack,player);
        }
    }
    @SubscribeEvent
    public void onPlayerEquippedCursedItem(PlayerEquippedCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();

        if(ItemCurse.get(stack).get().getActivation().equals(CurseActivation.HELD)) {
            ItemCurse.transfer(stack,player);
        }
    }
    @SubscribeEvent
    public void onPlayerUnequippedCursedItem(PlayerUnequippedCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();

        if(ItemCurse.get(stack).get().getActivation().equals(CurseActivation.HELD)) {
            ItemCurse.remove(stack,player);
        }
    }
}
