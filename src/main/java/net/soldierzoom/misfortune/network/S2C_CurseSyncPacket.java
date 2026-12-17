package net.soldierzoom.misfortune.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;
import net.soldierzoom.misfortune.curse.capability.ItemCurse;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;
import net.soldierzoom.misfortune.events.CurseChangedEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class S2C_CurseSyncPacket {
    private final Set<PlayerCurseType> playerCurses = new HashSet<>();
    private final Set<ItemCurseType> activeItemCurses = new HashSet<>();

    public S2C_CurseSyncPacket(Set<PlayerCurseType> playerCurses, Set<ItemCurseType> activeItemCurses) {
        if(activeItemCurses!=null) this.playerCurses.addAll(playerCurses);
        if(activeItemCurses!=null) this.activeItemCurses.addAll(activeItemCurses);
    }
    public S2C_CurseSyncPacket(Set<PlayerCurseType> playerCurses) {
        this(playerCurses,null);
    }


    public S2C_CurseSyncPacket(FriendlyByteBuf buffer) {
        int playerCurseCount = buffer.readVarInt();
        for (int i = 0; i < playerCurseCount; i++) {
            playerCurses.add(buffer.readEnum(PlayerCurseType.class));
        }

        int itemCurseCount = buffer.readVarInt();
        for (int i = 0; i < itemCurseCount; i++) {
            activeItemCurses.add(buffer.readEnum(ItemCurseType.class));
        }
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(playerCurses.size());
        for (PlayerCurseType curse : playerCurses) {
            buffer.writeEnum(curse);
        }

        buffer.writeVarInt(activeItemCurses.size());
        for (ItemCurseType curse : activeItemCurses) {
            buffer.writeEnum(curse);
        }
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        //Get the client-side player
        LocalPlayer player = Minecraft.getInstance().player;
        if(player!=null) {
            PlayerCurse.get(player).set(playerCurses);
            ItemCurse.get(player).set(activeItemCurses);
            MinecraftForge.EVENT_BUS.post(new CurseChangedEvent(player, playerCurses));
        }

        supplier.get().setPacketHandled(true);
    }
}
