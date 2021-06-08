package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class OreBlock extends Block {
    private final UniformInt xpRange;

    public OreBlock(BlockBehaviour.Properties properties) {
        this(properties, UniformInt.of(0, 0));
    }

    public OreBlock(BlockBehaviour.Properties properties, UniformInt uniformInt) {
        super(properties);
        this.xpRange = uniformInt;
    }

    /**
     * Perform side-effects from block dropping, such as creating silverfish
     */
    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack) {
        super.spawnAfterBreak(state, level, pos, stack);
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, stack) == 0) {
            int i = this.xpRange.sample(level.random);
            if (i > 0) {
                this.popExperience(level, pos, i);
            }
        }
    }
}

