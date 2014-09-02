package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1340;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_2360 implements ParticleFactory {
    @Override
    public Particle createParticle(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        class_1340 var16 = new class_1340(var2, var3, var5, var7, var9, var11, var13, MinecraftClient.getInstance().particleManager);
        var16.setColorAlpha(0.99F);
        return var16;
    }
}

