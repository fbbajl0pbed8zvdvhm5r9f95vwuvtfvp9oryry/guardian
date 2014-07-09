package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private PressurePlateBlock__ActivationRule rule;

    protected PressurePlateBlock(Material var1, PressurePlateBlock__ActivationRule var2) {
        super(var1);
        this.rule = var2;
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(POWERED, false);
    }

    @Override
    protected int getOutputSignal(BlockState var1) {
        return var1.get(POWERED) ? 15 : 0;
    }

    @Override
    protected BlockState setOutputSignal(BlockState var1, int var2) {
        return var1.set(POWERED, var2 > 0);
    }

    @Override
    protected int calculateOutputSignal(World var1, BlockPos var2) {
        List var3 = null;
        if (this.rule == PressurePlateBlock__ActivationRule.EVERYTHING) {
            var3 = var1.getEntities(null, this.getActivationBounds(var2));
        }

        if (this.rule == PressurePlateBlock__ActivationRule.MOBS) {
            var3 = var1.getEntitiesOfType(LivingEntity.class, this.getActivationBounds(var2));
        }

        if (this.rule == PressurePlateBlock__ActivationRule.PLAYERS) {
            var3 = var1.getEntitiesOfType(PlayerEntity.class, this.getActivationBounds(var2));
        }

        if (var3 != null && !var3.isEmpty()) {
            for (Entity var5 : var3) {
                if (!var5.canAvoidTraps()) {
                    return 15;
                }
            }
        }

        return 0;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(POWERED, var1 == 1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(POWERED) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWERED);
    }
}

