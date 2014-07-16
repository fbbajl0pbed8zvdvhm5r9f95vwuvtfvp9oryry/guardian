package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.InfestedBlock__Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class SilverfishEntity__WakeUpFriendsGoal extends Goal {
    private SilverfishEntity silverfish;
    private int cooldown;

    public SilverfishEntity__WakeUpFriendsGoal(SilverfishEntity var1) {
        this.silverfish = var1;
    }

    public void onDamaged() {
        if (this.cooldown == 0) {
            this.cooldown = 20;
        }
    }

    @Override
    public boolean canStart() {
        return this.cooldown > 0;
    }

    @Override
    public void tick() {
        this.cooldown--;
        if (this.cooldown <= 0) {
            World var1 = this.silverfish.world;
            Random var2 = this.silverfish.getRandom();
            BlockPos var3 = new BlockPos(this.silverfish);

            for (byte var4 = 0; var4 <= 5 && var4 >= -5; var4 = (byte)(var4 <= 0 ? 1 - var4 : 0 - var4)) {
                for (byte var5 = 0; var5 <= 10 && var5 >= -10; var5 = (byte)(var5 <= 0 ? 1 - var5 : 0 - var5)) {
                    for (byte var6 = 0; var6 <= 10 && var6 >= -10; var6 = (byte)(var6 <= 0 ? 1 - var6 : 0 - var6)) {
                        BlockPos var7 = var3.add(var5, var4, var6);
                        BlockState var8 = var1.getBlockState(var7);
                        if (var8.getBlock() == Blocks.MONSTER_EGG) {
                            if (var1.getGameRules().getBoolean("mobGriefing")) {
                                var1.breakBlock(var7, true);
                            } else {
                                var1.setBlockState(var7, ((InfestedBlock__Variant)var8.get(InfestedBlock.VARIANT)).getHostState(), 3);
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

