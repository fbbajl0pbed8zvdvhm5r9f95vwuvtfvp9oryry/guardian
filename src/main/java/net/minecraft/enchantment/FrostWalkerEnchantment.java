package net.minecraft.enchantment;

import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FrostWalkerEnchantment extends Enchantment {
    public FrostWalkerEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ARMOR_FEET, equipmentSlots);
        this.setKey("frostWalker");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return i * 10;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 15;
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    public static void apply(LivingEntity livingEntity, World world, BlockPos blockPos, int i) {
        if (livingEntity.onGround) {
            BlockState blockState = Blocks.FROSTED_ICE.defaultState();
            float f = Math.min(16, 2 + i);
            BlockPos.Mutable mutable = new BlockPos.Mutable(0, 0, 0);

            for (BlockPos.Mutable mutable2 : BlockPos.iterateRegionMutable(blockPos.add(-f, -1.0, -f), blockPos.add(f, -1.0, f))) {
                if (mutable2.squaredDistanceToCenter(livingEntity.x, livingEntity.y, livingEntity.z) <= f * f) {
                    mutable.set(mutable2.getX(), mutable2.getY() + 1, mutable2.getZ());
                    BlockState blockState2 = world.getBlockState(mutable);
                    if (blockState2.isAir()) {
                        BlockState blockState3 = world.getBlockState(mutable2);
                        if (blockState3.getMaterial() == Material.WATER
                            && blockState3.get(LiquidBlock.LEVEL) == 0
                            && blockState.canSurvive(world, mutable2)
                            && world.canBuildIn(blockState, mutable2)) {
                            world.setBlockState(mutable2, blockState);
                            world.getBlockTicks().scheduleTick(mutable2.immutable(), Blocks.FROSTED_ICE, MathHelper.nextInt(livingEntity.getRandom(), 60, 120));
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return super.isCompatible(enchantment) && enchantment != Enchantments.DEPTH_STRIDER;
    }
}

