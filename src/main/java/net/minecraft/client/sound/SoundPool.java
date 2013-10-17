package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.system.SoundManager;

@Environment(EnvType.CLIENT)
public class SoundPool implements SoundContainer {
    private final List containers = Lists.newArrayList();
    private final Random random = new Random();
    private final Identifier location;
    private final SoundCategory category;
    private double volumeMultiplier;
    private double pitchMultiplier;

    public SoundPool(Identifier var1, double var2, double var4, SoundCategory var6) {
        this.location = var1;
        this.pitchMultiplier = var4;
        this.volumeMultiplier = var2;
        this.category = var6;
    }

    @Override
    public int getWeight() {
        int var1 = 0;

        for (SoundContainer var3 : this.containers) {
            var1 += var3.getWeight();
        }

        return var1;
    }

    public Sound get() {
        if (this.containers.isEmpty()) {
            return SoundManager.MISSING_SOUND;
        }

        int var1 = this.random.nextInt(this.getWeight());

        for (SoundContainer var3 : this.containers) {
            var1 -= var3.getWeight();
            if (var1 < 0) {
                Sound var4 = (Sound)var3.get();
                var4.setVolume(var4.getVolume() * this.volumeMultiplier);
                var4.setPitch(var4.getPitch() * this.pitchMultiplier);
                return var4;
            }
        }

        return SoundManager.MISSING_SOUND;
    }

    public void add(SoundContainer var1) {
        this.containers.add(var1);
    }

    public Identifier getLocation() {
        return this.location;
    }

    public SoundCategory getCategory() {
        return this.category;
    }
}

