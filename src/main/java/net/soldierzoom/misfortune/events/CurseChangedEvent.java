package net.soldierzoom.misfortune.events;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.Event;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;

public class CurseChangedEvent extends Event {
    private final Player player;
    private final PlayerCurseType curse;

    public CurseChangedEvent(Player player, PlayerCurseType curse) {
        this.player = player;
        this.curse = curse;
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerCurseType getCurse() {
        return curse;
    }
}
