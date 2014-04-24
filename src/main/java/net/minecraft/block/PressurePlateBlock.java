package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private PressurePlateBlock__ActivationRule rule;

    protected PressurePlateBlock(String var1, Material var2, PressurePlateBlock__ActivationRule var3) {
        super(var1, var2);
        this.rule = var3;
    }

    @Override
    protected int setOutputSignal(int var1) {
        return var1 > 0 ? 1 : 0;
    }

    @Override
    protected int getOutputSignal(int var1) {
        return var1 == 1 ? 15 : 0;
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(POWERED, var3 == 1);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(POWERED) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWERED);
    }
}

