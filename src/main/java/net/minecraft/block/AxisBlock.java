package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class AxisBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = EnumProperty.of("axis", Direction.Axis.class);

    protected AxisBlock(Material material) {
        super(material, material.getColor());
    }

    protected AxisBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                switch ((Direction.Axis)blockState.get(AXIS)) {
                    case X:
                        return blockState.set(AXIS, Direction.Axis.Z);
                    case Z:
                        return blockState.set(AXIS, Direction.Axis.X);
                    default:
                        return blockState;
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction.Axis axis = Direction.Axis.Y;
        int j = i & 12;
        if (j == 4) {
            axis = Direction.Axis.X;
        } else if (j == 8) {
            axis = Direction.Axis.Z;
        }

        return this.defaultState().set(AXIS, axis);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        Direction.Axis axis = blockState.get(AXIS);
        if (axis == Direction.Axis.X) {
            i |= 4;
        } else if (axis == Direction.Axis.Z) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AXIS);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(Item.byBlock(this));
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return super.getPlacementState(world, blockPos, direction, f, g, h, i, livingEntity).set(AXIS, direction.getAxis());
    }
}

