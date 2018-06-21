package net.minecraft.client.sound;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MusicManager implements Tickable {
    private final Random random = new Random();
    private final Minecraft minecraft;
    private SoundInstance currentMusic;
    private int timeUntilNextSong = 100;
    private boolean loaded;

    public MusicManager(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void tick() {
        MusicManager.Music music = this.minecraft.getMusicEnvironment();
        if (this.currentMusic != null) {
            if (!music.getEvent().getLocation().equals(this.currentMusic.getLocation())) {
                this.minecraft.getSoundManager().stop(this.currentMusic);
                this.timeUntilNextSong = MathHelper.nextInt(this.random, 0, music.getMinWaitTime() / 2);
                this.loaded = false;
            }

            if (!this.loaded && !this.minecraft.getSoundManager().isPlaying(this.currentMusic)) {
                this.currentMusic = null;
                this.timeUntilNextSong = Math.min(MathHelper.nextInt(this.random, music.getMinWaitTime(), music.getMaxWaitTime()), this.timeUntilNextSong);
            } else if (this.minecraft.getSoundManager().isPlaying(this.currentMusic)) {
                this.loaded = false;
            }
        }

        this.timeUntilNextSong = Math.min(this.timeUntilNextSong, music.getMaxWaitTime());
        if (this.currentMusic == null && this.timeUntilNextSong-- <= 0) {
            this.startPlaying(music);
        }
    }

    public void startPlaying(MusicManager.Music music) {
        this.currentMusic = SimpleSoundInstance.of(music.getEvent());
        this.minecraft.getSoundManager().play(this.currentMusic);
        this.timeUntilNextSong = Integer.MAX_VALUE;
        this.loaded = true;
    }

    public void stopPlaying() {
        if (this.currentMusic != null) {
            this.minecraft.getSoundManager().stop(this.currentMusic);
            this.currentMusic = null;
            this.timeUntilNextSong = 0;
            this.loaded = false;
        }
    }

    public boolean isPlaying(MusicManager.Music music) {
        return this.currentMusic == null ? false : music.getEvent().getLocation().equals(this.currentMusic.getLocation());
    }

    @Environment(EnvType.CLIENT)
    public enum Music {
        MENU(SoundEvents.MUSIC_MENU, 20, 600),
        GAME(SoundEvents.MUSIC_GAME, 12000, 24000),
        CREATIVE(SoundEvents.MUSIC_CREATIVE, 1200, 3600),
        CREDITS(SoundEvents.MUSIC_CREDITS, 0, 0),
        NETHER(SoundEvents.MUSIC_NETHER, 1200, 3600),
        END_BOSS(SoundEvents.MUSIC_DRAGON, 0, 0),
        END(SoundEvents.MUSIC_END, 6000, 24000),
        UNDER_WATER(SoundEvents.MUSIC_UNDER_WATER, 12000, 24000);

        private final SoundEvent event;
        private final int minWaitTime;
        private final int maxWaitTime;

        Music(SoundEvent soundEvent, int i, int j) {
            this.event = soundEvent;
            this.minWaitTime = i;
            this.maxWaitTime = j;
        }

        public SoundEvent getEvent() {
            return this.event;
        }

        public int getMinWaitTime() {
            return this.minWaitTime;
        }

        public int getMaxWaitTime() {
            return this.maxWaitTime;
        }
    }
}

