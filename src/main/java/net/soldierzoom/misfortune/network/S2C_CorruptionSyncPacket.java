package net.soldierzoom.misfortune.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;
import net.soldierzoom.misfortune.curse.CurseSetup;
import net.soldierzoom.misfortune.curse.behaviour.server.OneRingCurse;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.custom.CurseChangedEvent;

import java.util.function.Supplier;

public class S2C_CorruptionSyncPacket {
    private final float corruption;

    public S2C_CorruptionSyncPacket(float corruption) {
        this.corruption=corruption;
    }

    public S2C_CorruptionSyncPacket(FriendlyByteBuf buffer) {
        this(buffer.readFloat());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(corruption);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        //Get the client-side player
        LocalPlayer player = Minecraft.getInstance().player;
        if(player!=null) {
            OneRingCurse.putCorruption(player,corruption);
        }

        supplier.get().setPacketHandled(true);
    }
}
