package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.VillageParticle;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_2385 implements ParticleFactory {
    @Override
    public Particle createParticle(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        VillageParticle var16 = new VillageParticle(var2, var3, var5, var7, var9, var11, var13);
        var16.setMiscTexture(82);
        var16.setColor(1.0F, 1.0F, 1.0F);
        return var16;
    }
}

