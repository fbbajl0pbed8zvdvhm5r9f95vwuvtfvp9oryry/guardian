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
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class VillagerFarmGoal extends GoToBlockGoal {
    private final VillagerEntity villager;
    private boolean hasPlantableItems;
    private boolean hasRoomForHarvest;
    private int harvestDelay;

    public VillagerFarmGoal(VillagerEntity villagerEntity, double d) {
        super(villagerEntity, d, 16);
        this.villager = villagerEntity;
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
    public void tick() {
        super.tick();
        this.villager
            .getLookControl()
            .lookAt(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, 10.0F, this.villager.getLookPitchSpeed());
        if (this.hasReachedTarget()) {
            WorldAccess worldAccess = this.villager.world;
            BlockPos blockPos = this.target.up();
            BlockState blockState = worldAccess.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (this.harvestDelay == 0 && block instanceof WheatBlock && ((WheatBlock)block).isMaxAge(blockState)) {
                worldAccess.breakBlock(blockPos, true);
            } else if (this.harvestDelay == 1 && blockState.isAir()) {
                SimpleInventory simpleInventory = this.villager.getVillagerInventory();

                for (int i = 0; i < simpleInventory.getSize(); i++) {
                    ItemStack itemStack = simpleInventory.getItem(i);
                    boolean bl = false;
                    if (!itemStack.isEmpty()) {
                        if (itemStack.getItem() == Items.WHEAT_SEEDS) {
                            worldAccess.setBlockState(blockPos, Blocks.WHEAT.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.POTATO) {
                            worldAccess.setBlockState(blockPos, Blocks.POTATOES.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.CARROT) {
                            worldAccess.setBlockState(blockPos, Blocks.CARROTS.defaultState(), 3);
                            bl = true;
                        } else if (itemStack.getItem() == Items.BEETROOT_SEEDS) {
                            worldAccess.setBlockState(blockPos, Blocks.BEETROOTS.defaultState(), 3);
                            bl = true;
                        }
                    }

                    if (bl) {
                        itemStack.decrease(1);
                        if (itemStack.isEmpty()) {
                            simpleInventory.setItem(i, ItemStack.EMPTY);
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
    protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos).getBlock();
        if (block == Blocks.FARMLAND) {
            blockPos = blockPos.up();
            BlockState blockState = worldView.getBlockState(blockPos);
            block = blockState.getBlock();
            if (block instanceof WheatBlock
                && ((WheatBlock)block).isMaxAge(blockState)
                && this.hasRoomForHarvest
                && (this.harvestDelay == 0 || this.harvestDelay < 0)) {
                this.harvestDelay = 0;
                return true;
            }

            if (blockState.isAir() && this.hasPlantableItems && (this.harvestDelay == 1 || this.harvestDelay < 0)) {
                this.harvestDelay = 1;
                return true;
            }
        }

        return false;
    }
}

