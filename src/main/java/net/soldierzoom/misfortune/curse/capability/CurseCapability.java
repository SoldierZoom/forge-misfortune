package net.soldierzoom.misfortune.curse.capability;


import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.main.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

public class CurseCapability {
    public static final Capability<PlayerCurseComponent> PLAYER_CURSE = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<ItemCurseComponent> ITEM_CURSE = CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation PLAYER_KEY = ResourceLocation.fromNamespaceAndPath(Misfortune.MOD_ID, "player_curse");
    public static final ResourceLocation ITEM_KEY = ResourceLocation.fromNamespaceAndPath(Misfortune.MOD_ID, "item_curse");

    //Provider that gets attached to the Player/item
    public static class PlayerProvider implements ICapabilitySerializable<CompoundTag> {
        private final PlayerCurseComponent component;//what holds the curses
        private final LazyOptional<PlayerCurseComponent> opt;

            public PlayerProvider(int limit, Collection<PlayerCurseType> types) {
            component = new PlayerCurseComponent(limit, types);
            opt = LazyOptional.of(() -> component);
        }

        public PlayerProvider(int limit, PlayerCurseType type) {
            this(limit, Collections.singleton(type));
        }

        public PlayerProvider(int limit) {
            this(limit, Collections.emptySet());
        }

        public PlayerProvider() {
            this(-1);
        }


        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return cap == PLAYER_CURSE ? opt.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            ListTag list = new ListTag();//updated with list of object's item curses

            Set<PlayerCurseType> curses = component.getAll();
            for (PlayerCurseType curse : curses) {
                list.add(StringTag.valueOf(curse.id()));
            }
            tag.put("curses",list);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            component.clear();//wipes current list of object's curses
            //updates list of object's curses with nbt list
            ListTag list = nbt.getList("curses", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                component.add(CurseType.fromId(list.getString(i), PlayerCurseType.class));
            }

        }
    }

    public static class ItemProvider implements ICapabilitySerializable<CompoundTag> {
        private final ItemCurseComponent component;//what holds the curses
        private final LazyOptional<ItemCurseComponent> opt;

        public ItemProvider(int limit, Collection<ItemCurseType> types) {
            component = new ItemCurseComponent(limit, types);
            opt = LazyOptional.of(() -> component);
        }

        public ItemProvider(int limit, ItemCurseType type) {
            this(limit, Collections.singleton(type));
        }

        public ItemProvider(int limit) {
            this(limit, Collections.emptySet());
        }

        public ItemProvider() {
            this(-1);
        }


        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return cap == ITEM_CURSE ? opt.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            ListTag list = new ListTag();//updated with list of object's item curses

            Set<ItemCurseType> curses = component.getAll();
            for (ItemCurseType curse : curses) {
                list.add(StringTag.valueOf(curse.id()));
            }
            tag.put("curses",list);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            component.clear();//wipes current list of object's curses
            //updates list of object's curses with nbt list
            ListTag list = nbt.getList("curses", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                component.add(CurseType.fromId(list.getString(i), ItemCurseType.class));
            }

        }
    }
}