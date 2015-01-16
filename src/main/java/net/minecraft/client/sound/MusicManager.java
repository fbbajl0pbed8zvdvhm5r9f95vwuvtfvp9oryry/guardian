package net.minecraft.client.sound;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MusicManager implements Tickable {
    private final Random random = new Random();
    private final Minecraft minecraft;
    private SoundInstance currentMusic;
    private int timeUntilNextSong = 100;

    public MusicManager(Minecraft var1) {
        this.minecraft = var1;
    }

    @Override
    public void tick() {
        MusicManager__Music var1 = this.minecraft.getMusicEnvironment();
        if (this.currentMusic != null) {
            if (!var1.getLocation().equals(this.currentMusic.getLocation())) {
                this.minecraft.getSoundManager().stop(this.currentMusic);
                this.timeUntilNextSong = MathHelper.nextInt(this.random, 0, var1.getMinWaitTime() / 2);
            }

            if (!this.minecraft.getSoundManager().isPlaying(this.currentMusic)) {
                this.currentMusic = null;
                this.timeUntilNextSong = Math.min(MathHelper.nextInt(this.random, var1.getMinWaitTime(), var1.getMaxWaitTime()), this.timeUntilNextSong);
            }
        }

        if (this.currentMusic == null && this.timeUntilNextSong-- <= 0) {
            this.startPlaying(var1);
        }
    }

    public void startPlaying(MusicManager__Music var1) {
        this.currentMusic = SimpleSoundInstance.of(var1.getLocation());
        this.minecraft.getSoundManager().play(this.currentMusic);
        this.timeUntilNextSong = Integer.MAX_VALUE;
    }

    public void stopPlaying() {
        if (this.currentMusic != null) {
            this.minecraft.getSoundManager().stop(this.currentMusic);
            this.currentMusic = null;
            this.timeUntilNextSong = 0;
        }
    }
}

