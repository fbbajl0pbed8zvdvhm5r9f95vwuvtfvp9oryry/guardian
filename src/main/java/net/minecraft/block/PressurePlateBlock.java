package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.class_171;
import net.minecraft.world.World;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
    private class_171 field_298;

    protected PressurePlateBlock(int var1, String var2, Material var3, class_171 var4) {
        super(var1, var2, var3);
        this.field_298 = var4;
    }

    @Override
    protected int method_4735(int var1) {
        return var1 > 0 ? 1 : 0;
    }

    @Override
    protected int method_4734(int var1) {
        return var1 == 1 ? 15 : 0;
    }

    @Override
    protected int method_4736(World var1, int var2, int var3, int var4) {
        List var5 = null;
        if (this.field_298 == class_171.EVERYTHING) {
            var5 = var1.getEntitiesIn(null, this.method_4730(var2, var3, var4));
        }

        if (this.field_298 == class_171.MOBS) {
            var5 = var1.getEntitiesInBox(LivingEntity.class, this.method_4730(var2, var3, var4));
        }

        if (this.field_298 == class_171.PLAYERS) {
            var5 = var1.getEntitiesInBox(PlayerEntity.class, this.method_4730(var2, var3, var4));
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

