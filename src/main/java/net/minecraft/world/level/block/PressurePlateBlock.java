package net.minecraft.world.level.block;

import java.util.Iterator;
import java.util.List;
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
import net.minecraft.world.phys.AABB;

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
        AABB aABB = TOUCH_AABB.move(blockPos);
        List list3;
        switch (this.sensitivity) {
            case EVERYTHING:
                list3 = level.getEntities((Entity)null, aABB);
                break;
            case MOBS:
                list3 = level.getEntitiesOfClass(LivingEntity.class, aABB);
                break;
            default:
                return 0;
        }

        if (!list3.isEmpty()) {
            Iterator var5 = list3.iterator();

            while(var5.hasNext()) {
                Entity entity = (Entity)var5.next();
                if (!entity.isIgnoringBlockTriggers()) {
                    return 15;
                }
            }
        }

        return 0;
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

