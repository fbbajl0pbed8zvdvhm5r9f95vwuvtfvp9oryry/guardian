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
        if (!world.getBlockState(blockPos).blocksAmbientLight() && world.getBlockState(blockPos.down()).blocksAmbientLight()) {
            float f = 2 + i;

            for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-f, -1.0, -f), blockPos.add(f, -1.0, f))) {
                if (mutable.squaredDistanceToCenter(livingEntity.x, livingEntity.y, livingEntity.z) <= f * f) {
                    BlockState blockState = world.getBlockState(mutable);
                    if (blockState.getMaterial() == Material.WATER
                        && blockState.get(LiquidBlock.LEVEL) == 0
                        && world.canPlace(Blocks.FROSTED_ICE, mutable, false, Direction.DOWN, null, null)) {
                        world.setBlockState(mutable, Blocks.FROSTED_ICE.defaultState());
                        world.scheduleTick(mutable.immutable(), Blocks.FROSTED_ICE, MathHelper.nextInt(livingEntity.getRandom(), 60, 120));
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

