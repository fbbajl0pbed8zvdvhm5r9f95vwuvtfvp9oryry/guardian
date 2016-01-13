package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;

public class AxeItem extends ToolItem {
    private static final Set<Block> EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.PLANKS,
        Blocks.BOOKSHELF,
        Blocks.LOG,
        Blocks.LOG2,
        Blocks.CHEST,
        Blocks.PUMPKIN,
        Blocks.LIT_PUMPKIN,
        Blocks.MELON_BLOCK,
        Blocks.LADDER,
        Blocks.WOODEN_BUTTON,
        Blocks.WOODEN_PRESSURE_PLATE
    );
    private static final float[] ATTACK_DAMAGE = new float[]{6.0F, 8.0F, 8.0F, 8.0F, 6.0F};
    private static final float[] ATTACK_SPEED = new float[]{-3.2F, -3.2F, -3.1F, -3.0F, -3.0F};

    protected AxeItem(Item.Tier tier) {
        super(tier, EFFECTIVE_BLOCKS);
        this.attackDamage = ATTACK_DAMAGE[tier.ordinal()];
        this.attackSpeed = ATTACK_SPEED[tier.ordinal()];
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        Material material = blockState.getMaterial();
        return material != Material.WOOD && material != Material.PLANT && material != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeed(itemStack, blockState)
            : this.miningSpeed;
    }
}

