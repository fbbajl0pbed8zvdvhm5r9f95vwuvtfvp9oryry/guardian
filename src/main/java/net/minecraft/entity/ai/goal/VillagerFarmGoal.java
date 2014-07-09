package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.WheatBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class VillagerFarmGoal extends GoToBlockGoal {
    private final VillagerEntity villager;
    private boolean hasPlantableItems;
    private boolean hasRoomForHarvest;
    private int harvestDelay;

    public VillagerFarmGoal(VillagerEntity var1, double var2) {
        super(var1, var2, 16);
        this.villager = var1;
    }

    @Override
    public boolean canStart() {
        if (this.cooldown <= 0) {
            if (!this.villager.world.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }

            this.harvestDelay = -1;
            this.hasPlantableItems = this.villager.hasPlantableItems();
            this.hasRoomForHarvest = this.villager.hasRoomForHarvest();
        }

        return super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.harvestDelay >= 0 && super.shouldContinue();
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
        this.villager
            .getLookControl()
            .lookAt(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, 10.0F, this.villager.getLookPitchSpeed());
        if (this.hasReachedTarget()) {
            World var1 = this.villager.world;
            BlockPos var2 = this.target.up();
            BlockState var3 = var1.getBlockState(var2);
            Block var4 = var3.getBlock();
            if (this.harvestDelay == 0 && var4 instanceof WheatBlock && (Integer)var3.get(WheatBlock.AGE) == 7) {
                var1.breakBlock(var2, true);
            } else if (this.harvestDelay == 1 && var4 == Blocks.AIR) {
                SimpleInventory var5 = this.villager.getVillagerInventory();

                for (int var6 = 0; var6 < var5.getSize(); var6++) {
                    ItemStack var7 = var5.getItem(var6);
                    boolean var8 = false;
                    if (var7 != null) {
                        if (var7.getItem() == Items.WHEAT_SEEDS) {
                            var1.setBlockState(var2, Blocks.WHEAT.defaultState(), 3);
                            var8 = true;
                        } else if (var7.getItem() == Items.POTATO) {
                            var1.setBlockState(var2, Blocks.POTATOES.defaultState(), 3);
                            var8 = true;
                        } else if (var7.getItem() == Items.CARROT) {
                            var1.setBlockState(var2, Blocks.CARROTS.defaultState(), 3);
                            var8 = true;
                        }
                    }

                    if (var8) {
                        var7.size--;
                        if (var7.size <= 0) {
                            var5.setItem(var6, null);
                        }
                        break;
                    }
                }
            }

            this.harvestDelay = -1;
            this.cooldown = 10;
        }
    }

    @Override
    protected boolean isValidTarget(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.FARMLAND) {
            var2 = var2.up();
            BlockState var4 = var1.getBlockState(var2);
            var3 = var4.getBlock();
            if (var3 instanceof WheatBlock
                && (Integer)var4.get(WheatBlock.AGE) == 7
                && this.hasRoomForHarvest
                && (this.harvestDelay == 0 || this.harvestDelay < 0)) {
                this.harvestDelay = 0;
                return true;
            }

            if (var3 == Blocks.AIR && this.hasPlantableItems && (this.harvestDelay == 1 || this.harvestDelay < 0)) {
                this.harvestDelay = 1;
                return true;
            }
        }

        return false;
    }
}

