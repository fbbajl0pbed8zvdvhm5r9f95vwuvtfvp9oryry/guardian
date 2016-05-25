package net.minecraft.enchantment;

import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
            float f = Math.min(16, 2 + i);
            BlockPos.Mutable mutable = new BlockPos.Mutable(0, 0, 0);

            for (BlockPos.Mutable mutable2 : BlockPos.iterateRegionMutable(blockPos.add(-f, -1.0, -f), blockPos.add(f, -1.0, f))) {
                if (mutable2.squaredDistanceToCenter(livingEntity.x, livingEntity.y, livingEntity.z) <= f * f) {
                    mutable.set(mutable2.getX(), mutable2.getY() + 1, mutable2.getZ());
                    BlockState blockState = world.getBlockState(mutable);
                    if (blockState.getMaterial() == Material.AIR) {
                        BlockState blockState2 = world.getBlockState(mutable2);
                        if (blockState2.getMaterial() == Material.WATER
                            && blockState2.get(LiquidBlock.LEVEL) == 0
                            && world.canPlace(Blocks.FROSTED_ICE, mutable2, false, Direction.DOWN, null, null)) {
                            world.setBlockState(mutable2, Blocks.FROSTED_ICE.defaultState());
                            world.scheduleTick(mutable2.immutable(), Blocks.FROSTED_ICE, MathHelper.nextInt(livingEntity.getRandom(), 60, 120));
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

