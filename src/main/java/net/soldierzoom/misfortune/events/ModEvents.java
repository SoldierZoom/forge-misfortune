package net.soldierzoom.misfortune.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.main.CurseActivation;
import net.soldierzoom.misfortune.events.custom.PlayerEquippedCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerLostCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerPickedUpCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerUnequippedCursedItemEvent;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    //tracks my custom curse related events
    private static final CurseEventTracker tracker = new CurseEventTracker();

    @SubscribeEvent
    public static void onEquipmentChanged(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) return;

        tracker.TrackEquipment(event);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0) return;//check every 10 ticks

        tracker.TrackInventory(player);
    }

    //Item curse Events
    @SubscribeEvent
    public static void onPlayerPickedUpCursedItem(PlayerPickedUpCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();
        var curse = ItemCurse.get(stack).get(CurseActivation.INVENTORY);

        if(curse!=null) {
            ItemCurse.transfer(curse,player);
        }
    }
    @SubscribeEvent
    public static void onPlayerLostCursedItem(PlayerLostCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();
        var curse = ItemCurse.get(stack).get(CurseActivation.INVENTORY);

        if(curse!=null) {
            ItemCurse.remove(curse,player);
        }
    }
    @SubscribeEvent
    public static void onPlayerEquippedCursedItem(PlayerEquippedCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();
        var slot = event.getSlot();
        var component = ItemCurse.get(stack);
        var held = component.get(CurseActivation.HELD);
        var worn = component.get(CurseActivation.WORN);

        if(held!=null &&!slot.isArmor()) {
            ItemCurse.transfer(held,player);
        } if(worn!=null && slot.isArmor()) {
            ItemCurse.transfer(worn,player);
        }
    }
    @SubscribeEvent
    public static void onPlayerUnequippedCursedItem(PlayerUnequippedCursedItemEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        var stack = event.getItem();
        var slot = event.getSlot();
        var component = ItemCurse.get(stack);
        var held = component.get(CurseActivation.HELD);
        var worn = component.get(CurseActivation.WORN);

        if(held!=null &&!slot.isArmor()) {
            Boolean stillHeld = false;

            //check if item went to other hand
            for (ItemStack hand : player.getHandSlots()) {
                if (hand.isEmpty()) continue;

                var handCurse = ItemCurse.get(hand);
                if (handCurse != null && handCurse.has(held)) {
                    stillHeld = true;
                    break;
                }
            }
            //if not in either hand removes curse
            if (!stillHeld) {
                ItemCurse.remove(held, player);
            }
        } if(worn!=null && slot.isArmor()) {
            ItemCurse.remove(worn,player);
        }
    }
}
