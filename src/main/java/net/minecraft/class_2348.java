package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.BarrierParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.item.Item;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_2348 implements ParticleFactory {
    @Override
    public Particle createParticle(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        return new BarrierParticle(var2, var3, var5, var7, Item.fromBlock(Blocks.BARRIER));
    }
}

