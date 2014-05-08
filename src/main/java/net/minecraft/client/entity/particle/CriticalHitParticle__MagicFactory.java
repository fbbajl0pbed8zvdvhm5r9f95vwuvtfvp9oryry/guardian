package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CriticalHitParticle__MagicFactory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        CriticalHitParticle var16 = new CriticalHitParticle(var2, var3, var5, var7, var9, var11, var13);
        var16.setColor(var16.getRed() * 0.3F, var16.getGreen() * 0.8F, var16.getBlue());
        var16.incrementSpriteRow();
        return var16;
    }
}

