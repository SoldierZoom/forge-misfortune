package net.soldierzoom.misfortune.curse.main;

import java.util.Collection;

public class ItemCurseComponent extends CurseComponent<ItemCurseType> {
    public ItemCurseComponent(int limit, Collection<ItemCurseType> types) {
        super(limit, types);
    }

    public ItemCurseType get(CurseActivation method) {
        for(ItemCurseType c : getAll()) {
            if(c.getActivation().equals(method)) {
                return c;
            }
        }
        return null;
    }
}
