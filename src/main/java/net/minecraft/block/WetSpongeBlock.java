package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class WetSpongeBlock extends Block {
    protected WetSpongeBlock(Material material) {
        super(material);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        Direction direction = Direction.pick(random);
        if (direction != Direction.UP && !world.getBlockState(blockPos.offset(direction)).isFullBlock()) {
            double d = blockPos.getX();
            double e = blockPos.getY();
            double f = blockPos.getZ();
            if (direction == Direction.DOWN) {
                e -= 0.05;
                d += random.nextDouble();
                f += random.nextDouble();
            } else {
                e += random.nextDouble() * 0.8;
                if (direction.getAxis() == Direction.Axis.X) {
                    f += random.nextDouble();
                    if (direction == Direction.EAST) {
                        d += 1.1;
                    } else {
                        d += 0.05;
                    }
                } else {
                    d += random.nextDouble();
                    if (direction == Direction.SOUTH) {
                        f += 1.1;
                    } else {
                        f += 0.05;
                    }
                }
            }

            world.addParticle(ParticleTypes.DRIPPING_WATER, d, e, f, 0.0, 0.0, 0.0);
        }
    }
}

