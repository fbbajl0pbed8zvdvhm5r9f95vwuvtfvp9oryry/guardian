package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
    private PressurePlateBlock__ActivationRule rule;

    protected PressurePlateBlock(int var1, String var2, Material var3, PressurePlateBlock__ActivationRule var4) {
        super(var1, var2, var3);
        this.rule = var4;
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
    protected int calculateOutputSignal(World var1, int var2, int var3, int var4) {
        List var5 = null;
        if (this.rule == PressurePlateBlock__ActivationRule.EVERYTHING) {
            var5 = var1.getEntities(null, this.getActivationBounds(var2, var3, var4));
        }

        if (this.rule == PressurePlateBlock__ActivationRule.MOBS) {
            var5 = var1.getEntitiesOfType(LivingEntity.class, this.getActivationBounds(var2, var3, var4));
        }

        if (this.rule == PressurePlateBlock__ActivationRule.PLAYERS) {
            var5 = var1.getEntitiesOfType(PlayerEntity.class, this.getActivationBounds(var2, var3, var4));
        }

        if (var5 != null && !var5.isEmpty()) {
            for (Entity var7 : var5) {
                if (!var7.canAvoidTraps()) {
                    return 15;
                }
            }
        }

        return 0;
    }
}

