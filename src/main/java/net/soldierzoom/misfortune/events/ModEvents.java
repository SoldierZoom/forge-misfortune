package net.soldierzoom.misfortune.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.CurseSetup;
import net.soldierzoom.misfortune.curse.behaviour.server.OneRingCurse;
import net.soldierzoom.misfortune.curse.capability.AttachCurseCapability;
import net.soldierzoom.misfortune.curse.capability.CurseCapability;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseActivation;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.custom.PlayerEquippedCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerLostCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerPickedUpCursedItemEvent;
import net.soldierzoom.misfortune.events.custom.PlayerUnequippedCursedItemEvent;
import net.soldierzoom.misfortune.item.ModItems;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CurseSyncPacket;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Misfortune.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    //tracks my custom curse related events
    private static final CurseEventTracker tracker = new CurseEventTracker();

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) return;

        AttachCurseCapability.player(event);
    }

    @SubscribeEvent
    public static void onAttachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        AttachCurseCapability.items(event);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CurseSetup.clone(event);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        CurseSetup.syncClient(sp);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        CurseSetup.login(sp);
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !player.isAlive()) return;
        var item = event.getEntity().getItem();

        if(item.is(ModItems.ONE_RING.get())) OneRingCurse.toss(event);
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        if (!(event.getNewTarget() instanceof ServerPlayer player)) return;

        var curse = ItemCurse.get(player);
        if (curse == null || !curse.has(ItemCurseType.ONE_RING_HELD)) return;

        //if corruption under 75 and mob not next to player cancel event
        if(OneRingCurse.corruption(player)<75 && mob.distanceTo(player)>1) event.setCanceled(true);
    }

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
        var itemCurse = ItemCurse.get(player);

        tracker.TrackInventory(player);

        if(itemCurse==null) return;

        OneRingCurse.tick(player,itemCurse);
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
