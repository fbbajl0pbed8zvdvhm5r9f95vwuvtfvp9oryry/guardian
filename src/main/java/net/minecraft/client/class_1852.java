package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;

@Environment(EnvType.CLIENT)
class class_1852 implements Callable {
    class_1852(ParticleManager var1, Particle var2) {
        this.field_7947 = var1;
        this.field_7946 = var2;
    }

    public String call() {
        return this.field_7946.toString();
    }
}

