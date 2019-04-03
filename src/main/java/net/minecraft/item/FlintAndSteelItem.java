package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.FireBlock;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldAccess;

public class FlintAndSteelItem extends Item {
    public FlintAndSteelItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        PlayerEntity playerEntity = itemUseContext.getPlayer();
        WorldAccess worldAccess = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockPos blockPos2 = blockPos.offset(itemUseContext.getFace());
        if (canLightFire(worldAccess.getBlockState(blockPos2), worldAccess, blockPos2)) {
            worldAccess.playSound(playerEntity, blockPos2, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.4F + 0.8F);
            BlockState blockState = ((FireBlock)Blocks.FIRE).getPlacementState(worldAccess, blockPos2);
            worldAccess.setBlockState(blockPos2, blockState, 11);
            ItemStack itemStack = itemUseContext.getItem();
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos2, itemStack);
                itemStack.takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(itemUseContext.m_48447171()));
            }

            return InteractionResult.SUCCESS;
        } else {
            BlockState blockState2 = worldAccess.getBlockState(blockPos);
            if (m_35527381(blockState2)) {
                worldAccess.playSound(playerEntity, blockPos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.4F + 0.8F);
                worldAccess.setBlockState(blockPos, blockState2.set(net.minecraft.state.property.Properties.LIT, true), 11);
                if (playerEntity != null) {
                    itemUseContext.getItem().takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(itemUseContext.m_48447171()));
                }

                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.FAIL;
            }
        }
    }

    public static boolean m_35527381(BlockState blockState) {
        return blockState.getBlock() == Blocks.CAMPFIRE
            && !blockState.get(net.minecraft.state.property.Properties.WATERLOGGED)
            && !blockState.get(net.minecraft.state.property.Properties.LIT);
    }

    public static boolean canLightFire(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
        BlockState blockState2 = ((FireBlock)Blocks.FIRE).getPlacementState(worldAccess, blockPos);
        boolean bl = false;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (worldAccess.getBlockState(blockPos.offset(direction)).getBlock() == Blocks.OBSIDIAN
                && ((PortalBlock)Blocks.NETHER_PORTAL).createBuilder(worldAccess, blockPos) != null) {
                bl = true;
            }
        }

        return blockState.isAir() && (blockState2.canSurvive(worldAccess, blockPos) || bl);
    }
}

