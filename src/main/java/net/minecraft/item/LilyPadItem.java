package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class LilyPadItem extends BlockItem {
    public LilyPadItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = getUseTarget(world, playerEntity, C_17247191.C_33598565.SOURCE_ONLY);
        if (hitResult.getType() == HitResult.Type.MISS) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            BlockPos blockPos = blockHitResult.getPos();
            Direction direction = blockHitResult.getFace();
            if (!world.canModify(playerEntity, blockPos) || !playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            BlockPos blockPos2 = blockPos.up();
            BlockState blockState = world.getBlockState(blockPos);
            Material material = blockState.getMaterial();
            FluidState fluidState = world.getFluidState(blockPos);
            if ((fluidState.getFluid() == Fluids.WATER || material == Material.ICE) && world.isAir(blockPos2)) {
                world.setBlockState(blockPos2, Blocks.LILY_PAD.defaultState(), 11);
                if (playerEntity instanceof ServerPlayerEntity) {
                    CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos2, itemStack);
                }

                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }

                playerEntity.incrementStat(Stats.USED.get(this));
                world.playSound(playerEntity, blockPos, SoundEvents.BLOCK_WATERLILY_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
    }
}

