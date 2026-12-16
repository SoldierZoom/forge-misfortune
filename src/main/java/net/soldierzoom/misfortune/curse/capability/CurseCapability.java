package net.soldierzoom.misfortune.curse.capability;


import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.soldierzoom.misfortune.curse.main.*;

public class CurseCapability {
    public static final Capability<ICurse<PlayerCurseType>> PLAYER_CURSE = CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<ICurse<ItemCurseType>> ITEM_CURSE = CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation PLAYER_KEY = ResourceLocation.fromNamespaceAndPath("misfortune", "player_curse");
    public static final ResourceLocation ITEM_KEY = ResourceLocation.fromNamespaceAndPath("misfortune", "item_curse");

    // Provider that gets attached to the Player
    public static class Provider<E extends Enum<E> & CurseType> implements ICapabilitySerializable<CompoundTag> {
        private final Class<E> curseClass;
        private final Capability<? extends ICurse<? extends Enum<? extends Enum<?>>>> CURSE;
        private final CurseComponent<E> backend;
        private final LazyOptional<ICurse<E>> opt;

        public Provider(Class<E> curseClass, E type) {
            this.curseClass = curseClass;
            CURSE = ((Class<?>) curseClass == PlayerCurseType.class) ? PLAYER_CURSE : ITEM_CURSE;
            backend = new CurseComponent<>(curseClass, type);
            opt = LazyOptional.of(() -> backend);
        }

        public Provider(Class<E> curseClass) {
            this(curseClass,CurseType.fromId(curseClass));
        }


        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return cap == CURSE ? opt.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putString("curse", backend.get().id());
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            backend.set(CurseType.fromId(nbt.getString("curse"),curseClass));
        }
    }
}