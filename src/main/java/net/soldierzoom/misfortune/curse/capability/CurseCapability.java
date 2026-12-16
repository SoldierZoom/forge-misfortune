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

import java.util.Set;

public class CurseCapability {
    public static final Capability<CurseComponent<PlayerCurseType>> PLAYER_CURSE = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<CurseComponent<ItemCurseType>> ITEM_CURSE = CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation PLAYER_KEY = ResourceLocation.fromNamespaceAndPath(Misfortune.MOD_ID, "player_curse");
    public static final ResourceLocation ITEM_KEY = ResourceLocation.fromNamespaceAndPath(Misfortune.MOD_ID, "item_curse");

    //Provider that gets attached to the Player/item
    public static class Provider<E extends Enum<E> & CurseType> implements ICapabilitySerializable<CompoundTag> {
        private final Class<E> curseClass;//If it's an item or player curse
        private final Capability<?> CURSE;
        private final CurseComponent<E> component;//what holds the curses
        private final LazyOptional<CurseComponent<E>> opt;

        public Provider(Class<E> curseClass,int limit, E type) {
            this.curseClass = curseClass;
            CURSE = ((Class<?>)curseClass == PlayerCurseType.class) ? PLAYER_CURSE : ITEM_CURSE;
            component = new CurseComponent<>(limit, type);
            opt = LazyOptional.of(() -> component);
        }

        public Provider(Class<E> curseClass, int limit) {
            this(curseClass,limit,null);
        }

        public Provider(Class<E> curseClass) {
            this(curseClass,-1);
        }


        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return cap == CURSE ? opt.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            ListTag list = new ListTag();//updated with list of object's (player or item) curses

            Set<E> curses = component.getAll();
            for (E curse : curses) {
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
                component.add(CurseType.fromId(list.getString(i), curseClass));
            }

        }
    }
}