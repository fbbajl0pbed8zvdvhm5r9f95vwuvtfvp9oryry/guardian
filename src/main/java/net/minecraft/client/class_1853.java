package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleManager;

@Environment(EnvType.CLIENT)
class class_1853 implements Callable {
    class_1853(ParticleManager var1, int var2) {
        this.field_7949 = var1;
        this.field_7948 = var2;
    }

    public String call() {
        if (this.field_7948 == 0) {
            return "MISC_TEXTURE";
        } else if (this.field_7948 == 1) {
            return "TERRAIN_TEXTURE";
        } else if (this.field_7948 == 2) {
            return "ITEM_TEXTURE";
        } else {
            return this.field_7948 == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + this.field_7948;
        }
    }
}

