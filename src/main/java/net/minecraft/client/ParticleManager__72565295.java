package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ParticleManager__72565295 implements Callable {
    ParticleManager__72565295(ParticleManager var1, int var2) {
        this.particleManager = var1;
        this.id = var2;
    }

    public String call() {
        if (this.id == 0) {
            return "MISC_TEXTURE";
        } else if (this.id == 1) {
            return "TERRAIN_TEXTURE";
        } else if (this.id == 2) {
            return "ITEM_TEXTURE";
        } else {
            return this.id == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + this.id;
        }
    }
}

