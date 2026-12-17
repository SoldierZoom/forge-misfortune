package net.soldierzoom.misfortune.events;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

public class PlayerUnequippedCursedItemEvent extends Event {
    private final Player player;
    private final ItemStack item;

    public PlayerUnequippedCursedItemEvent(Player player, ItemStack item) {
        this.player = player;
        this.item = item;
    }

    public ItemStack getItem() {return this.item;}
    public Player getPlayer() {return this.player;}
}
