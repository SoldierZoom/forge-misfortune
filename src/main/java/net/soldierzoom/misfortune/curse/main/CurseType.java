package net.soldierzoom.misfortune.curse.main;

import net.minecraft.resources.ResourceLocation;

public interface CurseType {

    default String id() {
        return this.toString().toLowerCase();
    }


    static <E extends Enum<E> & CurseType> E fromId(String id, Class<E> enumClass) {
        //searches specified enum for curse with matching id
        for(E type: enumClass.getEnumConstants()) {
            if(type.id().equals(id)) return type;
        }
        //if id invalid returns fallback enum NONE
        for (E type : enumClass.getEnumConstants()) {
            if (type.id().equals("none")) return type;
        }
        //throws error if NONE doesn't exist in enum class
        throw new IllegalArgumentException("Unknown curse id '" + id + "' for " + enumClass.getSimpleName());
    }

    static <E extends Enum<E> & CurseType> E fromId(Class<E> enumClass) {
        return fromId("none",enumClass);
    }

    default ResourceLocation rl(String modid) {
        return ResourceLocation.fromNamespaceAndPath(modid, id());
    }
}
