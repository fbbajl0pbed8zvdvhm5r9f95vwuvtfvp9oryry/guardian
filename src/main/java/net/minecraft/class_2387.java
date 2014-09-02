package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.particle.BlockParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_2387 implements ParticleFactory {
    @Override
    public Particle createParticle(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        BlockState var16 = Block.getStateFromRawId(var15[0]);
        return var16.getBlock().getBlockType() == -1 ? null : new BlockParticle(var2, var3, var5, var7, var9, var11, var13, var16).setBlockPosFromPosition();
    }
}

