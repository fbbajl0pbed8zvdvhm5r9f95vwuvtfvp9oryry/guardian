package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HarvestCropsGoal extends MoveToTargetPosGoal {
    private final VillagerEntity entity;
    private boolean hasSeed;
    private boolean field_11935;
    private int field_11936;

    public HarvestCropsGoal(VillagerEntity var1, double var2) {
        super(var1, var2, 16);
        this.entity = var1;
    }

    @Override
    public boolean canStart() {
        if (this.cooldown <= 0) {
            if (!this.entity.world.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }

            this.field_11936 = -1;
            this.hasSeed = this.entity.hasSeedToPlant();
            this.field_11935 = this.entity.method_11223();
        }

        return super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.field_11936 >= 0 && super.shouldContinue();
    }

    @Override
    public void start() {
        super.start();
    }

    @Override
    public void stop() {
        super.stop();
    }

    @Override
    public void tick() {
        super.tick();
        this.entity
            .getLookControl()
            .lookAt(this.targetPos.getX() + 0.5, this.targetPos.getY() + 1, this.targetPos.getZ() + 0.5, 10.0F, this.entity.getLookPitchSpeed());
        if (this.hasReached()) {
            World var1 = this.entity.world;
            BlockPos var2 = this.targetPos.up();
            BlockState var3 = var1.getBlockState(var2);
            Block var4 = var3.getBlock();
            if (this.field_11936 == 0 && var4 instanceof CropBlock && (Integer)var3.get(CropBlock.AGE) == 7) {
                var1.removeBlock(var2, true);
            } else if (this.field_11936 == 1 && var4 == Blocks.AIR) {
                SimpleInventory var5 = this.entity.method_11220();

                for (int var6 = 0; var6 < var5.getInvSize(); var6++) {
                    ItemStack var7 = var5.getInvStack(var6);
                    boolean var8 = false;
                    if (var7 != null) {
                        if (var7.getItem() == Items.WHEAT_SEEDS) {
                            var1.setBlockState(var2, Blocks.WHEAT.getDefaultState(), 3);
                            var8 = true;
                        } else if (var7.getItem() == Items.POTATO) {
                            var1.setBlockState(var2, Blocks.POTATOES.getDefaultState(), 3);
                            var8 = true;
                        } else if (var7.getItem() == Items.CARROT) {
                            var1.setBlockState(var2, Blocks.CARROTS.getDefaultState(), 3);
                            var8 = true;
                        }
                    }

                    if (var8) {
                        var7.count--;
                        if (var7.count <= 0) {
                            var5.setInvStack(var6, null);
                        }
                        break;
                    }
                }
            }

            this.field_11936 = -1;
            this.cooldown = 10;
        }
    }

    @Override
    protected boolean isTargetPos(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.FARMLAND) {
            var2 = var2.up();
            BlockState var4 = var1.getBlockState(var2);
            var3 = var4.getBlock();
            if (var3 instanceof CropBlock && (Integer)var4.get(CropBlock.AGE) == 7 && this.field_11935 && (this.field_11936 == 0 || this.field_11936 < 0)) {
                this.field_11936 = 0;
                return true;
            }

            if (var3 == Blocks.AIR && this.hasSeed && (this.field_11936 == 1 || this.field_11936 < 0)) {
                this.field_11936 = 1;
                return true;
            }
        }

        return false;
    }
}

