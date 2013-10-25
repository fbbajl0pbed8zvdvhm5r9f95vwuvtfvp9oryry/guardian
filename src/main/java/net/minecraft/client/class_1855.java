package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleManager;

@Environment(EnvType.CLIENT)
class class_1855 implements Callable {
    class_1855(ParticleManager var1, int var2) {
        this.field_7953 = var1;
        this.field_7952 = var2;
    }

    public String call() {
        if (this.field_7952 == 0) {
            return "MISC_TEXTURE";
        } else if (this.field_7952 == 1) {
            return "TERRAIN_TEXTURE";
        } else if (this.field_7952 == 2) {
            return "ITEM_TEXTURE";
        } else {
            return this.field_7952 == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + this.field_7952;
        }
    }
}

