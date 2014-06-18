package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class AirBlock extends Block {
    protected AirBlock() {
        super(Material.AIR);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canRayTrace(BlockState var1, boolean var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.dimension.hasFog() && var4.nextInt(8) > var2.getY()) {
            var1.addParticle(
                ParticleType.SUSPENDED_DEPTH, var2.getX() + var4.nextFloat(), var2.getY() + var4.nextFloat(), var2.getZ() + var4.nextFloat(), 0.0, 0.0, 0.0
            );
        }
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
    }
}

