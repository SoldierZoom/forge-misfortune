package net.soldierzoom.misfortune.events.custom;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

public class PlayerPickedUpCursedItemEvent extends Event {
    private final Player player;
    private final ItemStack item;

    public PlayerPickedUpCursedItemEvent(Player player, ItemStack item) {
        this.player = player;
        this.item = item;
    }

    public ItemStack getItem() {return this.item;}
    public Player getPlayer() {return this.player;}
}
