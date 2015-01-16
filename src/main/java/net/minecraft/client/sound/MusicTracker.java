package net.minecraft.client.sound;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MusicTracker implements Tickable {
    private final Random random = new Random();
    private final MinecraftClient field_8172;
    private SoundInstance field_8173;
    private int timeUntilNextSong = 100;

    public MusicTracker(MinecraftClient var1) {
        this.field_8172 = var1;
    }

    @Override
    public void tick() {
        class_1905 var1 = this.field_8172.method_6631();
        if (this.field_8173 != null) {
            if (!var1.method_7086().equals(this.field_8173.getIdentifier())) {
                this.field_8172.getSoundManager().stop(this.field_8173);
                this.timeUntilNextSong = MathHelper.nextInt(this.random, 0, var1.method_7087() / 2);
            }

            if (!this.field_8172.getSoundManager().isPlaying(this.field_8173)) {
                this.field_8173 = null;
                this.timeUntilNextSong = Math.min(MathHelper.nextInt(this.random, var1.method_7087(), var1.method_7088()), this.timeUntilNextSong);
            }
        }

        if (this.field_8173 == null && this.timeUntilNextSong-- <= 0) {
            this.method_10433(var1);
        }
    }

    public void method_10433(class_1905 var1) {
        this.field_8173 = PositionedSoundInstance.method_7051(var1.method_7086());
        this.field_8172.getSoundManager().play(this.field_8173);
        this.timeUntilNextSong = Integer.MAX_VALUE;
    }

    public void stop() {
        if (this.field_8173 != null) {
            this.field_8172.getSoundManager().stop(this.field_8173);
            this.field_8173 = null;
            this.timeUntilNextSong = 0;
        }
    }
}

