package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LiquidDripParticle__WaterFactory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        return new LiquidDripParticle(var2, var3, var5, var7, Material.WATER);
    }
}

