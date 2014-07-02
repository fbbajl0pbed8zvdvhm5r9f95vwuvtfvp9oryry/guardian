package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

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
            boolean var4 = false;

            for (byte var5 = 0; !var4 && var5 <= 5 && var5 >= -5; var5 = (byte)(var5 <= 0 ? 1 - var5 : 0 - var5)) {
                for (byte var6 = 0; !var4 && var6 <= 10 && var6 >= -10; var6 = (byte)(var6 <= 0 ? 1 - var6 : 0 - var6)) {
                    for (byte var7 = 0; !var4 && var7 <= 10 && var7 >= -10; var7 = (byte)(var7 <= 0 ? 1 - var7 : 0 - var7)) {
                        BlockPos var8 = var3.add(var6, var5, var7);
                        if (var1.getBlockState(var8).getBlock() == Blocks.MONSTER_EGG) {
                            if (!var1.getGameRules().getBoolean("mobGriefing")) {
                                int var9 = var1.getBlockMetadata(var8);
                                ImmutablePair var10 = InfestedBlock.getHostBlock(var9);
                                var1.setBlockWithMetadata(var8, (Block)var10.getLeft(), (Integer)var10.getRight(), 3);
                            } else {
                                var1.breakBlock(var8, true);
                            }

                            if (var2.nextBoolean()) {
                                var4 = true;
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
}

