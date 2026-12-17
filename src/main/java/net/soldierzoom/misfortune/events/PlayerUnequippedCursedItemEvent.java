package net.soldierzoom.misfortune.events;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

public class PlayerUnequippedCursedItemEvent extends Event {
    private final Player player;
    private final ItemStack item;
    private final EquipmentSlot slot;

    public PlayerUnequippedCursedItemEvent(Player player, ItemStack item, EquipmentSlot slot) {
        this.player = player;
        this.item = item;
        this.slot = slot;

        //cancel event if switching between hands
        if(!slot.isArmor()) {
            for(ItemStack i: player.getHandSlots()) {
                if(i == item) {
                    this.setCanceled(true);
                }
            }
        }
    }

    public ItemStack getItem() {return this.item;}
    public Player getPlayer() {return this.player;}
    public EquipmentSlot getSlot() {return this.slot;}
}
