package net.soldierzoom.misfortune.events.custom;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.Event;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;

import java.util.Set;

public class CurseChangedEvent extends Event {
    private final Player player;
    private final Set<PlayerCurseType> curses;

    public CurseChangedEvent(Player player, Set<PlayerCurseType> curses) {
        this.player = player;
        this.curses = curses;
    }

    public Player getPlayer() {
        return player;
    }

    public Set<PlayerCurseType> getCurses() {
        return curses;
    }
}
