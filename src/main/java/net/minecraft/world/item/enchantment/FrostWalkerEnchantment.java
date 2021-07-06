package net.minecraft.world.item.enchantment;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.shapes.CollisionContext;

public class FrostWalkerEnchantment extends Enchantment {
    public FrostWalkerEnchantment(Enchantment.Rarity rarity, EquipmentSlot... applicableSlots) {
        super(rarity, EnchantmentCategory.ARMOR_FEET, applicableSlots);
    }

    /**
     * Returns the minimal value of enchantability needed on the enchantment level passed.
     */
    @Override
    public int getMinCost(int enchantmentLevel) {
        return enchantmentLevel * 10;
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return this.getMinCost(enchantmentLevel) + 15;
    }

    /**
     * Checks if the enchantment should be considered a treasure enchantment. These enchantments can not be obtained using the enchantment table. The mending enchantment is an example of a treasure enchantment.
     * @return Whether or not the enchantment is a treasure enchantment.
     */
    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    /**
     * Returns the maximum level that the enchantment can have.
     */
    @Override
    public int getMaxLevel() {
        return 2;
    }

    public static void onEntityMoved(LivingEntity living, Level level, BlockPos pos, int levelConflicting) {
        if (living.isOnGround()) {
            BlockState blockState = Blocks.FROSTED_ICE.defaultBlockState();
            float f = Math.min(16, 2 + levelConflicting);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-f, -1.0, -f), pos.offset(f, -1.0, f))) {
                if (blockPos.closerThan(living.position(), f)) {
                    mutableBlockPos.set(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ());
                    BlockState blockState2 = level.getBlockState(mutableBlockPos);
                    if (blockState2.isAir()) {
                        BlockState blockState3 = level.getBlockState(blockPos);
                        if (blockState3.getMaterial() == Material.WATER
                            && blockState3.getValue(LiquidBlock.LEVEL) == 0
                            && blockState.canSurvive(level, blockPos)
                            && level.isUnobstructed(blockState, blockPos, CollisionContext.empty())) {
                            level.setBlockAndUpdate(blockPos, blockState);
                            level.getBlockTicks().scheduleTick(blockPos, Blocks.FROSTED_ICE, Mth.nextInt(living.getRandom(), 60, 120));
                        }
                    }
                }
            }
        }
    }

    /**
     * Determines if the enchantment passed can be applyied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        return super.checkCompatibility(ench) && ench != Enchantments.DEPTH_STRIDER;
    }
}

