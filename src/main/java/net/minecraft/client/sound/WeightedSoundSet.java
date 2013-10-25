package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WeightedSoundSet implements SoundContainer {
    private final List sounds = Lists.newArrayList();
    private final Random random = new Random();
    private final Identifier id;
    private final SoundCategory soundCategory;
    private double volumeAdjustment;
    private double pitchAdjustment;

    public WeightedSoundSet(Identifier var1, double var2, double var4, SoundCategory var6) {
        this.id = var1;
        this.pitchAdjustment = var4;
        this.volumeAdjustment = var2;
        this.soundCategory = var6;
    }

    @Override
    public int getWeight() {
        int var1 = 0;

        for (SoundContainer var3 : this.sounds) {
            var1 += var3.getWeight();
        }

        return var1;
    }

    public Sound getSound() {
        int var1 = this.getWeight();
        if (!this.sounds.isEmpty() && var1 != 0) {
            int var2 = this.random.nextInt(var1);

            for (SoundContainer var4 : this.sounds) {
                var2 -= var4.getWeight();
                if (var2 < 0) {
                    Sound var5 = (Sound)var4.getSound();
                    var5.setVolume(var5.getVolume() * this.volumeAdjustment);
                    var5.setPitch(var5.getPitch() * this.pitchAdjustment);
                    return var5;
                }
            }

            return SoundManager.MISSING_SOUND;
        } else {
            return SoundManager.MISSING_SOUND;
        }
    }

    public void add(SoundContainer var1) {
        this.sounds.add(var1);
    }

    public Identifier getIdentifier() {
        return this.id;
    }

    public SoundCategory getSoundCategory() {
        return this.soundCategory;
    }
}

