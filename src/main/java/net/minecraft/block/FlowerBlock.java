package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public class FlowerBlock extends PlantBlock {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.3F, 0.0, 0.3F, 0.7F, 0.6F, 0.7F);

    public FlowerBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        Vec3d vec3d = blockState.getOffset(blockView, blockPos);
        return SHAPE.move(vec3d.x, vec3d.y, vec3d.z);
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XZ;
    }
}

