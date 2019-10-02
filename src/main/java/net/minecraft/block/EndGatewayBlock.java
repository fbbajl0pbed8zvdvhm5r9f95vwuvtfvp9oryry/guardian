package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class EndGatewayBlock extends BlockWithEntity {
    protected EndGatewayBlock(Block.Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new EndGatewayBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof EndGatewayBlockEntity) {
            int i = ((EndGatewayBlockEntity)blockEntity).getDrawnSidesCount();

            for (int j = 0; j < i; j++) {
                double d = blockPos.getX() + random.nextFloat();
                double e = blockPos.getY() + random.nextFloat();
                double f = blockPos.getZ() + random.nextFloat();
                double g = (random.nextFloat() - 0.5) * 0.5;
                double h = (random.nextFloat() - 0.5) * 0.5;
                double k = (random.nextFloat() - 0.5) * 0.5;
                int l = random.nextInt(2) * 2 - 1;
                if (random.nextBoolean()) {
                    f = blockPos.getZ() + 0.5 + 0.25 * l;
                    k = random.nextFloat() * 2.0F * l;
                } else {
                    d = blockPos.getX() + 0.5 + 0.25 * l;
                    g = random.nextFloat() * 2.0F * l;
                }

                world.addParticle(ParticleTypes.PORTAL, d, e, f, g, h, k);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickStack(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canBucketPlace(BlockState blockState, Fluid fluid) {
        return false;
    }
}

