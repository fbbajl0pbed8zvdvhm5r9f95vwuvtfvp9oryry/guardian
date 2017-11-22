package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MyceliumBlock extends SpreadingSnowyDirtBlock {
    public MyceliumBlock() {
        super(Material.GRASS, MapColor.PURPLE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        super.randomDisplayTick(blockState, world, blockPos, random);
        if (random.nextInt(10) == 0) {
            world.addParticle(
                ParticleTypes.MYCELIUM, blockPos.getX() + random.nextFloat(), blockPos.getY() + 1.1F, blockPos.getZ() + random.nextFloat(), 0.0, 0.0, 0.0
            );
        }
    }
}

