package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.world.ServerWorld;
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
        BlockState blockState = world.getBlockState(blockPos);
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
        itemStack.size--;

        for (int i = 0; i < 16; i++) {
            double d = blockPos.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double e = blockPos.getY() + 0.8125F;
            double j = blockPos.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double k = 0.0;
            double l = 0.0;
            double m = 0.0;
            world.addParticle(ParticleType.SMOKE_NORMAL, d, e, j, 0.0, 0.0, 0.0);
        }

        Direction direction2 = blockState.get(EndPortalFrameBlock.FACING);
        int n = 0;
        int o = 0;
        boolean bl = false;
        boolean bl2 = true;
        Direction direction3 = direction2.clockwiseY();

        for (int p = -2; p <= 2; p++) {
            BlockPos blockPos2 = blockPos.offset(direction3, p);
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (blockState2.getBlock() == Blocks.END_PORTAL_FRAME) {
                if (!blockState2.get(EndPortalFrameBlock.EYE)) {
                    bl2 = false;
                    break;
                }

                o = p;
                if (!bl) {
                    n = p;
                    bl = true;
                }
            }
        }

        if (bl2 && o == n + 2) {
            BlockPos blockPos3 = blockPos.offset(direction2, 4);

            for (int q = n; q <= o; q++) {
                BlockPos blockPos4 = blockPos3.offset(direction3, q);
                BlockState blockState3 = world.getBlockState(blockPos4);
                if (blockState3.getBlock() != Blocks.END_PORTAL_FRAME || !blockState3.get(EndPortalFrameBlock.EYE)) {
                    bl2 = false;
                    break;
                }
            }

            for (int r = n - 1; r <= o + 1; r += 4) {
                blockPos3 = blockPos.offset(direction3, r);

                for (int s = 1; s <= 3; s++) {
                    BlockPos blockPos5 = blockPos3.offset(direction2, s);
                    BlockState blockState4 = world.getBlockState(blockPos5);
                    if (blockState4.getBlock() != Blocks.END_PORTAL_FRAME || !blockState4.get(EndPortalFrameBlock.EYE)) {
                        bl2 = false;
                        break;
                    }
                }
            }

            if (bl2) {
                for (int t = n; t <= o; t++) {
                    blockPos3 = blockPos.offset(direction3, t);

                    for (int u = 1; u <= 3; u++) {
                        BlockPos blockPos6 = blockPos3.offset(direction2, u);
                        world.setBlockState(blockPos6, Blocks.END_PORTAL.defaultState(), 2);
                    }
                }
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        HitResult hitResult = this.getUseTarget(world, playerEntity, false);
        if (hitResult != null && hitResult.type == HitResult.Type.BLOCK && world.getBlockState(hitResult.getPos()).getBlock() == Blocks.END_PORTAL_FRAME) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (!world.isClient) {
            BlockPos blockPos = ((ServerWorld)world).getChunkSource().findNearestStructure(world, "Stronghold", new BlockPos(playerEntity));
            if (blockPos != null) {
                EnderEyeEntity enderEyeEntity = new EnderEyeEntity(world, playerEntity.x, playerEntity.y, playerEntity.z);
                enderEyeEntity.setTarget(blockPos);
                world.addEntity(enderEyeEntity);
                world.playSound(
                    null, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ENTITY_ENDEREYE_LAUNCH, 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F)
                );
                world.doEvent(null, 1003, new BlockPos(playerEntity), 0);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.size--;
                }

                playerEntity.incrementStat(Stats.itemUsed(this));
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
    }
}

