package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.class_171;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private final class_171 field_298;

    protected PressurePlateBlock(Material var1, class_171 var2) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(POWERED, false));
        this.field_298 = var2;
    }

    @Override
    protected int getRedstoneOutput(BlockState var1) {
        return var1.get(POWERED) ? 15 : 0;
    }

    @Override
    protected BlockState setRedstoneOutput(BlockState var1, int var2) {
        return var1.with(POWERED, var2 > 0);
    }

    @Override
    protected int getRedstoneOutput(World var1, BlockPos var2) {
        Box var3 = this.getPlateHitBox(var2);
        List var4;
        switch (this.field_298) {
            case EVERYTHING:
                var4 = var1.getEntitiesIn(null, var3);
                break;
            case MOBS:
                var4 = var1.getEntitiesInBox(LivingEntity.class, var3);
                break;
            default:
                return 0;
        }

        if (!var4.isEmpty()) {
            for (Entity var6 : var4) {
                if (!var6.canAvoidTraps()) {
                    return 15;
                }
            }
        }

        return 0;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(POWERED, var1 == 1);
    }

    @Override
    public int getData(BlockState var1) {
        return var1.get(POWERED) ? 1 : 0;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, POWERED);
    }
}

