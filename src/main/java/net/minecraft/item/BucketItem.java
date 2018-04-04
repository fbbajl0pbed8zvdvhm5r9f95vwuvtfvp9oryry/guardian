package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Bucketable;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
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
        Fluid fluid = this.liquid.defaultState().getFluidState().getFluid();
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = this.getUseTarget(world, playerEntity, fluid == Fluids.LAVA);
        if (hitResult == null) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (!world.canModify(playerEntity, blockPos)) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            if (fluid == Fluids.LAVA) {
                BlockState blockState = world.getBlockState(blockPos);
                if (blockState.getBlock() instanceof Bucketable) {
                    Fluid fluid2 = ((Bucketable)blockState.getBlock()).takeLiquid(world, blockPos, blockState);
                    if (fluid2 != Fluids.LAVA) {
                        playerEntity.incrementStat(Stats.USED.get(this));
                        playerEntity.playSound(SoundEvents.ITEM_BUCKET_FILL, 1.0F, 1.0F);
                        ItemStack itemStack2 = this.fill(itemStack, playerEntity, fluid2.asItem());
                        if (!world.isClient) {
                            CriterionTriggers.FILLED_BUCKET.run((ServerPlayerEntity)playerEntity, new ItemStack(fluid2.asItem()));
                        }

                        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
                    }
                }

                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            } else {
                BlockState blockState2 = world.getBlockState(blockPos);
                BlockPos blockPos2 = blockState2.getBlock() instanceof LiquidBlockContainer ? blockPos : hitResult.getPos().offset(hitResult.face);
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
        Fluid fluid = this.liquid.defaultState().getFluidState().getFluid();
        if (fluid == Fluids.LAVA) {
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
                && ((LiquidBlockContainer)blockState.getBlock()).canPlaceLiquid(world, blockPos, blockState, fluid)) {
            if (world.dimension.yeetsWater() && this.liquid == Blocks.WATER) {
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
                if (((LiquidBlockContainer)blockState.getBlock()).placeLiquid(world, blockPos, blockState, fluid.createState(8, false, true))) {
                    this.playEmptySound(playerEntity, world, blockPos);
                }
            } else {
                if (!world.isClient && (bl || bl2) && !material.isLiquid()) {
                    world.breakBlock(blockPos, true);
                }

                this.playEmptySound(playerEntity, world, blockPos);
                world.setBlockState(blockPos, this.liquid.defaultState(), 11);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void playEmptySound(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos) {
        SoundEvent soundEvent = this.liquid == Blocks.LAVA ? SoundEvents.ITEM_BUCKET_EMPTY_LAVA : SoundEvents.ITEM_BUCKET_EMPTY;
        world.playSound(playerEntity, blockPos, soundEvent, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }
}

