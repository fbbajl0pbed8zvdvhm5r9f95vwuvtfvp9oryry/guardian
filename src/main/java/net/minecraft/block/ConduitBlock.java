package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ConduitBlock extends BlockWithBlockEntity {
    public ConduitBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new ConduitBlockEntity();
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        BlockState blockState3 = super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        if (!blockState3.isAir()) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.EMPTY, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return blockState3;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BeaconBlockEntity) {
                ((BeaconBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

