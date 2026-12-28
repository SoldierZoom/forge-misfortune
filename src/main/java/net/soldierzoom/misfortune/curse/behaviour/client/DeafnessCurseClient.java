package net.soldierzoom.misfortune.curse.behaviour.client;

import net.minecraftforge.client.event.sound.PlaySoundEvent;

public class DeafnessCurseClient {
    //stops all sounds from playing unless background music
    public static void playSound(PlaySoundEvent event) {
        if (event.getSound() != null && event.getSound().getSource() != net.minecraft.sounds.SoundSource.MUSIC) {
            event.setSound(null);
        }
    }
}
