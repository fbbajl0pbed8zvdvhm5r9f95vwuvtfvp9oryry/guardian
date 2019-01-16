package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class EnderEyeItem extends Item {
    public EnderEyeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() != Blocks.END_PORTAL_FRAME || blockState.get(EndPortalFrameBlock.EYE)) {
            return InteractionResult.PASS;
        }

        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        BlockState blockState2 = blockState.set(EndPortalFrameBlock.EYE, true);
        Block.pushEntitiesUp(blockState, blockState2, world, blockPos);
        world.setBlockState(blockPos, blockState2, 2);
        world.updateNeighborComparators(blockPos, Blocks.END_PORTAL_FRAME);
        itemUseContext.getItem().decrease(1);

        for (int i = 0; i < 16; i++) {
            double d = blockPos.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double e = blockPos.getY() + 0.8125F;
            double f = blockPos.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double g = 0.0;
            double h = 0.0;
            double j = 0.0;
            world.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
        }

        world.playSound(null, blockPos, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        BlockPattern.Match match = EndPortalFrameBlock.getPortalPattern().find(world, blockPos);
        if (match != null) {
            BlockPos blockPos2 = match.getTopLeftFront().add(-3, 0, -3);

            for (int k = 0; k < 3; k++) {
                for (int l = 0; l < 3; l++) {
                    world.setBlockState(blockPos2.add(k, 0, l), Blocks.END_PORTAL.defaultState(), 2);
                }
            }

            world.doGlobalEvent(1038, blockPos2.add(1, 0, 1), 0);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = getUseTarget(world, playerEntity, C_17247191.C_33598565.NONE);
        if (hitResult.getType() == HitResult.Type.BLOCK && world.getBlockState(((BlockHitResult)hitResult).getPos()).getBlock() == Blocks.END_PORTAL_FRAME) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        playerEntity.setHandInUse(interactionHand);
        if (!world.isClient) {
            BlockPos blockPos = world.getChunkSource().getGenerator().m_03677617(world, "Stronghold", new BlockPos(playerEntity), 100, false);
            if (blockPos != null) {
                EnderEyeEntity enderEyeEntity = new EnderEyeEntity(world, playerEntity.x, playerEntity.y + playerEntity.m_94915055() / 2.0F, playerEntity.z);
                enderEyeEntity.m_85121498(itemStack);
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

                playerEntity.incrementStat(Stats.USED.get(this));
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

