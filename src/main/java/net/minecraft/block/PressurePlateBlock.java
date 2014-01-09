package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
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
}

