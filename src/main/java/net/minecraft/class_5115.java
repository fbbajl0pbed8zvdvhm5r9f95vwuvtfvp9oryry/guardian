package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;

@Environment(EnvType.CLIENT)
class class_5115 implements Callable {
    class_5115(ParticleManager var1, Particle var2) {
        this.field_23092 = var1;
        this.field_23091 = var2;
    }

    public String call() {
        return this.field_23091 != null ? this.field_23091.toString() : null;
    }
}

