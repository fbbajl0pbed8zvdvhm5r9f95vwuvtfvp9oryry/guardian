package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class EnderEyeItem extends Item {
    public EnderEyeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)
            || blockState.getBlock() != Blocks.END_PORTAL_FRAME
            || blockState.get(EndPortalFrameBlock.EYE)) {
            return InteractionResult.FAIL;
        }

        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        world.setBlockState(blockPos, blockState.set(EndPortalFrameBlock.EYE, true), 2);
        world.updateNeighborComparators(blockPos, Blocks.END_PORTAL_FRAME);
        itemStack.decrease(1);

        for (int i = 0; i < 16; i++) {
            double d = blockPos.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double e = blockPos.getY() + 0.8125F;
            double j = blockPos.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double k = 0.0;
            double l = 0.0;
            double m = 0.0;
            world.addParticle(ParticleType.SMOKE_NORMAL, d, e, j, 0.0, 0.0, 0.0);
        }

        world.playSound(null, blockPos, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        BlockPattern.Match match = EndPortalFrameBlock.getPortalPattern().find(world, blockPos);
        if (match != null) {
            BlockPos blockPos2 = match.getTopLeftFront().add(-3, 0, -3);

            for (int n = 0; n < 3; n++) {
                for (int o = 0; o < 3; o++) {
                    world.setBlockState(blockPos2.add(n, 0, o), Blocks.END_PORTAL.defaultState(), 2);
                }
            }

            world.doGlobalEvent(1038, blockPos2.add(1, 0, 1), 0);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = this.getUseTarget(world, playerEntity, false);
        if (hitResult != null && hitResult.type == HitResult.Type.BLOCK && world.getBlockState(hitResult.getPos()).getBlock() == Blocks.END_PORTAL_FRAME) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        playerEntity.setHandInUse(interactionHand);
        if (!world.isClient) {
            BlockPos blockPos = ((ServerWorld)world).getChunkSource().findNearestStructure(world, "Stronghold", new BlockPos(playerEntity), false);
            if (blockPos != null) {
                EnderEyeEntity enderEyeEntity = new EnderEyeEntity(world, playerEntity.x, playerEntity.y + playerEntity.height / 2.0F, playerEntity.z);
                enderEyeEntity.setTarget(blockPos);
                world.addEntity(enderEyeEntity);
                if (playerEntity instanceof ServerPlayerEntity) {
                    CriterionTriggers.USED_ENDER_EYE.run((ServerPlayerEntity)playerEntity, blockPos);
                }

                world.playSound(
                    null,
                    playerEntity.x,
                    playerEntity.y,
                    playerEntity.z,
                    SoundEvents.ENTITY_ENDEREYE_LAUNCH,
                    SoundCategory.ANIMALS,
                    0.5F,
                    0.4F / (random.nextFloat() * 0.4F + 0.8F)
                );
                world.doEvent(null, 1003, new BlockPos(playerEntity), 0);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }

                playerEntity.incrementStat(Stats.itemUsed(this));
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

