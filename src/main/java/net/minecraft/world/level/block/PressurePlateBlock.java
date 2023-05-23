package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class PressurePlateBlock extends BasePressurePlateBlock {
    public static final BooleanProperty POWERED;
    private final Sensitivity sensitivity;

    protected PressurePlateBlock(Sensitivity sensitivity, BlockBehaviour.Properties properties, BlockSetType blockSetType) {
        super(properties, blockSetType);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWERED, false));
        this.sensitivity = sensitivity;
    }

    protected int getSignalForState(BlockState blockState) {
        return (Boolean)blockState.getValue(POWERED) ? 15 : 0;
    }

    protected BlockState setSignalForState(BlockState blockState, int i) {
        return (BlockState)blockState.setValue(POWERED, i > 0);
    }

    protected int getSignalStrength(Level level, BlockPos blockPos) {
        Class var10000;
        switch (this.sensitivity) {
            case EVERYTHING:
                var10000 = Entity.class;
                break;
            case MOBS:
                var10000 = LivingEntity.class;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        Class class_ = var10000;
        return getEntityCount(level, TOUCH_AABB.move(blockPos), class_) > 0 ? 15 : 0;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    static {
        POWERED = BlockStateProperties.POWERED;
    }

    public static enum Sensitivity {
        EVERYTHING,
        MOBS;
    }
}

