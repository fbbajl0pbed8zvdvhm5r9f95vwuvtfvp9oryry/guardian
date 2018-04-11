package net.minecraft.item;

import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class AxeItem extends MinerItem {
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
    protected static final Map<Block, BlockState> STRIPPABLE_BLOCKS = new Builder<Block, BlockState>()
        .put(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG.defaultState())
        .put(Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_LOG.defaultState())
        .put(Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG.defaultState())
        .put(Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_LOG.defaultState())
        .put(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG.defaultState())
        .put(Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_LOG.defaultState())
        .put(Blocks.BIRCH_LOG, Blocks.STRIPPED_BIRCH_LOG.defaultState())
        .put(Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_LOG.defaultState())
        .put(Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG.defaultState())
        .put(Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_LOG.defaultState())
        .put(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG.defaultState())
        .put(Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_LOG.defaultState())
        .build();

    protected AxeItem(Tier tier, float f, float g, Item.Properties properties) {
        super(f, g, tier, EFFECTIVE_BLOCKS, properties);
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        Material material = blockState.getMaterial();
        return material != Material.WOOD && material != Material.PLANT && material != Material.REPLACEABLE_PLANT
            ? super.getMiningSpeed(itemStack, blockState)
            : this.miningSpeed;
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        BlockState blockState2 = STRIPPABLE_BLOCKS.get(blockState.getBlock());
        if (blockState2 != null) {
            PlayerEntity playerEntity = itemUseContext.getPlayer();
            world.playSound(playerEntity, blockPos, SoundEvents.ITEM_AXE_STRIP, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (!world.isClient) {
                if (blockState.has(AbstractLogBlock.AXIS)) {
                    world.setBlockState(blockPos, blockState2.set(AbstractLogBlock.AXIS, blockState.get(AbstractLogBlock.AXIS)), 11);
                } else {
                    world.setBlockState(blockPos, blockState2, 11);
                }

                if (playerEntity != null) {
                    itemUseContext.getItem().takeDamageAndBreak(1, playerEntity);
                }
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }
}

