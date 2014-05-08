package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpellParticle__WitchFactory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        SpellParticle var16 = new SpellParticle(var2, var3, var5, var7, var9, var11, var13);
        var16.setMiscTexOffset(144);
        float var17 = var2.random.nextFloat() * 0.5F + 0.35F;
        var16.setColor(1.0F * var17, 0.0F * var17, 1.0F * var17);
        return var16;
    }
}

