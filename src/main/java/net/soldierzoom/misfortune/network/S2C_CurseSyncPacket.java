package net.soldierzoom.misfortune.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.CurseChangedEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class S2C_CurseSyncPacket {
    private final Set<PlayerCurseType> curses = new HashSet<>();

    public S2C_CurseSyncPacket(Set<PlayerCurseType> curses) {this.curses.addAll(curses);}

    public S2C_CurseSyncPacket(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        for (int i = 0; i < count; i++) {
            curses.add(buffer.readEnum(PlayerCurseType.class));
        }
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(curses.size());
        for (PlayerCurseType curse : curses) {
            buffer.writeEnum(curse);
        }
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        // Get the client-side player
        LocalPlayer player = Minecraft.getInstance().player;
        if(player!=null) {
            PlayerCurse.get(player).set(curses);
            MinecraftForge.EVENT_BUS.post(new CurseChangedEvent(player, curses));
        }

        supplier.get().setPacketHandled(true);
    }
}
