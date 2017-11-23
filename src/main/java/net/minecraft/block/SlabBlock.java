package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class SlabBlock extends Block {
    public static final EnumProperty<SlabBlock.Half> HALF = EnumProperty.of("type", SlabBlock.Half.class);
    protected static final VoxelShape BOTTOM_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected static final VoxelShape TOP_SHAPE = VoxelShapes.block(0.0, 0.5, 0.0, 1.0, 1.0, 1.0);

    public SlabBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(this.defaultState().set(HALF, SlabBlock.Half.BOTTOM));
        this.setOpacity(255);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF);
    }

    @Override
    public boolean isOpaque(BlockState blockState) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758;
    }

    @Override
    public boolean usesNeighborLight(BlockState blockState) {
        return blockState.get(HALF) != SlabBlock.Half.f_2858758;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        SlabBlock.Half half = blockState.get(HALF);
        switch (half) {
            case f_2858758:
                return VoxelShapes.block();
            case TOP:
                return TOP_SHAPE;
            default:
                return BOTTOM_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758 || blockState.get(HALF) == SlabBlock.Half.TOP;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        SlabBlock.Half half = blockState.get(HALF);
        if (half == SlabBlock.Half.f_2858758) {
            return FaceShape.SOLID;
        } else if (direction == Direction.UP && half == SlabBlock.Half.TOP) {
            return FaceShape.SOLID;
        } else {
            return direction == Direction.DOWN && half == SlabBlock.Half.BOTTOM ? FaceShape.SOLID : FaceShape.UNDEFINED;
        }
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        if (blockState.getBlock() == this) {
            return blockState.set(HALF, SlabBlock.Half.f_2858758);
        }

        BlockState blockState2 = this.defaultState().set(HALF, SlabBlock.Half.BOTTOM);
        Direction direction = blockPlaceContext.getFace();
        return direction != Direction.DOWN && (direction == Direction.UP || !(blockPlaceContext.getFaceY() > 0.5))
            ? blockState2
            : blockState2.set(HALF, SlabBlock.Half.TOP);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758 ? 2 : 1;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return blockState.get(HALF) == SlabBlock.Half.f_2858758;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        ItemStack itemStack = blockPlaceContext.getItem();
        SlabBlock.Half half = blockState.get(HALF);
        if (half == SlabBlock.Half.f_2858758 || itemStack.getItem() != Item.byBlock(this)) {
            return false;
        } else if (blockPlaceContext.canReplace()) {
            boolean bl = blockPlaceContext.getFaceY() > 0.5;
            Direction direction = blockPlaceContext.getFace();
            return half == SlabBlock.Half.BOTTOM
                ? direction == Direction.UP || bl && direction.getAxis().isHorizontal()
                : direction == Direction.DOWN || !bl && direction.getAxis().isHorizontal();
        } else {
            return true;
        }
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom"),
        f_2858758("double");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

