package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpellParticle__MobAmbientFactory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        SpellParticle var16 = new SpellParticle(var2, var3, var5, var7, var9, var11, var13);
        var16.setAlpha(0.15F);
        var16.setColor((float)var9, (float)var11, (float)var13);
        return var16;
    }
}

