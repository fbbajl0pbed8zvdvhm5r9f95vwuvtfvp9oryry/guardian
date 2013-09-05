package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;

@Environment(EnvType.CLIENT)
class ParticleManager__1668053 implements Callable {
    ParticleManager__1668053(ParticleManager var1, Particle var2) {
        this.particleManager = var1;
        this.particle = var2;
    }

    public String call() {
        return this.particle.toString();
    }
}

