package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.DamageParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_2353 implements ParticleFactory {
    @Override
    public Particle createParticle(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        DamageParticle var16 = new DamageParticle(var2, var3, var5, var7, var9, var11, var13);
        var16.setColor(var16.getRed() * 0.3F, var16.getGreen() * 0.8F, var16.getBlue());
        var16.method_5133();
        return var16;
    }
}

