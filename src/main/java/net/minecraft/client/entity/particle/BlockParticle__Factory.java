package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockParticle__Factory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        return new BlockParticle(var2, var3, var5, var7, var9, var11, var13, Block.deserialize(var15[0])).updateColor();
    }
}

