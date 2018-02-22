package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class BucketItem extends Item {
    private final Block liquid;

    public BucketItem(Block block, Item.Properties properties) {
        super(properties);
        this.liquid = block;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        boolean bl = this.liquid.defaultState().isAir();
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = this.getUseTarget(world, playerEntity, bl);
        if (hitResult == null) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (!world.canModify(playerEntity, blockPos)) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            if (bl) {
                BlockState blockState = world.getBlockState(blockPos);
                Material material = blockState.getMaterial();
                if (material == Material.WATER && blockState.get(LiquidBlock.LEVEL) == 0) {
                    world.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
                    playerEntity.incrementStat(Stats.USED.get(this));
                    playerEntity.playSound(SoundEvents.ITEM_BUCKET_FILL, 1.0F, 1.0F);
                    return new InteractionResultHolder<>(InteractionResult.SUCCESS, this.fill(itemStack, playerEntity, Items.WATER_BUCKET));
                } else if (material == Material.LAVA && blockState.get(LiquidBlock.LEVEL) == 0) {
                    playerEntity.playSound(SoundEvents.ITEM_BUCKET_FILL_LAVA, 1.0F, 1.0F);
                    world.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
                    playerEntity.incrementStat(Stats.USED.get(this));
                    return new InteractionResultHolder<>(InteractionResult.SUCCESS, this.fill(itemStack, playerEntity, Items.LAVA_BUCKET));
                } else {
                    return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
                }
            } else {
                if (!playerEntity.canUseItemOn(blockPos.offset(hitResult.face), hitResult.face, itemStack)) {
                    return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
                }

                BlockPlaceContext blockPlaceContext = new BucketItem.C_25118251(world, hitResult, itemStack, playerEntity);
                BlockPos blockPos2 = blockPlaceContext.getPos();
                if (!playerEntity.canUseItemOn(blockPos2, hitResult.face, itemStack) || !blockPlaceContext.canPlace()) {
                    return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
                }

                if (!this.afterPlacement(world, itemStack, blockPos2)) {
                    return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
                }

                if (this.place(playerEntity, world, blockPos2)) {
                    if (playerEntity instanceof ServerPlayerEntity) {
                        CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos2, itemStack);
                    }

                    playerEntity.incrementStat(Stats.USED.get(this));
                    return new InteractionResultHolder<>(InteractionResult.SUCCESS, this.getItemAfterPlacement(itemStack, playerEntity));
                } else {
                    return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
                }
            }
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }
    }

    protected ItemStack getItemAfterPlacement(ItemStack itemStack, PlayerEntity playerEntity) {
        return !playerEntity.abilities.creativeMode ? new ItemStack(Items.BUCKET) : itemStack;
    }

    protected boolean afterPlacement(World world, ItemStack itemStack, BlockPos blockPos) {
        return true;
    }

    private ItemStack fill(ItemStack itemStack, PlayerEntity playerEntity, Item item) {
        if (playerEntity.abilities.creativeMode) {
            return itemStack;
        }

        itemStack.decrease(1);
        if (itemStack.isEmpty()) {
            return new ItemStack(item);
        }

        if (!playerEntity.inventory.addItem(new ItemStack(item))) {
            playerEntity.dropItem(new ItemStack(item), false);
        }

        return itemStack;
    }

    public boolean place(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos) {
        if (this.liquid.defaultState().isAir()) {
            return false;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Material material = blockState.getMaterial();
        boolean bl = !material.isSolid();
        boolean bl2 = material.isReplaceable();
        if (!world.isAir(blockPos) && !bl && !bl2) {
            return false;
        }

        if (world.dimension.yeetsWater() && this.liquid == Blocks.FLOWING_WATER) {
            int i = blockPos.getX();
            int j = blockPos.getY();
            int k = blockPos.getZ();
            world.playSound(
                playerEntity,
                blockPos,
                SoundEvents.BLOCK_FIRE_EXTINGUISH,
                SoundCategory.BLOCKS,
                0.5F,
                2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F
            );

            for (int l = 0; l < 8; l++) {
                world.addParticle(ParticleTypes.LARGE_SMOKE, i + Math.random(), j + Math.random(), k + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            if (!world.isClient && (bl || bl2) && !material.isLiquid()) {
                world.breakBlock(blockPos, true);
            }

            this.playEmptySound(playerEntity, world, blockPos);
            world.setBlockState(blockPos, this.liquid.defaultState(), 11);
        }

        return true;
    }

    protected void playEmptySound(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos) {
        SoundEvent soundEvent = this.liquid == Blocks.FLOWING_LAVA ? SoundEvents.ITEM_BUCKET_EMPTY_LAVA : SoundEvents.ITEM_BUCKET_EMPTY;
        world.playSound(playerEntity, blockPos, soundEvent, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    static class C_25118251 extends BlockPlaceContext {
        public C_25118251(World world, HitResult hitResult, ItemStack itemStack, PlayerEntity playerEntity) {
            super(
                world,
                playerEntity,
                itemStack,
                hitResult.getPos(),
                hitResult.face,
                (float)(hitResult.facePos.x - hitResult.getPos().getX()),
                (float)(hitResult.facePos.y - hitResult.getPos().getY()),
                (float)(hitResult.facePos.z - hitResult.getPos().getZ())
            );
            this.replace = this.replace || !world.getBlockState(this.pos).getMaterial().isSolid();
        }

        @Override
        public boolean canPlace() {
            return super.canPlace() || !this.replace && !this.world.getBlockState(this.getPos()).getMaterial().isSolid();
        }
    }
}

