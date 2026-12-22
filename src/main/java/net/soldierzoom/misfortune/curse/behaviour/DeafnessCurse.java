package net.soldierzoom.misfortune.curse.behaviour;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.soldierzoom.misfortune.curse.capability.PlayerCurse;
import net.soldierzoom.misfortune.curse.main.CurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseComponent;
import net.soldierzoom.misfortune.curse.main.PlayerCurseType;

public class DeafnessCurse {
    //stops all sounds from playing unless background music
    public static void playSound(PlaySoundEvent event) {
        if (event.getSound() != null && event.getSound().getSource() != net.minecraft.sounds.SoundSource.MUSIC) {
            event.setSound(null);
        }
    }
}
