package net.soldierzoom.misfortune.curse.behaviour.server;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.soldierzoom.misfortune.Misfortune;
import net.soldierzoom.misfortune.curse.main.ItemCurseComponent;
import net.soldierzoom.misfortune.curse.main.ItemCurseType;
import net.soldierzoom.misfortune.item.ModItems;
import net.soldierzoom.misfortune.network.ModNetwork;
import net.soldierzoom.misfortune.network.S2C_CorruptionSyncPacket;

public class OneRingCurse {
    public static final String KEY = Misfortune.MOD_ID + "_corruption";
    private static final String NEXT_WHISPER = Misfortune.MOD_ID + "_next_whisper";

    public static void tick(ServerPlayer player, ItemCurseComponent curse) {
        CompoundTag data = player.getPersistentData();
        boolean isHeld = curse.has(ItemCurseType.ONE_RING_HELD);
        boolean inInv = curse.has(ItemCurseType.ONE_RING_INV);

        //amount to adjust corruption by
        float change = isHeld ? 0.5f : inInv ? -0.1f : -0.25f;
        //keep in bounds
        float corruption = Mth.clamp(data.getFloat(KEY)+change, 0f, 100f);
        data.putFloat(KEY,corruption);//update

        //corruption effects
        if(corruption>=25) whisper(player,data,corruption);

        if(corruption>=50) {
            if(isHeld) player.causeFoodExhaustion(0.8f);
            //random reequipping ring
            else if(player.getRandom().nextFloat() < (corruption - 50) / 1000f) selectRing(player);
        }

        if(corruption>=90 && isHeld) {//wither effect
            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 20,2,false,false,false));
        }

        if(corruption>=99) {
            //atm only need to know if corruption 100 or not client side so fine for now but might change
            syncClient(player);
        }



        System.out.println("Corruption: "+corruption);
        //TBA whisper sound logic
    }
    public static void toss(ItemTossEvent event) {
        var player = (ServerPlayer) event.getPlayer();
        var stack = event.getEntity().getItem();

        if(corruption(player) < 75) return;

        //only cancel if it fits back, otherwise it would be deleted
        if (player.getInventory().add(stack)) {
            event.setCanceled(true);
            player.containerMenu.sendAllDataToRemote();
        }
    }


    //helper funcs
    public static float corruption(Player player) {
        return player.getPersistentData().getFloat(KEY);
    }
    public static void putCorruption(Player player,Float corruption) {
        player.getPersistentData().putFloat(KEY,corruption);
    }

    public static void syncClient(ServerPlayer sp) {
        ModNetwork.sendToClient(
                new S2C_CorruptionSyncPacket(OneRingCurse.corruption(sp)),
                sp
        );
    }

    private static void whisper(ServerPlayer player, CompoundTag data, float corruption) {
        long now = player.level().getGameTime();
        if (now < data.getLong(NEXT_WHISPER)) return;

        float volume = corruption >= 50 ? 1.0f : 0.4f;
        player.playNotifySound(SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, volume, 0.5f);

        int delay = corruption >= 50 ? 100 : 300;
        data.putLong(NEXT_WHISPER, now + delay + player.getRandom().nextInt(100));
    }

    private static void selectRing(ServerPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getItem(slot).is(ModItems.ONE_RING.get())) {
                player.getInventory().selected = slot;
                player.connection.send(new ClientboundSetCarriedItemPacket(slot));
                return;
            }
        }
    }
}
