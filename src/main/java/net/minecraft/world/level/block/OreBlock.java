package net.minecraft.world.level.block;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class OreBlock extends Block {
    public OreBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    protected int xpOnDrop(Random random) {
        if (this == Blocks.COAL_ORE) {
            return Mth.nextInt(random, 0, 2);
        } else if (this == Blocks.DIAMOND_ORE) {
            return Mth.nextInt(random, 3, 7);
        } else if (this == Blocks.EMERALD_ORE) {
            return Mth.nextInt(random, 3, 7);
        } else if (this == Blocks.LAPIS_ORE) {
            return Mth.nextInt(random, 2, 5);
        } else if (this == Blocks.NETHER_QUARTZ_ORE) {
            return Mth.nextInt(random, 2, 5);
        } else {
            return this == Blocks.NETHER_GOLD_ORE ? Mth.nextInt(random, 0, 1) : 0;
        }
    }

    /**
     * Perform side-effects from block dropping, such as creating silverfish
     */
    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack) {
        super.spawnAfterBreak(state, level, pos, stack);
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, stack) == 0) {
            int i = this.xpOnDrop(level.random);
            if (i > 0) {
                this.popExperience(level, pos, i);
            }
        }
    }
}

