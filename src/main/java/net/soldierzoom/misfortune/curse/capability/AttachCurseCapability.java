package net.soldierzoom.misfortune.curse.capability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.item.ModItems;

public class AttachCurseCapability {
    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> e) {
        if (e.getObject() instanceof Player) {
            e.addCapability(CurseCapability.PLAYER_KEY, new CurseCapability.Provider<>(PlayerCurseType.class));
        }
    }

    @SubscribeEvent
    public void onAttachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();

        if (stack.is(ModItems.ONE_RING.get())) {
            event.addCapability(
                    CurseCapability.ITEM_KEY,
                    new CurseCapability.Provider<>(ItemCurseType.class,ItemCurseType.ONE_RING)
            );
        }
    }
}

