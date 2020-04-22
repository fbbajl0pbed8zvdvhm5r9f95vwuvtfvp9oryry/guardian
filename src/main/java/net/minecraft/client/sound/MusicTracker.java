package net.minecraft.client.sound;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5195;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MusicTracker {
    private final Random random = new Random();
    private final MinecraftClient client;
    @Nullable
    private SoundInstance current;
    private int timeUntilNextSong = 100;

    public MusicTracker(MinecraftClient client) {
        this.client = client;
    }

    public void tick() {
        class_5195 lvt1 = this.client.getMusicType();
        if (this.current != null) {
            if (!lvt1.method_27279().getId().equals(this.current.getId()) && lvt1.method_27282()) {
                this.client.getSoundManager().stop(this.current);
                this.timeUntilNextSong = MathHelper.nextInt(this.random, 0, lvt1.method_27280() / 2);
            }

            if (!this.client.getSoundManager().isPlaying(this.current)) {
                this.current = null;
                this.timeUntilNextSong = Math.min(this.timeUntilNextSong, MathHelper.nextInt(this.random, lvt1.method_27280(), lvt1.method_27281()));
            }
        }

        this.timeUntilNextSong = Math.min(this.timeUntilNextSong, lvt1.method_27281());
        if (this.current == null && this.timeUntilNextSong-- <= 0) {
            this.play(lvt1);
        }
    }

    public void play(class_5195 type) {
        this.current = PositionedSoundInstance.music(type.method_27279());
        if (this.current.getSound() != SoundManager.MISSING_SOUND) {
            this.client.getSoundManager().play(this.current);
        }

        this.timeUntilNextSong = Integer.MAX_VALUE;
    }

    public void stop() {
        if (this.current != null) {
            this.client.getSoundManager().stop(this.current);
            this.current = null;
            this.timeUntilNextSong = 100;
        }
    }

    public boolean isPlayingType(class_5195 type) {
        return this.current == null ? false : type.method_27279().getId().equals(this.current.getId());
    }
}

