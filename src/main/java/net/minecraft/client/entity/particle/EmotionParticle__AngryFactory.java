package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EmotionParticle__AngryFactory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        EmotionParticle var16 = new EmotionParticle(var2, var3, var5 + 0.5, var7, var9, var11, var13);
        var16.setTextureCoordinates(81);
        var16.setColor(1.0F, 1.0F, 1.0F);
        return var16;
    }
}

