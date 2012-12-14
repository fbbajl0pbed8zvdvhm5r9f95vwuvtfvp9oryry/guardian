package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.particle.Particle;

@Environment(EnvType.CLIENT)
class ParticleManager__21532809 implements Callable {
    ParticleManager__21532809(ParticleManager var1, Particle var2) {
        this.f_52255521 = var1;
        this.f_70070084 = var2;
    }

    public String call() {
        return this.f_70070084 != null ? this.f_70070084.toString() : null;
    }
}

