package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Bucketable;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class BucketItem extends Item {
    private final Fluid liquid;

    public BucketItem(Fluid fluid, Item.Properties properties) {
        super(properties);
        this.liquid = fluid;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = getUseTarget(world, playerEntity, this.liquid == Fluids.EMPTY ? C_17247191.C_33598565.SOURCE_ONLY : C_17247191.C_33598565.NONE);
        if (hitResult.getType() == HitResult.Type.MISS) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            BlockPos blockPos = blockHitResult.getPos();
            if (!world.canModify(playerEntity, blockPos) || !playerEntity.canUseItemOn(blockPos, blockHitResult.getFace(), itemStack)) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            if (this.liquid == Fluids.EMPTY) {
                BlockState blockState = world.getBlockState(blockPos);
                if (blockState.getBlock() instanceof Bucketable) {
                    Fluid fluid = ((Bucketable)blockState.getBlock()).takeLiquid(world, blockPos, blockState);
                    if (fluid != Fluids.EMPTY) {
                        playerEntity.incrementStat(Stats.USED.get(this));
                        playerEntity.playSound(fluid.is(FluidTags.LAVA) ? SoundEvents.ITEM_BUCKET_FILL_LAVA : SoundEvents.ITEM_BUCKET_FILL, 1.0F, 1.0F);
                        ItemStack itemStack2 = this.fill(itemStack, playerEntity, fluid.asItem());
                        if (!world.isClient) {
                            CriterionTriggers.FILLED_BUCKET.run((ServerPlayerEntity)playerEntity, new ItemStack(fluid.asItem()));
                        }

                        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
                    }
                }

                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            } else {
                BlockState blockState2 = world.getBlockState(blockPos);
                BlockPos blockPos2 = blockState2.getBlock() instanceof LiquidBlockContainer
                    ? blockPos
                    : blockHitResult.getPos().offset(blockHitResult.getFace());
                if (this.place(playerEntity, world, blockPos2, blockHitResult)) {
                    this.afterPlacement(world, itemStack, blockPos2);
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

    public void afterPlacement(World world, ItemStack itemStack, BlockPos blockPos) {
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

    public boolean place(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos, @Nullable BlockHitResult blockHitResult) {
        if (!(this.liquid instanceof FlowingFluid)) {
            return false;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Material material = blockState.getMaterial();
        boolean bl = !material.isSolid();
        boolean bl2 = material.isReplaceable();
        if (world.isAir(blockPos)
            || bl
            || bl2
            || blockState.getBlock() instanceof LiquidBlockContainer
                && ((LiquidBlockContainer)blockState.getBlock()).canPlaceLiquid(world, blockPos, blockState, this.liquid)) {
            if (world.dimension.yeetsWater() && this.liquid.is(FluidTags.WATER)) {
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
            } else if (blockState.getBlock() instanceof LiquidBlockContainer) {
                if (!((LiquidBlockContainer)blockState.getBlock()).placeLiquid(world, blockPos, blockState, ((FlowingFluid)this.liquid).asSource(false))) {
                    return false;
                }

                this.playEmptySound(playerEntity, world, blockPos);
            } else {
                if (!world.isClient && (bl || bl2) && !material.isLiquid()) {
                    world.breakBlock(blockPos, true);
                }

                this.playEmptySound(playerEntity, world, blockPos);
                world.setBlockState(blockPos, this.liquid.defaultState().getLegacyBlockState(), 11);
            }

            return true;
        } else {
            return blockHitResult == null ? false : this.place(playerEntity, world, blockHitResult.getPos().offset(blockHitResult.getFace()), null);
        }
    }

    protected void playEmptySound(@Nullable PlayerEntity playerEntity, WorldAccess worldAccess, BlockPos blockPos) {
        SoundEvent soundEvent = this.liquid.is(FluidTags.LAVA) ? SoundEvents.ITEM_BUCKET_EMPTY_LAVA : SoundEvents.ITEM_BUCKET_EMPTY;
        worldAccess.playSound(playerEntity, blockPos, soundEvent, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }
}

