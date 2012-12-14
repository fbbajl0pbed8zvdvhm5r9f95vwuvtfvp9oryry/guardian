package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;

@Environment(EnvType.CLIENT)
class ParticleManager__5916995 implements Callable {
    ParticleManager__5916995(ParticleManager var1, Particle var2) {
        this.f_2072503 = var1;
        this.f_8061010 = var2;
    }

    public String call() {
        return this.f_8061010 != null ? this.f_8061010.toString() : null;
    }
}

