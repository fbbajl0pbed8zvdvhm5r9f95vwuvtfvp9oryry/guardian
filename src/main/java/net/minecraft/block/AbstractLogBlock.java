package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class AbstractLogBlock extends AxisBlock {
    public static final EnumProperty<AbstractLogBlock.LogAxis> LOG_AXIS = EnumProperty.of("axis", AbstractLogBlock.LogAxis.class);

    public AbstractLogBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(WOOD_SOUNDS);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        int i = 4;
        int j = i + 1;
        if (world.isAreaLoaded(blockPos.add(-j, -j, -j), blockPos.add(j, j, j))) {
            for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-i, -i, -i), blockPos.add(i, i, i))) {
                BlockState blockState2 = world.getBlockState(blockPos2);
                if (blockState2.getBlock().getMaterial() == Material.LEAVES && !blockState2.get(AbstractLeavesBlock.CHECK_DECAY)) {
                    world.setBlockState(blockPos2, blockState2.set(AbstractLeavesBlock.CHECK_DECAY, true), 4);
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.getStateFromMetadata(i).set(LOG_AXIS, AbstractLogBlock.LogAxis.byAxis(direction.getAxis()));
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                switch ((AbstractLogBlock.LogAxis)blockState.get(LOG_AXIS)) {
                    case X:
                        return blockState.set(LOG_AXIS, AbstractLogBlock.LogAxis.Z);
                    case Z:
                        return blockState.set(LOG_AXIS, AbstractLogBlock.LogAxis.X);
                    default:
                        return blockState;
                }
            default:
                return blockState;
        }
    }

    public enum LogAxis implements StringSerializable {
        X("x"),
        Y("y"),
        Z("z"),
        NONE("none");

        private final String key;

        LogAxis(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static AbstractLogBlock.LogAxis byAxis(Direction.Axis axis) {
            switch (axis) {
                case X:
                    return X;
                case Y:
                    return Y;
                case Z:
                    return Z;
                default:
                    return NONE;
            }
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

