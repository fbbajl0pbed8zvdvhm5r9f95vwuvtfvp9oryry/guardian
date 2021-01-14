package net.minecraft.world.level.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public class EndGatewayBlock extends BaseEntityBlock {
    protected EndGatewayBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockGetter blockGetter) {
        return new TheEndGatewayBlockEntity();
    }

    /**
     * Called periodically clientside on blocks near the player to show effects (like furnace fire particles). Note that this method is unrelated to {@link randomTick} and {@link #needsRandomTick}, and will always be called regardless of whether the block can receive random update ticks
     */
    @Environment(EnvType.CLIENT)
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, Random rand) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TheEndGatewayBlockEntity) {
            int i = ((TheEndGatewayBlockEntity)blockEntity).getParticleAmount();

            for (int j = 0; j < i; j++) {
                double d = pos.getX() + rand.nextDouble();
                double e = pos.getY() + rand.nextDouble();
                double f = pos.getZ() + rand.nextDouble();
                double g = (rand.nextDouble() - 0.5) * 0.5;
                double h = (rand.nextDouble() - 0.5) * 0.5;
                double k = (rand.nextDouble() - 0.5) * 0.5;
                int l = rand.nextInt(2) * 2 - 1;
                if (rand.nextBoolean()) {
                    f = pos.getZ() + 0.5 + 0.25 * l;
                    k = rand.nextFloat() * 2.0F * l;
                } else {
                    d = pos.getX() + 0.5 + 0.25 * l;
                    g = rand.nextFloat() * 2.0F * l;
                }

                level.addParticle(ParticleTypes.PORTAL, d, e, f, g, h, k);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }
}

