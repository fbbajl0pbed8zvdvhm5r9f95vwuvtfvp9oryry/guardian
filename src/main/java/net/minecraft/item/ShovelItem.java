package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class ShovelItem extends ToolItem {
    private static final Set<Block> EFFECTIVE_BLOCKS = Sets.newHashSet(
        Blocks.CLAY,
        Blocks.DIRT,
        Blocks.FARMLAND,
        Blocks.GRASS,
        Blocks.GRAVEL,
        Blocks.MYCELIUM,
        Blocks.SAND,
        Blocks.SNOW,
        Blocks.SNOW_LAYER,
        Blocks.SOUL_SAND,
        Blocks.GRASS_PATH
    );

    public ShovelItem(Item.Tier tier) {
        super(1.0F, tier, EFFECTIVE_BLOCKS);
    }

    @Override
    public boolean canMineBlock(Block block) {
        return block == Blocks.SNOW_LAYER ? true : block == Blocks.SNOW;
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (direction == Direction.DOWN || world.getBlockState(blockPos.up()).getBlock().getMaterial() != Material.AIR) {
            return InteractionResult.CANT_USE;
        }

        if (block != Blocks.GRASS) {
            return InteractionResult.CANT_USE;
        }

        BlockState blockState2 = Blocks.GRASS_PATH.defaultState();
        Block block2 = blockState2.getBlock();
        world.playSound(
            blockPos.getX() + 0.5F,
            blockPos.getY() + 0.5F,
            blockPos.getZ() + 0.5F,
            block2.sounds.getStepping(),
            (block2.sounds.getVolume() + 1.0F) / 2.0F,
            block2.sounds.getPitch() * 0.8F
        );
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        world.setBlockState(blockPos, blockState2);
        itemStack.takeDamageAndBreak(1, playerEntity);
        return InteractionResult.CANT_USE;
    }
}

