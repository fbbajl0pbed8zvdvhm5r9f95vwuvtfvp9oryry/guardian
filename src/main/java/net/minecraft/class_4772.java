package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;

@Environment(EnvType.CLIENT)
class class_4772 implements Callable {
    class_4772(ParticleManager var1, Particle var2) {
        this.field_7951 = var1;
        this.field_7950 = var2;
    }

    public String call() {
        return this.field_7950.toString();
    }
}

