package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;

public class AxeItem extends ToolItem {
    private static final Set<Block> EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.OAK_PLANKS,
        Blocks.SPRUCE_PLANKS,
        Blocks.BIRCH_PLANKS,
        Blocks.JUNGLE_PLANKS,
        Blocks.ACACIA_PLANKS,
        Blocks.DARK_OAK_PLANKS,
        Blocks.BOOKSHELF,
        Blocks.OAK_WOOD,
        Blocks.SPRUCE_WOOD,
        Blocks.BIRCH_WOOD,
        Blocks.JUNGLE_WOOD,
        Blocks.ACACIA_WOOD,
        Blocks.DARK_OAK_WOOD,
        Blocks.OAK_LOG,
        Blocks.SPRUCE_LOG,
        Blocks.BIRCH_LOG,
        Blocks.JUNGLE_LOG,
        Blocks.ACACIA_LOG,
        Blocks.DARK_OAK_LOG,
        Blocks.CHEST,
        Blocks.PUMPKIN,
        Blocks.CARVED_PUMPKIN,
        Blocks.LIT_PUMPKIN,
        Blocks.MELON_BLOCK,
        Blocks.LADDER,
        Blocks.OAK_BUTTON,
        Blocks.SPRUCE_BUTTON,
        Blocks.BIRCH_BUTTON,
        Blocks.JUNGLE_BUTTON,
        Blocks.DARK_OAK_BUTTON,
        Blocks.ACACIA_BUTTON,
        Blocks.OAK_PRESSURE_PLATE,
        Blocks.SPRUCE_PRESSURE_PLATE,
        Blocks.BIRCH_PRESSURE_PLATE,
        Blocks.JUNGLE_PRESSURE_PLATE,
        Blocks.DARK_OAK_PRESSURE_PLATE,
        Blocks.ACACIA_PRESSURE_PLATE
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

