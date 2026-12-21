package net.soldierzoom.misfortune.curse.main;

import java.util.Collection;

public class PlayerCurseComponent extends CurseComponent<PlayerCurseType> {
    public PlayerCurseComponent(int limit, Collection<PlayerCurseType> types) {
        super(limit, types);
    }
}
