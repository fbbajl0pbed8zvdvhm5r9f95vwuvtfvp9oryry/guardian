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
        BlockPos blockPos = itemUseContext.getPos().offset(itemUseContext.getFace());
        if (canLightFire(worldAccess, blockPos)) {
            worldAccess.playSound(playerEntity, blockPos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.4F + 0.8F);
            BlockState blockState = ((FireBlock)Blocks.FIRE).getPlacementState(worldAccess, blockPos);
            worldAccess.setBlockState(blockPos, blockState, 11);
            ItemStack itemStack = itemUseContext.getItem();
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            if (playerEntity != null) {
                itemStack.takeDamageAndBreak(1, playerEntity);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    public static boolean canLightFire(WorldAccess worldAccess, BlockPos blockPos) {
        BlockState blockState = ((FireBlock)Blocks.FIRE).getPlacementState(worldAccess, blockPos);
        boolean bl = false;

        for (Direction direction : Direction.Plane.HORIZONTAL.get()) {
            if (worldAccess.getBlockState(blockPos.offset(direction)).getBlock() == Blocks.OBSIDIAN
                && ((PortalBlock)Blocks.NETHER_PORTAL).createBuilder(worldAccess, blockPos) != null) {
                bl = true;
            }
        }

        return worldAccess.isAir(blockPos) && (blockState.canSurvive(worldAccess, blockPos) || bl);
    }
}

