package net.soldierzoom.misfortune.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.block.ModBlocks;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Misfortune.MOD_ID);

    public static final RegistryObject<Item> HAUNTED_CRESCENT =
            ITEMS.register("haunted_crescent",() -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ONE_RING =
            registerColoured("one_ring", new Item.Properties().stacksTo(1), ChatFormatting.GOLD);





    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    private static RegistryObject<Item> registerColoured(String name, Item.Properties properties, ChatFormatting colour) {
        return ITEMS.register(name, () -> new Item(properties) {
            @Override
            public Component getName(ItemStack stack) {
                return super.getName(stack).copy().withStyle(colour);
            }
        });
    }
}
