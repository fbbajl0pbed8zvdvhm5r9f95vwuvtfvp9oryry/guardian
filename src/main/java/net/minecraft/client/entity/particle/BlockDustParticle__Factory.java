package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockDustParticle__Factory implements ParticleFactory {
    @Override
    public Particle create(int var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        if (var15.length < 2) {
            return null;
        }

        Block var16 = Block.byId(var15[0]);
        return var16.getRenderType() == -1 ? null : new BlockDustParticle(var2, var3, var5, var7, var9, var11, var13, var16, var15[1]).updateColor(var15[1]);
    }
}

