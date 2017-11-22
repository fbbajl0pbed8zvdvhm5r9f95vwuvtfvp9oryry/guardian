package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FaceAttachedHorizontalFacingBlock extends HorizontalFacingBlock {
    public static final EnumProperty<FaceAttachedHorizontalFacingBlock.AttachmentFace> FACE = EnumProperty.of(
        "face", FaceAttachedHorizontalFacingBlock.AttachmentFace.class
    );

    protected FaceAttachedHorizontalFacingBlock(Material material, MapColor mapColor, boolean bl) {
        super(material, mapColor, bl);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        Direction direction = getFacing(blockState).getOpposite();
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = world.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        if (isExceptionForPlacement(block)) {
            return false;
        }

        boolean bl = blockState2.getFaceShape(world, blockPos2, direction.getOpposite()) == FaceShape.SOLID;
        return direction == Direction.UP ? block == Blocks.HOPPER || bl : !isExceptionForAttachment(block) && bl;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            BlockState blockState;
            if (direction.getAxis() == Direction.Axis.Y) {
                blockState = this.defaultState()
                    .set(
                        FACE,
                        direction == Direction.UP
                            ? FaceAttachedHorizontalFacingBlock.AttachmentFace.CEILING
                            : FaceAttachedHorizontalFacingBlock.AttachmentFace.FLOOR
                    )
                    .set(FACING, blockPlaceContext.getFacing());
            } else {
                blockState = this.defaultState().set(FACE, FaceAttachedHorizontalFacingBlock.AttachmentFace.WALL).set(FACING, direction.getOpposite());
            }

            if (blockState.getOutlineShape(blockPlaceContext.getWorld(), blockPlaceContext.getPos())) {
                return blockState;
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return getFacing(blockState).getOpposite() == direction && !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    protected static Direction getFacing(BlockState blockState) {
        switch ((FaceAttachedHorizontalFacingBlock.AttachmentFace)blockState.get(FACE)) {
            case CEILING:
                return Direction.DOWN;
            case FLOOR:
                return Direction.UP;
            default:
                return blockState.get(FACING);
        }
    }

    public enum AttachmentFace implements StringSerializable {
        FLOOR("floor"),
        WALL("wall"),
        CEILING("ceiling");

        private final String key;

        AttachmentFace(String string) {
            this.key = string;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

