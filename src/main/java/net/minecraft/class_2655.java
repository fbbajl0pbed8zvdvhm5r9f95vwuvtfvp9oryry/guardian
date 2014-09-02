package net.minecraft;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_2655 extends Goal {
    private SilverfishEntity field_12091;
    private int field_12092;

    public class_2655(SilverfishEntity var1) {
        this.field_12091 = var1;
    }

    public void method_11212() {
        if (this.field_12092 == 0) {
            this.field_12092 = 20;
        }
    }

    @Override
    public boolean canStart() {
        return this.field_12092 > 0;
    }

    @Override
    public void tick() {
        this.field_12092--;
        if (this.field_12092 <= 0) {
            World var1 = this.field_12091.world;
            Random var2 = this.field_12091.getRandom();
            BlockPos var3 = new BlockPos(this.field_12091);

            for (byte var4 = 0; var4 <= 5 && var4 >= -5; var4 = (byte)(var4 <= 0 ? 1 - var4 : 0 - var4)) {
                for (byte var5 = 0; var5 <= 10 && var5 >= -10; var5 = (byte)(var5 <= 0 ? 1 - var5 : 0 - var5)) {
                    for (byte var6 = 0; var6 <= 10 && var6 >= -10; var6 = (byte)(var6 <= 0 ? 1 - var6 : 0 - var6)) {
                        BlockPos var7 = var3.add(var5, var4, var6);
                        BlockState var8 = var1.getBlockState(var7);
                        if (var8.getBlock() == Blocks.MONSTER_EGG) {
                            if (var1.getGameRules().getBoolean("mobGriefing")) {
                                var1.removeBlock(var7, true);
                            } else {
                                var1.setBlockState(var7, ((class_2198)var8.get(InfestedBlock.VARIANT)).method_8830(), 3);
                            }

                            if (var2.nextBoolean()) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}

